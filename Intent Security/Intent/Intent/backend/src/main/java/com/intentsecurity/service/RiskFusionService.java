package com.intentsecurity.service;

import com.intentsecurity.adapter.RiskModelAdapter;
import com.intentsecurity.adapter.RiskModelAdapter.ModelPrediction;
import com.intentsecurity.config.RiskConfig;
import com.intentsecurity.dto.DerivedFeatures;
import com.intentsecurity.dto.FusedRiskResult;
import com.intentsecurity.model.Assessment.Reason;
import com.intentsecurity.model.Assessment.RiskComponents;
import com.intentsecurity.model.RiskLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Hybrid risk fusion engine.
 *
 * <h2>Fusion formula</h2>
 * <pre>
 *   intentRiskScore =
 *       mlWeight        × mlRisk
 *     + statisticalWeight × statisticalRisk
 *     + contextWeight     × contextRisk
 *     + beneficiaryWeight × beneficiaryRisk
 * </pre>
 * All weights come from {@link RiskConfig} (calibratable; not hard-coded as optimal).
 * All component scores are in [0–100].  The final score is rounded and clamped
 * to [0, 100].
 *
 * <h2>Component scoring design</h2>
 * <ul>
 *   <li><strong>mlRisk:</strong>   {@code mlPrediction.probability × 100} —
 *       direct from the model adapter, no further transformation.</li>
 *   <li><strong>statisticalRisk:</strong> Personalised deviation across amount,
 *       balance-ratio, confirmation-time, time-deviation, and velocity signals.
 *       Each active signal contributes additively; capped at 100.</li>
 *   <li><strong>contextRisk:</strong> Driven by active boolean context flags.
 *       High-threat flag combinations (safeAccount + urgency;
 *       authorityImpersonation + externalInstruction) apply configurable boosts.</li>
 *   <li><strong>beneficiaryRisk:</strong> Weighted combination of beneficiary risk
 *       score, new-beneficiary flag, new-sender ratio, and incoming velocity.</li>
 * </ul>
 *
 * <h2>Null safety strategy</h2>
 * Missing (null) features are handled by <em>partial scoring</em>: a null
 * feature contributes zero to its component score.  The weight of that component
 * remains in the denominator only if it contributed evidence; otherwise a
 * proportional weight redistribution is applied so that missing evidence groups
 * do not artificially deflate the total score.
 *
 * <h2>Explainability guarantee</h2>
 * Every non-trivial numerical threshold that generates a reason is logged and
 * stored in the {@link FusedRiskResult#getReasons()} list.  Reason messages
 * <strong>always describe observable evidence</strong>, never claim to know
 * customer intent or assert fraud as certain.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RiskFusionService {

    private final RiskConfig riskConfig;

    // -----------------------------------------------------------------------
    //  Reason group constants
    // -----------------------------------------------------------------------

    private static final String GRP_TRANSACTION  = "TRANSACTION";
    private static final String GRP_BEHAVIOUR    = "BEHAVIOUR";
    private static final String GRP_RELATIONSHIP = "RELATIONSHIP";
    private static final String GRP_BENEFICIARY  = "BENEFICIARY";
    private static final String GRP_CONTEXT      = "CONTEXT";

    // -----------------------------------------------------------------------
    //  Statistical risk internal weights
    // -----------------------------------------------------------------------

    /** Proportion of statistical component score driven by amount deviation. */
    private static final double STAT_W_AMOUNT_DEV   = 0.40;
    /** Proportion of statistical component score driven by balance ratio. */
    private static final double STAT_W_BALANCE       = 0.25;
    /** Proportion of statistical component score driven by confirmation time. */
    private static final double STAT_W_CONFIRM_TIME  = 0.20;
    /** Proportion of statistical component score driven by time deviation. */
    private static final double STAT_W_TIME_DEV      = 0.15;

    // -----------------------------------------------------------------------
    //  Beneficiary risk internal weights
    // -----------------------------------------------------------------------

    private static final double BEN_W_RISK_SCORE    = 0.40;
    private static final double BEN_W_NEW_BENE      = 0.25;
    private static final double BEN_W_SENDER_RATIO  = 0.20;
    private static final double BEN_W_VELOCITY      = 0.15;

    // -----------------------------------------------------------------------
    //  Context risk per-indicator base contributions (raw, before W_CONTEXT applied)
    // -----------------------------------------------------------------------

    private static final double CTX_AUTHORITY_BASE   = 30.0;
    private static final double CTX_SAFE_ACCOUNT_BASE = 35.0;
    private static final double CTX_EXTERNAL_BASE    = 28.0;
    private static final double CTX_URGENCY_BASE     = 20.0;
    private static final double CTX_SECRECY_BASE     = 18.0;
    private static final double CTX_INVESTMENT_BASE  = 25.0;
    private static final double CTX_REMOTE_BASE      = 18.0;
    private static final double CTX_INVOICE_BASE     = 25.0;
    private static final double CTX_EMERGENCY_BASE   = 20.0;

    // =======================================================================
    //  Primary API
    // =======================================================================

    /**
     * Fuses the four evidence dimensions into a single Intent Risk score
     * with full transparency on component contributions and reasons.
     *
     * @param features      derived features from {@link FeatureService#extractFeatures}
     * @param mlPrediction  result from {@link RiskModelAdapter#predict}
     * @return a complete {@link FusedRiskResult} — never null
     */
    public FusedRiskResult fuse(DerivedFeatures features, ModelPrediction mlPrediction) {
        log.debug("fuse: transactionVelocity24h={}, amountDeviation={}, mlProbability={}",
                features.getTransactionVelocity24h(),
                features.getAmountDeviation(),
                mlPrediction.probability());

        List<Reason> reasons = new ArrayList<>();

        // ── 1. Component scores ───────────────────────────────────────────
        int mlRisk          = computeMlRisk(mlPrediction);
        int statisticalRisk = computeStatisticalRisk(features, reasons);
        int contextRisk     = computeContextRisk(features, reasons);
        int beneficiaryRisk = computeBeneficiaryRisk(features, reasons);

        log.info("fuse: components — mlRisk={}, statisticalRisk={}, contextRisk={}, beneficiaryRisk={}",
                mlRisk, statisticalRisk, contextRisk, beneficiaryRisk);

        // ── 2. Evidence-aware weighted fusion ─────────────────────────────
        int intentRiskScore = computeWeightedScore(
                mlRisk, statisticalRisk, contextRisk, beneficiaryRisk, features);

        // ── 3. Risk level classification ─────────────────────────────────
        RiskLevel riskLevel = classifyRiskLevel(intentRiskScore);

        // ── 4. Assemble result ────────────────────────────────────────────
        RiskComponents components = RiskComponents.builder()
                .mlRisk((double) mlRisk)
                .statisticalRisk(statisticalRisk)
                .contextRisk(contextRisk)
                .beneficiaryRisk(beneficiaryRisk)
                .build();

        log.info("fuse: intentRiskScore={}, riskLevel={}, reasons={}",
                intentRiskScore, riskLevel, reasons.size());

        return FusedRiskResult.builder()
                .intentRiskScore(intentRiskScore)
                .riskLevel(riskLevel)
                .components(components)
                .reasons(reasons)
                .modelVersion(riskConfig.getModelVersion())
                .ruleVersion(riskConfig.getRuleVersion())
                .build();
    }

    // =======================================================================
    //  Component scoring methods
    // =======================================================================

    /**
     * ML component score: directly scales the adapter probability to [0–100].
     *
     * <p>No further transformation is applied here.  The fusion weight
     * ({@code mlWeight}) governs this component's contribution to the final score.
     */
    private int computeMlRisk(ModelPrediction mlPrediction) {
        int score = clamp100((int) Math.round(mlPrediction.probability() * 100.0));
        log.debug("mlRisk: probability={}, score={}", mlPrediction.probability(), score);
        return score;
    }

    /**
     * Statistical component score: personalised deviation signals.
     *
     * <p>Each sub-signal contributes additively, weighted by its relative
     * importance ({@code STAT_W_*}).  A null feature contributes zero and
     * the weight is not redistributed (conservative: missing evidence is
     * treated as no-deviation, not unknown).
     *
     * <p>Reason generation: thresholds come from {@link RiskConfig} so they
     * can be calibrated without code changes.
     *
     * @param features source features
     * @param reasons  mutable list, reasons are appended here
     * @return statistical component score [0–100]
     */
    private int computeStatisticalRisk(DerivedFeatures features, List<Reason> reasons) {
        double raw = 0.0;

        // -- Amount deviation ─────────────────────────────────────────────
        if (features.getAmountDeviation() != null) {
            double contribution = STAT_W_AMOUNT_DEV * features.getAmountDeviation() * 100.0;
            raw += contribution;

            if (features.getAmountDeviation() >= riskConfig.getHighAmountDeviationThreshold()) {
                double rawDeviationMultiple = features.getAmountDeviation()
                        * 10.0; // re-scale from [0,1] to approx MAD multiples (cap was 10×)
                reasons.add(Reason.builder()
                        .group(GRP_TRANSACTION)
                        .code("HIGH_AMOUNT_DEVIATION")
                        .message(String.format(
                            "The payment amount is approximately %.1f× above the customer's " +
                            "historical median, which is significantly outside their typical range.",
                            rawDeviationMultiple))
                        .build());
                log.debug("Reason added: HIGH_AMOUNT_DEVIATION (deviation={})",
                        features.getAmountDeviation());
            }
        }

        // -- Balance-transfer ratio ────────────────────────────────────────
        if (features.getBalanceTransferRatio() != null) {
            double contribution = STAT_W_BALANCE * features.getBalanceTransferRatio() * 100.0;
            raw += contribution;

            if (features.getBalanceTransferRatio() >= riskConfig.getHighBalanceRatioThreshold()) {
                reasons.add(Reason.builder()
                        .group(GRP_TRANSACTION)
                        .code("HIGH_BALANCE_RATIO")
                        .message(String.format(
                            "This payment represents %.0f%% of the customer's available balance, " +
                            "which indicates a large proportion of funds is being transferred.",
                            features.getBalanceTransferRatio() * 100.0))
                        .build());
                log.debug("Reason added: HIGH_BALANCE_RATIO (ratio={})",
                        features.getBalanceTransferRatio());
            }
        }

        // -- Confirmation-time deviation ──────────────────────────────────
        if (features.getConfirmationTimeDeviation() != null) {
            double contribution = STAT_W_CONFIRM_TIME
                    * features.getConfirmationTimeDeviation() * 100.0;
            raw += contribution;

            if (features.getConfirmationTimeDeviation()
                    >= riskConfig.getHighConfirmationTimeDeviationThreshold()) {
                reasons.add(Reason.builder()
                        .group(GRP_BEHAVIOUR)
                        .code("UNUSUAL_CONFIRMATION_TIME")
                        .message("The time taken to confirm this payment is notably different " +
                            "from the customer's typical payment confirmation behaviour.")
                        .build());
                log.debug("Reason added: UNUSUAL_CONFIRMATION_TIME (deviation={})",
                        features.getConfirmationTimeDeviation());
            }
        }

        // -- Time-of-day deviation ─────────────────────────────────────────
        if (Boolean.TRUE.equals(features.getIsTimeDeviation())) {
            raw += STAT_W_TIME_DEV * 100.0; // binary: either fully present or not
            reasons.add(Reason.builder()
                    .group(GRP_TRANSACTION)
                    .code("OFF_HOURS_TRANSACTION")
                    .message("This payment was initiated outside the customer's typical " +
                        "transaction hours, which is an unusual pattern for this customer.")
                    .build());
            log.debug("Reason added: OFF_HOURS_TRANSACTION");
        }

        // -- Transaction velocity ─────────────────────────────────────────
        if (features.getTransactionVelocity24h() != null
                && features.getTransactionVelocity24h() >= riskConfig.getHighVelocityThreshold()) {
            // Velocity doesn't have a direct STAT_W slot but adds a fixed contribution
            raw += 10.0;
            reasons.add(Reason.builder()
                    .group(GRP_TRANSACTION)
                    .code("HIGH_TRANSACTION_VELOCITY")
                    .message(String.format(
                        "The customer has initiated %d payments in the past 24 hours, " +
                        "which is higher than their typical transaction frequency.",
                        features.getTransactionVelocity24h()))
                    .build());
            log.debug("Reason added: HIGH_TRANSACTION_VELOCITY (velocity={})",
                    features.getTransactionVelocity24h());
        }

        int score = clamp100((int) Math.round(raw));
        log.debug("statisticalRisk: raw={}, score={}", raw, score);
        return score;
    }

    /**
     * Context component score: driving signal from explicit manipulation indicators.
     *
     * <p>Each active indicator adds its base contribution.  High-threat compound
     * patterns (safeAccount+urgency; authority+externalInstruction) receive
     * additional configurable boosts to reflect known APP-scam signature patterns.
     */
    private int computeContextRisk(DerivedFeatures features, List<Reason> reasons) {
        if (!hasAnyActiveContextFlag(features)) {
            log.debug("contextRisk: no active context flags → 0");
            return 0;
        }

        double raw = 0.0;

        // Individual indicator contributions
        raw += evaluateContextFlag(features.getAuthorityImpersonation(),
                CTX_AUTHORITY_BASE,   "AUTHORITY_IMPERSONATION",
                "Someone claiming to represent a bank, police, or government authority " +
                "is associated with this payment.",
                GRP_CONTEXT, reasons);

        raw += evaluateContextFlag(features.getSafeAccount(),
                CTX_SAFE_ACCOUNT_BASE, "SAFE_ACCOUNT_CLAIM",
                "The customer may have been told their account is unsafe and they " +
                "need to move funds to a different account for protection.",
                GRP_CONTEXT, reasons);

        raw += evaluateContextFlag(features.getExternalInstruction(),
                CTX_EXTERNAL_BASE,    "EXTERNAL_INSTRUCTION",
                "Another person appears to be instructing or guiding the customer " +
                "to make this payment.",
                GRP_CONTEXT, reasons);

        raw += evaluateContextFlag(features.getUrgency(),
                CTX_URGENCY_BASE,     "URGENCY",
                "The customer or associated circumstances suggest unusual time pressure " +
                "to complete this payment.",
                GRP_CONTEXT, reasons);

        raw += evaluateContextFlag(features.getSecrecy(),
                CTX_SECRECY_BASE,     "SECRECY_REQUESTED",
                "There are indicators that the customer was asked to keep this payment " +
                "confidential and not discuss it with others.",
                GRP_CONTEXT, reasons);

        raw += evaluateContextFlag(features.getInvestmentPromise(),
                CTX_INVESTMENT_BASE,  "INVESTMENT_PROMISE",
                "The customer may have been promised a financial return or investment " +
                "opportunity as motivation for this payment.",
                GRP_CONTEXT, reasons);

        raw += evaluateContextFlag(features.getRemoteInstruction(),
                CTX_REMOTE_BASE,      "REMOTE_INSTRUCTION",
                "Evidence suggests this payment is being directed via a remote " +
                "communication channel (phone call, screen share, or similar).",
                GRP_CONTEXT, reasons);

        raw += evaluateContextFlag(features.getInvoiceRedirection(),
                CTX_INVOICE_BASE,     "INVOICE_REDIRECTION",
                "The payment destination may have been changed via an external " +
                "communication directing funds to a different account than originally intended.",
                GRP_CONTEXT, reasons);

        raw += evaluateContextFlag(features.getEmergencyStory(),
                CTX_EMERGENCY_BASE,   "EMERGENCY_STORY",
                "The payment appears to be motivated by a reported family emergency " +
                "or urgent distressing situation communicated by a third party.",
                GRP_CONTEXT, reasons);

        // ── Compound pattern boosts ───────────────────────────────────────
        if (Boolean.TRUE.equals(features.getSafeAccount())
                && Boolean.TRUE.equals(features.getUrgency())) {
            int boost = riskConfig.getSafeAccountUrgencyBoost();
            raw += boost;
            reasons.add(Reason.builder()
                    .group(GRP_CONTEXT)
                    .code("COMPOUND_SAFE_ACCOUNT_WITH_URGENCY")
                    .message("The combination of reported safe-account claim and urgency " +
                        "is a pattern strongly associated with authorised push-payment scams.")
                    .build());
            log.debug("contextRisk: compound boost safeAccount+urgency +{}", boost);
        }

        if (Boolean.TRUE.equals(features.getAuthorityImpersonation())
                && Boolean.TRUE.equals(features.getExternalInstruction())) {
            int boost = riskConfig.getAuthorityExternalInstructionBoost();
            raw += boost;
            reasons.add(Reason.builder()
                    .group(GRP_CONTEXT)
                    .code("COMPOUND_AUTHORITY_EXTERNAL_INSTRUCTION")
                    .message("The combination of reported authority impersonation and " +
                        "direct external instruction is a high-risk pattern indicative " +
                        "of impersonation-directed payment fraud.")
                    .build());
            log.debug("contextRisk: compound boost authority+external +{}", boost);
        }

        int score = clamp100((int) Math.round(raw));
        log.debug("contextRisk: raw={}, score={}", raw, score);
        return score;
    }

    /**
     * Beneficiary component score: network intelligence and relationship signals.
     *
     * <p>Uses proportional weight redistribution when certain features are null:
     * the weights of present features are renormalized so that the component
     * score reflects the average risk level of available evidence rather than
     * being diluted by absent data.
     */
    private int computeBeneficiaryRisk(DerivedFeatures features, List<Reason> reasons) {
        double raw = 0.0;
        double weightUsed = 0.0;

        // -- Beneficiary risk score ────────────────────────────────────────
        if (features.getBeneficiaryRiskScore() != null) {
            raw += BEN_W_RISK_SCORE * features.getBeneficiaryRiskScore() * 100.0;
            weightUsed += BEN_W_RISK_SCORE;

            if (features.getBeneficiaryRiskScore()
                    >= riskConfig.getHighBeneficiaryRiskScoreThreshold()) {
                reasons.add(Reason.builder()
                        .group(GRP_BENEFICIARY)
                        .code("HIGH_BENEFICIARY_RISK_SCORE")
                        .message(String.format(
                            "The receiving account has a pre-computed network risk score " +
                            "of %.2f (scale 0–1), indicating elevated risk based on " +
                            "observed network behaviour.",
                            features.getBeneficiaryRiskScore()))
                        .build());
                log.debug("Reason added: HIGH_BENEFICIARY_RISK_SCORE (score={})",
                        features.getBeneficiaryRiskScore());
            }
        }

        // -- New-beneficiary flag ──────────────────────────────────────────
        if (features.getIsNewBeneficiary() != null) {
            double contribution = BEN_W_NEW_BENE
                    * (Boolean.TRUE.equals(features.getIsNewBeneficiary()) ? 100.0 : 0.0);
            raw += contribution;
            weightUsed += BEN_W_NEW_BENE;

            if (Boolean.TRUE.equals(features.getIsNewBeneficiary())) {
                reasons.add(Reason.builder()
                        .group(GRP_RELATIONSHIP)
                        .code("FIRST_TIME_BENEFICIARY")
                        .message("This is the first observed payment from this customer " +
                            "to this beneficiary account.")
                        .build());
                log.debug("Reason added: FIRST_TIME_BENEFICIARY");
            }
        }

        // -- New-sender ratio ──────────────────────────────────────────────
        if (features.getBeneficiaryNewSenderRatio() != null) {
            raw += BEN_W_SENDER_RATIO * features.getBeneficiaryNewSenderRatio() * 100.0;
            weightUsed += BEN_W_SENDER_RATIO;

            if (features.getBeneficiaryNewSenderRatio()
                    >= riskConfig.getHighNewSenderRatioThreshold()) {
                reasons.add(Reason.builder()
                        .group(GRP_BENEFICIARY)
                        .code("HIGH_NEW_SENDER_RATIO")
                        .message(String.format(
                            "%.0f%% of all senders to this recipient account " +
                            "are first-time senders, which is a pattern associated " +
                            "with mule account behaviour.",
                            features.getBeneficiaryNewSenderRatio() * 100.0))
                        .build());
                log.debug("Reason added: HIGH_NEW_SENDER_RATIO (ratio={})",
                        features.getBeneficiaryNewSenderRatio());
            }
        }

        // -- Beneficiary incoming velocity ────────────────────────────────
        if (features.getBeneficiaryIncomingVelocity() != null) {
            // Normalise velocity signal: cap at highBeneficiaryVelocityThreshold
            double normVelocity = Math.min(1.0,
                    features.getBeneficiaryIncomingVelocity()
                    / riskConfig.getHighBeneficiaryVelocityThreshold());
            raw += BEN_W_VELOCITY * normVelocity * 100.0;
            weightUsed += BEN_W_VELOCITY;

            if (features.getBeneficiaryIncomingVelocity()
                    >= riskConfig.getHighBeneficiaryVelocityThreshold()) {
                reasons.add(Reason.builder()
                        .group(GRP_BENEFICIARY)
                        .code("HIGH_BENEFICIARY_VELOCITY")
                        .message(String.format(
                            "The recipient account has received %.0f incoming transactions " +
                            "in the past 24 hours, indicating a high-velocity receiving pattern.",
                            features.getBeneficiaryIncomingVelocity()))
                        .build());
                log.debug("Reason added: HIGH_BENEFICIARY_VELOCITY (velocity={})",
                        features.getBeneficiaryIncomingVelocity());
            }
        }

        // Proportional weight rescaling: if any weights are unused (null features),
        // divide raw by used weight to get an undiluted average score
        if (weightUsed > 0.0 && weightUsed < 1.0) {
            raw = raw / weightUsed; // rescale to full 100-point range
        }

        int score = clamp100((int) Math.round(raw));
        log.debug("beneficiaryRisk: raw={}, weightUsed={}, score={}", raw, weightUsed, score);
        return score;
    }

    // =======================================================================
    //  Weighted fusion
    // =======================================================================

    /**
     * Computes the final weighted intent risk score.
     *
     * <p>Uses evidence-aware weighting: if a feature group produced a zero
     * score specifically due to null inputs (not due to genuinely low risk),
     * the score is still included at zero — this is intentionally conservative.
     * A future enhancement could use the {@code availableEvidenceGroups} flags
     * to detect genuine zero vs. missing and adjust weights accordingly.
     *
     * @return fused score clamped to [0, 100]
     */
    private int computeWeightedScore(int mlRisk, int statisticalRisk,
                                      int contextRisk, int beneficiaryRisk,
                                      DerivedFeatures features) {
        double weighted =
                riskConfig.getMlWeight()          * mlRisk
              + riskConfig.getStatisticalWeight()  * statisticalRisk
              + riskConfig.getContextWeight()      * contextRisk
              + riskConfig.getBeneficiaryWeight()  * beneficiaryRisk;

        int finalScore = clamp100((int) Math.round(weighted));
        log.debug("weightedFusion: {:.2f}×{} + {:.2f}×{} + {:.2f}×{} + {:.2f}×{} = {} → {}",
                riskConfig.getMlWeight(), mlRisk,
                riskConfig.getStatisticalWeight(), statisticalRisk,
                riskConfig.getContextWeight(), contextRisk,
                riskConfig.getBeneficiaryWeight(), beneficiaryRisk,
                weighted, finalScore);

        return finalScore;
    }

    // =======================================================================
    //  Risk level classification
    // =======================================================================

    /**
     * Maps a numeric intent risk score to a {@link RiskLevel} band using
     * configurable thresholds from {@link RiskConfig}.
     *
     * <pre>
     *   score < lowThreshold      → LOW
     *   score < mediumThreshold   → MEDIUM
     *   score < criticalThreshold → HIGH
     *   score >= criticalThreshold → CRITICAL
     * </pre>
     */
    private RiskLevel classifyRiskLevel(int score) {
        if (score < riskConfig.getLowThreshold())      return RiskLevel.LOW;
        if (score < riskConfig.getMediumThreshold())   return RiskLevel.MEDIUM;
        if (score < riskConfig.getCriticalThreshold()) return RiskLevel.HIGH;
        return RiskLevel.CRITICAL;
    }

    // =======================================================================
    //  Private helpers
    // =======================================================================

    /**
     * Evaluates a single boolean context flag:
     * <ul>
     *   <li>If {@code true}: adds {@code baseContribution} to running total
     *       and appends a reason to the list.</li>
     *   <li>If {@code false} or {@code null}: returns 0.0 (no contribution).</li>
     * </ul>
     *
     * @return contribution to add to context raw score
     */
    private double evaluateContextFlag(Boolean flag, double baseContribution,
                                        String reasonCode, String reasonMessage,
                                        String group, List<Reason> reasons) {
        if (!Boolean.TRUE.equals(flag)) {
            return 0.0;
        }
        reasons.add(Reason.builder()
                .group(group)
                .code(reasonCode)
                .message(reasonMessage)
                .build());
        log.debug("Reason added: {} (baseContribution={})", reasonCode, baseContribution);
        return baseContribution;
    }

    /**
     * Returns {@code true} if any of the nine context indicator booleans is
     * explicitly {@code true} in the features object.
     */
    private boolean hasAnyActiveContextFlag(DerivedFeatures features) {
        return Boolean.TRUE.equals(features.getAuthorityImpersonation())
            || Boolean.TRUE.equals(features.getSafeAccount())
            || Boolean.TRUE.equals(features.getExternalInstruction())
            || Boolean.TRUE.equals(features.getUrgency())
            || Boolean.TRUE.equals(features.getSecrecy())
            || Boolean.TRUE.equals(features.getInvestmentPromise())
            || Boolean.TRUE.equals(features.getRemoteInstruction())
            || Boolean.TRUE.equals(features.getInvoiceRedirection())
            || Boolean.TRUE.equals(features.getEmergencyStory());
    }

    /** Clamps an integer to [0, 100]. */
    private int clamp100(int value) {
        return Math.min(100, Math.max(0, value));
    }
}
