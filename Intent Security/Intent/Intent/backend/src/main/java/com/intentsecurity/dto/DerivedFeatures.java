package com.intentsecurity.dto;

import com.intentsecurity.model.EvidenceSufficiency;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Typed container for all engineered features derived from a single pre-payment
 * assessment request.
 *
 * <h2>Design rationale</h2>
 * <ul>
 *   <li>A typed POJO gives compile-time safety and IDE discoverability during
 *       feature development and unit testing.</li>
 *   <li>The {@link #toMap()} method produces a flat {@code Map<String, Object>}
 *       for storage in the {@code Assessment.derivedFeatures} MongoDB field and
 *       for serialisation into the ML model adapter's input vector.</li>
 *   <li>All fields are nullable.  {@code null} means the feature could not be
 *       computed from available evidence — never substitute zero for null, as
 *       that conflates "zero deviation" with "unknown".</li>
 *   <li>Booleans are stored as {@code Boolean} (boxed) not {@code boolean}
 *       (primitive) so that {@code null} can represent UNKNOWN.</li>
 * </ul>
 *
 * <h2>Data-leakage invariant</h2>
 * Every numeric feature in this object was derived exclusively from data with
 * timestamp strictly before the current transaction's timestamp.  The
 * {@link com.intentsecurity.service.FeatureService} is responsible for
 * enforcing this constraint at call sites.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DerivedFeatures {

    // =======================================================================
    //  GROUP A — Sender / Historical baseline features
    // =======================================================================

    /**
     * Robust z-score of the current transaction amount relative to the
     * customer's historical baseline.
     *
     * <pre>
     *   amountDeviation = |amount - medianAmount| / (madAmount + ε)
     * </pre>
     *
     * Capped at {@code MAX_DEVIATION_CAP} to prevent single extremes from
     * dominating the risk score.  Null if baseline has fewer than
     * {@code MIN_HISTORY_REQUIRED} historical transactions.
     */
    private Double amountDeviation;

    /**
     * Relative position of the current amount within the customer's
     * historical distribution, expressed as a crude percentile band:
     * <ul>
     *   <li>0.0 — below p25 (below normal range)</li>
     *   <li>0.25 — between p25 and median</li>
     *   <li>0.50 — between median and p75</li>
     *   <li>0.75 — between p75 and p95</li>
     *   <li>1.0 — above p95 (extreme tail)</li>
     * </ul>
     * Null if baseline is unavailable.
     */
    private Double amountPercentile;

    /**
     * Fraction of the customer's available balance being transferred:
     * <pre>
     *   balanceTransferRatio = amount / availableBalance
     * </pre>
     * Clamped to [0.0, 1.0].  Values close to 1.0 indicate the customer
     * is moving nearly all available funds, which is a strong risk signal
     * when combined with other indicators.  Null if availableBalance is
     * missing or zero.
     */
    private Double balanceTransferRatio;

    /**
     * {@code true} if no prior transaction from this customer to this
     * beneficiary exists before the current transaction's timestamp.
     * Null if history is unavailable.
     */
    private Boolean isNewBeneficiary;

    /**
     * Count of payment transactions initiated by this customer in the
     * 24-hour window immediately preceding the current transaction's timestamp.
     * High values relative to {@code typicalTransactionsPerDay} indicate
     * velocity anomaly.
     */
    private Integer transactionVelocity24h;

    /**
     * {@code true} if the transaction hour-of-day falls outside the customer's
     * observed {@code typicalTransactionHours} window.  Null if the baseline
     * does not have enough hours data.
     */
    private Boolean isTimeDeviation;

    // =======================================================================
    //  GROUP B — Behavioural features
    // =======================================================================

    /**
     * Robust deviation of the observed confirmation time from the customer's
     * historical median confirmation time:
     * <pre>
     *   confirmationTimeDeviation = |confirmationTimeSeconds - medianConfirmationTime|
     *                               / (madConfirmationTime + ε)
     * </pre>
     * Null if confirmation time was not captured or baseline is unavailable.
     */
    private Double confirmationTimeDeviation;

    /**
     * Number of quantity/detail corrections made during this session.
     * Passed through directly from {@link BehaviourMetadata#getCorrectionCount()}.
     * Null if uncaptured.
     */
    private Integer correctionCount;

    /**
     * Total session duration in seconds.
     * Passed through directly from {@link BehaviourMetadata#getSessionDurationSeconds()}.
     * Null if uncaptured.
     */
    private Double sessionDurationSeconds;

    // =======================================================================
    //  GROUP C — Beneficiary & Relationship features
    // =======================================================================

    /**
     * Number of calendar days since the customer's first observed payment
     * to this beneficiary.  0 = first payment (same as isNewBeneficiary=true).
     * Null if no history exists or beneficiary is new.
     */
    private Integer relationshipAgeDays;

    /**
     * Total number of prior payments from this customer to this beneficiary
     * before the current transaction timestamp.
     * 0 = first payment.
     */
    private Integer previousBeneficiaryPaymentsCount;

    /**
     * Number of distinct senders observed sending to this beneficiary across
     * all customers.  Loaded from {@link com.intentsecurity.model.Beneficiary.AggregateStatistics}.
     * Null if beneficiary is unknown (first-ever transaction to this account).
     */
    private Integer beneficiaryUniqueSenders;

    /**
     * Proportion of first-time senders among all senders to this beneficiary.
     * High values (e.g., > 0.8) in combination with other signals suggest
     * a mule-account pattern.
     * Null if beneficiary aggregate stats unavailable.
     */
    private Double beneficiaryNewSenderRatio;

    /**
     * Incoming transaction velocity to this beneficiary in the last 24 hours.
     * Loaded from {@link com.intentsecurity.model.Beneficiary.AggregateStatistics}.
     * Null if unavailable.
     */
    private Double beneficiaryIncomingVelocity;

    /**
     * Pre-computed risk score for this beneficiary (0.0–1.0), sourced from
     * the enriched Beneficiary document.
     * Null if beneficiary is unknown.
     */
    private Double beneficiaryRiskScore;

    // =======================================================================
    //  GROUP D — Manipulation context indicators
    // =======================================================================

    /** @see ContextIndicators#getAuthorityImpersonation() */
    private Boolean authorityImpersonation;

    /** @see ContextIndicators#getSafeAccount() */
    private Boolean safeAccount;

    /** @see ContextIndicators#getExternalInstruction() */
    private Boolean externalInstruction;

    /** @see ContextIndicators#getUrgency() */
    private Boolean urgency;

    /** @see ContextIndicators#getSecrecy() */
    private Boolean secrecy;

    /** @see ContextIndicators#getInvestmentPromise() */
    private Boolean investmentPromise;

    /** @see ContextIndicators#getRemoteInstruction() */
    private Boolean remoteInstruction;

    /** @see ContextIndicators#getInvoiceRedirection() */
    private Boolean invoiceRedirection;

    /** @see ContextIndicators#getEmergencyStory() */
    private Boolean emergencyStory;

    // =======================================================================
    //  GROUP E — Evidence sufficiency metadata
    // =======================================================================

    /**
     * Overall evidence sufficiency computed by the feature extractor.
     * Stored alongside features for inclusion in the Assessment audit record.
     *
     * @see EvidenceSufficiency
     */
    private EvidenceSufficiency evidenceSufficiency;

    /**
     * Bitmask-style flags indicating which evidence groups were populated.
     * Each field is {@code true} if the corresponding evidence group had
     * at least one usable non-null feature.
     */
    private Boolean senderEvidenceAvailable;
    private Boolean transactionEvidenceAvailable;
    private Boolean behaviourEvidenceAvailable;
    private Boolean beneficiaryEvidenceAvailable;
    private Boolean contextEvidenceAvailable;

    // =======================================================================
    //  Serialisation helper
    // =======================================================================

    /**
     * Converts this typed feature container into a flat {@code Map<String, Object>}
     * suitable for:
     * <ul>
     *   <li>Storage in {@code Assessment.derivedFeatures} (MongoDB Mixed field)</li>
     *   <li>Serialisation into the ML model adapter's input payload</li>
     *   <li>Audit logging / explainability traces</li>
     * </ul>
     *
     * <p>Null-valued features are <em>included</em> in the map with a {@code null}
     * value so that the keys are always present and consumers can distinguish
     * "computed as zero" from "not available".
     *
     * @return ordered map of feature name → feature value (may contain nulls)
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();

        // Group A — Sender / Transaction
        map.put("amountDeviation",           amountDeviation);
        map.put("amountPercentile",          amountPercentile);
        map.put("balanceTransferRatio",      balanceTransferRatio);
        map.put("isNewBeneficiary",          isNewBeneficiary);
        map.put("transactionVelocity24h",    transactionVelocity24h);
        map.put("isTimeDeviation",           isTimeDeviation);

        // Group B — Behaviour
        map.put("confirmationTimeDeviation", confirmationTimeDeviation);
        map.put("correctionCount",           correctionCount);
        map.put("sessionDurationSeconds",    sessionDurationSeconds);

        // Group C — Beneficiary & Relationship
        map.put("relationshipAgeDays",               relationshipAgeDays);
        map.put("previousBeneficiaryPaymentsCount",  previousBeneficiaryPaymentsCount);
        map.put("beneficiaryUniqueSenders",          beneficiaryUniqueSenders);
        map.put("beneficiaryNewSenderRatio",         beneficiaryNewSenderRatio);
        map.put("beneficiaryIncomingVelocity",       beneficiaryIncomingVelocity);
        map.put("beneficiaryRiskScore",              beneficiaryRiskScore);

        // Group D — Context indicators
        map.put("authorityImpersonation",  authorityImpersonation);
        map.put("safeAccount",             safeAccount);
        map.put("externalInstruction",     externalInstruction);
        map.put("urgency",                 urgency);
        map.put("secrecy",                 secrecy);
        map.put("investmentPromise",       investmentPromise);
        map.put("remoteInstruction",       remoteInstruction);
        map.put("invoiceRedirection",      invoiceRedirection);
        map.put("emergencyStory",          emergencyStory);

        // Group E — Sufficiency flags
        map.put("evidenceSufficiency",           evidenceSufficiency != null
                                                    ? evidenceSufficiency.name() : null);
        map.put("senderEvidenceAvailable",       senderEvidenceAvailable);
        map.put("transactionEvidenceAvailable",  transactionEvidenceAvailable);
        map.put("behaviourEvidenceAvailable",    behaviourEvidenceAvailable);
        map.put("beneficiaryEvidenceAvailable",  beneficiaryEvidenceAvailable);
        map.put("contextEvidenceAvailable",      contextEvidenceAvailable);

        return map;
    }
}
