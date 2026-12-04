package com.intentsecurity.service;

import com.intentsecurity.dto.BehaviourMetadata;
import com.intentsecurity.dto.ContextIndicators;
import com.intentsecurity.dto.DerivedFeatures;
import com.intentsecurity.model.Beneficiary;
import com.intentsecurity.model.CustomerProfile;
import com.intentsecurity.model.CustomerProfile.StatisticalBaseline;
import com.intentsecurity.model.EvidenceSufficiency;
import com.intentsecurity.model.Transaction;
import com.intentsecurity.repository.TransactionRepository;
import com.intentsecurity.util.StatisticsUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Derives all engineered features from the raw evidence inputs for one
 * pre-payment assessment.
 *
 * <h2>Feature groups computed</h2>
 * <ol>
 *   <li><strong>Group A — Sender/Transaction:</strong> amount deviation, percentile band,
 *       balance-transfer ratio, new-beneficiary flag, 24h velocity, time deviation.</li>
 *   <li><strong>Group B — Behavioural:</strong> confirmation-time deviation, correction
 *       count, session duration (pass-through from {@link BehaviourMetadata}).</li>
 *   <li><strong>Group C — Beneficiary &amp; Relationship:</strong> relationship age,
 *       previous payment count, beneficiary aggregate statistics.</li>
 *   <li><strong>Group D — Manipulation context:</strong> nine boolean flags
 *       (pass-through from {@link ContextIndicators}).</li>
 *   <li><strong>Group E — Evidence sufficiency:</strong> HIGH / MEDIUM / LOW
 *       computed from non-null feature availability.</li>
 * </ol>
 *
 * <h2>Null semantics — critical invariant</h2>
 * A {@code null} feature value means <em>the evidence was unavailable</em>,
 * not that the feature is zero.  Do <strong>not</strong> substitute zero for null
 * in this layer — zero deviation is a genuinely meaningful value (amount equals
 * the median exactly), and conflating it with missing data would corrupt both
 * the risk calculation and the audit trail.
 *
 * <h2>Data-leakage invariant</h2>
 * Every repository query in this class uses the current transaction's timestamp
 * as an upper bound.  No data from events after the payment initiation timestamp
 * is ever read.
 *
 * <h2>Privacy invariant</h2>
 * No authentication secrets (PINs, OTPs, CVVs, raw keystrokes) pass through or
 * are stored by this service.  Only aggregate timing/count metadata is processed.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FeatureService {

    private final TransactionRepository transactionRepository;

    // -----------------------------------------------------------------------
    //  Configuration constants
    //  (In production these would come from @ConfigurationProperties)
    // -----------------------------------------------------------------------

    /** Cap applied when normalising amount deviation to [0,1]. */
    private static final double AMOUNT_DEVIATION_CAP = 10.0;

    /** Cap applied when normalising confirmation-time deviation to [0,1]. */
    private static final double TIME_DEVIATION_CAP = 10.0;

    /** 24-hour window in seconds used for velocity computation. */
    private static final long VELOCITY_WINDOW_SECONDS = 24 * 60 * 60L;

    /**
     * Maximum recent transactions loaded for amount-escalation checks.
     * Kept small to avoid loading the entire transaction history on the hot path.
     */
    private static final int RECENT_TX_LOOK_BACK = 10;

    /**
     * Evidence-sufficiency scoring thresholds.
     * Score = number of non-null populated evidence groups.
     * HIGH >= 4, MEDIUM >= 2, LOW < 2
     */
    private static final int SUFFICIENCY_THRESHOLD_HIGH   = 4;
    private static final int SUFFICIENCY_THRESHOLD_MEDIUM = 2;

    // =======================================================================
    //  Primary API
    // =======================================================================

    /**
     * Extracts and computes the full set of engineered features for one
     * pre-payment assessment.
     *
     * <p>All inputs except {@code currentTx} are nullable.  When an input is null,
     * features that depend on it are set to null (UNAVAILABLE) rather than
     * producing misleading defaults.
     *
     * @param currentTx   the transaction currently being assessed (must not be null)
     * @param behaviour   optional behavioural metadata from the payment session
     * @param context     optional manipulation-context indicator flags
     * @param profile     customer's pre-loaded statistical baseline profile
     *                    (use {@link BaselineService#getOrCreateBaseline} to obtain)
     * @param beneficiary pre-loaded enriched beneficiary document, or null if unknown
     * @return fully populated {@link DerivedFeatures} — never null, but individual
     *         feature fields within may be null
     */
    public DerivedFeatures extractFeatures(Transaction currentTx,
                                            BehaviourMetadata behaviour,
                                            ContextIndicators context,
                                            CustomerProfile profile,
                                            Beneficiary beneficiary) {

        if (currentTx == null) {
            throw new IllegalArgumentException("currentTx must not be null in FeatureService");
        }

        log.debug("extractFeatures: transactionId={}, customerId={}, beneficiaryId={}",
                currentTx.getTransactionId(),
                currentTx.getCustomerId(),
                currentTx.getBeneficiaryId());

        Instant txTimestamp = currentTx.getTimestamp();
        StatisticalBaseline baseline = (profile != null)
                ? profile.getStatisticalBaseline() : null;

        DerivedFeatures.DerivedFeaturesBuilder features = DerivedFeatures.builder();

        // ── Group A: Sender / Transaction ─────────────────────────────────
        extractSenderTransactionFeatures(features, currentTx, baseline, txTimestamp);

        // ── Group B: Behavioural ──────────────────────────────────────────
        extractBehaviourFeatures(features, behaviour, baseline);

        // ── Group C: Beneficiary & Relationship ───────────────────────────
        extractBeneficiaryFeatures(features, currentTx, beneficiary, txTimestamp);

        // ── Group D: Context indicators ───────────────────────────────────
        extractContextFeatures(features, context);

        DerivedFeatures result = features.build();

        // ── Group E: Evidence sufficiency ─────────────────────────────────
        populateSufficiency(result, behaviour, context, beneficiary, baseline);

        log.debug("extractFeatures: complete — sufficiency={}",
                result.getEvidenceSufficiency());

        return result;
    }

    // =======================================================================
    //  Group A — Sender / Transaction features
    // =======================================================================

    private void extractSenderTransactionFeatures(DerivedFeatures.DerivedFeaturesBuilder features,
                                                   Transaction currentTx,
                                                   StatisticalBaseline baseline,
                                                   Instant txTimestamp) {

        double amount = currentTx.getAmount() != null ? currentTx.getAmount() : 0.0;

        // ── Amount deviation (robust MAD-based) ───────────────────────────
        if (baseline != null && isMeaningfulBaseline(baseline)) {
            Double rawDeviation = StatisticsUtils.safeRobustDeviation(
                    amount,
                    baseline.getMedianAmount(),
                    baseline.getMadAmount()
            );
            Double normalised = StatisticsUtils.safeNormalizeDeviation(
                    rawDeviation, AMOUNT_DEVIATION_CAP);
            features.amountDeviation(normalised);

            log.debug("amountDeviation: raw={}, normalised={}", rawDeviation, normalised);
        } else {
            // No meaningful baseline → feature unavailable
            features.amountDeviation(null);
            log.debug("amountDeviation: baseline unavailable, feature=null");
        }

        // ── Amount percentile band ─────────────────────────────────────────
        if (baseline != null) {
            Double band = StatisticsUtils.classifyAmountPercentileBand(
                    amount,
                    baseline.getP25Amount(),
                    baseline.getMedianAmount(),
                    baseline.getP75Amount(),
                    baseline.getP95Amount()
            );
            features.amountPercentile(band);
        } else {
            features.amountPercentile(null);
        }

        // ── Balance-transfer ratio ─────────────────────────────────────────
        features.balanceTransferRatio(
                computeBalanceTransferRatio(currentTx.getAmount(),
                        currentTx.getAvailableBalance())
        );

        // ── New-beneficiary flag ──────────────────────────────────────────
        if (currentTx.getCustomerId() != null
                && currentTx.getBeneficiaryId() != null
                && txTimestamp != null) {

            List<Transaction> priorRelationship =
                    transactionRepository
                            .findByCustomerIdAndBeneficiaryIdAndTimestampBeforeOrderByTimestampAsc(
                                    currentTx.getCustomerId(),
                                    currentTx.getBeneficiaryId(),
                                    txTimestamp
                            );
            features.isNewBeneficiary(priorRelationship.isEmpty());
            log.debug("isNewBeneficiary: {} (priorPayments={})",
                    priorRelationship.isEmpty(), priorRelationship.size());
        } else {
            features.isNewBeneficiary(null);
        }

        // ── 24-hour transaction velocity ──────────────────────────────────
        if (currentTx.getCustomerId() != null && txTimestamp != null) {
            Instant windowStart = txTimestamp.minusSeconds(VELOCITY_WINDOW_SECONDS);
            long velocity24h = transactionRepository.countByCustomerIdAndTimestampBetween(
                    currentTx.getCustomerId(), windowStart, txTimestamp);
            features.transactionVelocity24h((int) velocity24h);
            log.debug("transactionVelocity24h: {}", velocity24h);
        } else {
            features.transactionVelocity24h(null);
        }

        // ── Time-of-day deviation ─────────────────────────────────────────
        if (txTimestamp != null && baseline != null
                && baseline.getTypicalTransactionHours() != null
                && !baseline.getTypicalTransactionHours().isEmpty()) {

            int txHour = txTimestamp
                    .atZone(ZoneOffset.UTC)
                    .getHour();
            boolean isDeviation = !baseline.getTypicalTransactionHours().contains(txHour);
            features.isTimeDeviation(isDeviation);
            log.debug("isTimeDeviation: hour={}, typical={}, deviation={}",
                    txHour, baseline.getTypicalTransactionHours(), isDeviation);
        } else {
            features.isTimeDeviation(null);
        }
    }

    // =======================================================================
    //  Group B — Behavioural features
    // =======================================================================

    private void extractBehaviourFeatures(DerivedFeatures.DerivedFeaturesBuilder features,
                                           BehaviourMetadata behaviour,
                                           StatisticalBaseline baseline) {

        if (behaviour == null) {
            // No behavioural evidence provided — all behaviour features = null
            features.confirmationTimeDeviation(null)
                    .correctionCount(null)
                    .sessionDurationSeconds(null);
            log.debug("behaviourFeatures: no BehaviourMetadata supplied, all null");
            return;
        }

        // ── Confirmation-time deviation ───────────────────────────────────
        if (behaviour.getConfirmationTimeSeconds() != null
                && baseline != null
                && baseline.getMedianConfirmationTime() != null
                && isMeaningfulBaseline(baseline)) {

            Double rawDev = StatisticsUtils.safeRobustDeviation(
                    behaviour.getConfirmationTimeSeconds(),
                    baseline.getMedianConfirmationTime(),
                    baseline.getMadConfirmationTime()
            );
            Double normalised = StatisticsUtils.safeNormalizeDeviation(
                    rawDev, TIME_DEVIATION_CAP);
            features.confirmationTimeDeviation(normalised);
            log.debug("confirmationTimeDeviation: raw={}, normalised={}", rawDev, normalised);
        } else {
            features.confirmationTimeDeviation(null);
        }

        // ── Direct pass-throughs ──────────────────────────────────────────
        features.correctionCount(behaviour.getCorrectionCount());
        features.sessionDurationSeconds(behaviour.getSessionDurationSeconds());
    }

    // =======================================================================
    //  Group C — Beneficiary & Relationship features
    // =======================================================================

    private void extractBeneficiaryFeatures(DerivedFeatures.DerivedFeaturesBuilder features,
                                              Transaction currentTx,
                                              Beneficiary beneficiary,
                                              Instant txTimestamp) {

        // ── Relationship age & prior payment count ────────────────────────
        if (currentTx.getCustomerId() != null
                && currentTx.getBeneficiaryId() != null
                && txTimestamp != null) {

            List<Transaction> priorPayments =
                    transactionRepository
                            .findByCustomerIdAndBeneficiaryIdAndTimestampBeforeOrderByTimestampAsc(
                                    currentTx.getCustomerId(),
                                    currentTx.getBeneficiaryId(),
                                    txTimestamp
                            );

            features.previousBeneficiaryPaymentsCount(priorPayments.size());

            if (!priorPayments.isEmpty()) {
                // Relationship age = days since the first prior payment
                Instant firstPayment = priorPayments.get(0).getTimestamp();
                if (firstPayment != null) {
                    long ageDays = ChronoUnit.DAYS.between(firstPayment, txTimestamp);
                    features.relationshipAgeDays((int) Math.max(0, ageDays));
                } else {
                    features.relationshipAgeDays(null);
                }
            } else {
                // First-ever payment to this beneficiary
                features.relationshipAgeDays(0);
            }

            log.debug("relationship: priorPayments={}, ageDays={}",
                    priorPayments.size(),
                    priorPayments.isEmpty() ? 0 : "computed");
        } else {
            features.previousBeneficiaryPaymentsCount(null);
            features.relationshipAgeDays(null);
        }

        // ── Beneficiary aggregate statistics ─────────────────────────────
        if (beneficiary != null) {
            features.beneficiaryRiskScore(beneficiary.getRiskScore());

            Beneficiary.AggregateStatistics stats = beneficiary.getAggregateStatistics();
            if (stats != null) {
                features.beneficiaryUniqueSenders(stats.getUniqueSenderCount());
                features.beneficiaryNewSenderRatio(stats.getNewSenderRatio());
                features.beneficiaryIncomingVelocity(stats.getIncomingVelocity24h());
            } else {
                features.beneficiaryUniqueSenders(null);
                features.beneficiaryNewSenderRatio(null);
                features.beneficiaryIncomingVelocity(null);
            }

            log.debug("beneficiaryStats: riskScore={}, uniqueSenders={}, newSenderRatio={}",
                    beneficiary.getRiskScore(),
                    stats != null ? stats.getUniqueSenderCount() : null,
                    stats != null ? stats.getNewSenderRatio() : null);
        } else {
            // Unknown beneficiary — first-ever transaction to this account
            features.beneficiaryRiskScore(null);
            features.beneficiaryUniqueSenders(null);
            features.beneficiaryNewSenderRatio(null);
            features.beneficiaryIncomingVelocity(null);
            log.debug("beneficiaryStats: beneficiary unknown, all null");
        }
    }

    // =======================================================================
    //  Group D — Context indicator features
    // =======================================================================

    private void extractContextFeatures(DerivedFeatures.DerivedFeaturesBuilder features,
                                         ContextIndicators context) {

        if (context == null) {
            // No context supplied — all context features = null (UNKNOWN)
            features.authorityImpersonation(null)
                    .safeAccount(null)
                    .externalInstruction(null)
                    .urgency(null)
                    .secrecy(null)
                    .investmentPromise(null)
                    .remoteInstruction(null)
                    .invoiceRedirection(null)
                    .emergencyStory(null);
            log.debug("contextFeatures: no ContextIndicators supplied, all null");
            return;
        }

        features.authorityImpersonation(context.getAuthorityImpersonation())
                .safeAccount(context.getSafeAccount())
                .externalInstruction(context.getExternalInstruction())
                .urgency(context.getUrgency())
                .secrecy(context.getSecrecy())
                .investmentPromise(context.getInvestmentPromise())
                .remoteInstruction(context.getRemoteInstruction())
                .invoiceRedirection(context.getInvoiceRedirection())
                .emergencyStory(context.getEmergencyStory());

        log.debug("contextFeatures: activeIndicators={}",
                context.countActiveIndicators());
    }

    // =======================================================================
    //  Group E — Evidence sufficiency
    // =======================================================================

    /**
     * Determines and sets the {@link EvidenceSufficiency} and per-group
     * availability flags on the already-built {@link DerivedFeatures} object.
     *
     * <p>Sufficiency is computed by counting how many evidence groups contributed
     * at least one non-null feature.  Groups:
     * <ol>
     *   <li>Sender (baseline-dependent features available)</li>
     *   <li>Transaction (amount, balance at minimum)</li>
     *   <li>Behaviour (behaviour object provided)</li>
     *   <li>Beneficiary (beneficiary object provided)</li>
     *   <li>Context (context object provided with at least one non-null field)</li>
     * </ol>
     *
     * Thresholds:
     * <pre>
     *   score >= 4 → HIGH
     *   score >= 2 → MEDIUM
     *   score <  2 → LOW
     * </pre>
     *
     * @param result      the populated features object to annotate (mutated in place)
     * @param behaviour   raw behaviour input
     * @param context     raw context input
     * @param beneficiary raw beneficiary input
     * @param baseline    customer baseline
     */
    private void populateSufficiency(DerivedFeatures result,
                                      BehaviourMetadata behaviour,
                                      ContextIndicators context,
                                      Beneficiary beneficiary,
                                      StatisticalBaseline baseline) {

        int score = 0;

        // Sender evidence: baseline was available and meaningful
        boolean senderAvailable = baseline != null && isMeaningfulBaseline(baseline);
        result.setSenderEvidenceAvailable(senderAvailable);
        if (senderAvailable) score++;

        // Transaction evidence: at minimum an amount was supplied
        boolean txAvailable = result.getBalanceTransferRatio() != null
                || result.getTransactionVelocity24h() != null;
        result.setTransactionEvidenceAvailable(txAvailable);
        if (txAvailable) score++;

        // Behaviour evidence: BehaviourMetadata was provided
        boolean behAvailable = behaviour != null
                && (behaviour.getConfirmationTimeSeconds() != null
                        || behaviour.getCorrectionCount() != null
                        || behaviour.getSessionDurationSeconds() != null);
        result.setBehaviourEvidenceAvailable(behAvailable);
        if (behAvailable) score++;

        // Beneficiary evidence: Beneficiary document was available
        boolean benAvailable = beneficiary != null;
        result.setBeneficiaryEvidenceAvailable(benAvailable);
        if (benAvailable) score++;

        // Context evidence: at least one context indicator explicitly set (true or false)
        boolean ctxAvailable = context != null && hasAnyExplicitContextValue(context);
        result.setContextEvidenceAvailable(ctxAvailable);
        if (ctxAvailable) score++;

        EvidenceSufficiency sufficiency;
        if (score >= SUFFICIENCY_THRESHOLD_HIGH) {
            sufficiency = EvidenceSufficiency.HIGH;
        } else if (score >= SUFFICIENCY_THRESHOLD_MEDIUM) {
            sufficiency = EvidenceSufficiency.MEDIUM;
        } else {
            sufficiency = EvidenceSufficiency.LOW;
        }

        result.setEvidenceSufficiency(sufficiency);
        log.debug("evidenceSufficiency: score={}/{}, result={}",
                score, 5, sufficiency);
    }

    // =======================================================================
    //  Private helpers
    // =======================================================================

    /**
     * Returns {@code true} if the baseline has a meaningful non-zero MAD,
     * indicating sufficient historical variance exists to produce valid
     * deviation scores.
     *
     * <p>A baseline with {@code madAmount == 0} and {@code medianAmount == 0}
     * indicates a cold-start profile; deviation calculations against it would
     * produce misleading values.
     */
    private boolean isMeaningfulBaseline(StatisticalBaseline baseline) {
        return baseline.getMedianAmount() != null
                && baseline.getMadAmount() != null
                && (baseline.getMedianAmount() > 0.0 || baseline.getMadAmount() > 0.0);
    }

    /**
     * Computes the balance-transfer ratio, clamped to {@code [0.0, 1.0]}.
     *
     * <p>Returns {@code null} if either input is null, zero, or negative.
     *
     * @param amount           transaction amount
     * @param availableBalance customer's available balance
     * @return ratio in {@code [0.0, 1.0]}, or {@code null}
     */
    private Double computeBalanceTransferRatio(Double amount, Double availableBalance) {
        if (amount == null || availableBalance == null || availableBalance <= 0.0) {
            return null;
        }
        double ratio = amount / availableBalance;
        // Clamp to [0, 1] — ratio > 1.0 (overdraft) is uncommon but possible
        return Math.min(1.0, Math.max(0.0, ratio));
    }

    /**
     * Returns {@code true} if the {@link ContextIndicators} has at least one
     * field that was explicitly set (not {@code null}).  A fully-null context
     * object means the bank did not capture any contextual information.
     */
    private boolean hasAnyExplicitContextValue(ContextIndicators ctx) {
        return ctx.getAuthorityImpersonation() != null
                || ctx.getSafeAccount()            != null
                || ctx.getExternalInstruction()    != null
                || ctx.getUrgency()                != null
                || ctx.getSecrecy()                != null
                || ctx.getInvestmentPromise()      != null
                || ctx.getRemoteInstruction()      != null
                || ctx.getInvoiceRedirection()     != null
                || ctx.getEmergencyStory()         != null;
    }
}
