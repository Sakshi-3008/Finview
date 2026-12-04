package com.intentsecurity.adapter;

import com.intentsecurity.config.RiskConfig;
import com.intentsecurity.dto.DerivedFeatures;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Development / standalone mock implementation of {@link RiskModelAdapter}.
 *
 * <h2>What this is</h2>
 * This adapter provides a calibrated, non-linear heuristic that approximates
 * XGBoost classification behaviour using tabular feature rules.  It is designed
 * to produce plausible, monotone risk signals that exercise the full fusion and
 * intervention pipeline without requiring any external model service.
 *
 * <h2>What this is NOT</h2>
 * <ul>
 *   <li>This is <strong>NOT</strong> a trained XGBoost model.</li>
 *   <li>This is <strong>NOT</strong> a Logistic Regression baseline.</li>
 *   <li>This is <strong>NOT</strong> a production fraud detector.</li>
 *   <li>It produces <strong>heuristic estimates</strong>, clearly labelled
 *       as {@code modelType = "MOCK_HEURISTIC"} in every output.</li>
 * </ul>
 *
 * <h2>Activation</h2>
 * This component is active whenever no other {@link RiskModelAdapter} bean is
 * present in the application context (via {@code @ConditionalOnMissingBean}).
 * In production, deploy and register an {@code XGBoostRestAdapter} or
 * {@code OnnxRuntimeAdapter} implementation to replace this automatically.
 *
 * <h2>Heuristic design</h2>
 * The probability is computed as a weighted sigmoid combination of feature
 * signals, approximating the non-linear interaction behaviour of a tree ensemble:
 * <ol>
 *   <li>Amount deviation — primary signal from personalised baseline.</li>
 *   <li>Balance-transfer ratio — funds-draining indicator.</li>
 *   <li>New-beneficiary flag — first-time recipient risk.</li>
 *   <li>Confirmation-time deviation — behavioural anomaly signal.</li>
 *   <li>Beneficiary risk score — pre-computed network intelligence.</li>
 *   <li>Context indicators — explicit manipulation flags (highest individual weight).</li>
 * </ol>
 *
 * <h2>Feature contributions (pseudo-SHAP)</h2>
 * Each contributing feature's weighted score is stored in the
 * {@link RiskModelAdapter.ModelPrediction#featureContributions()} map.
 * These are <em>not</em> true SHAP values; they are proportional influence
 * scores whose relative magnitudes indicate the strongest evidence signals.
 * The {@link com.intentsecurity.service.RiskFusionService} uses them for
 * evidence reason generation.
 */
@Component
@ConditionalOnMissingBean(value = RiskModelAdapter.class, ignored = MockXGBoostRiskModelAdapter.class)
@Slf4j
@RequiredArgsConstructor
public class MockXGBoostRiskModelAdapter implements RiskModelAdapter {

    private final RiskConfig riskConfig;

    // -----------------------------------------------------------------------
    //  Feature signal weights (tuning knobs within the mock adapter)
    //  These are NOT calibrated; they are plausible starting points.
    // -----------------------------------------------------------------------

    private static final double W_AMOUNT_DEVIATION     = 0.20;
    private static final double W_BALANCE_RATIO        = 0.15;
    private static final double W_NEW_BENEFICIARY      = 0.15;
    private static final double W_CONFIRMATION_TIME    = 0.10;
    private static final double W_BENEFICIARY_RISK     = 0.15;
    private static final double W_CONTEXT_INDICATOR    = 0.25; // per active indicator contribution

    /** Sigmoid steepness parameter — controls how sharply probability rises with raw score. */
    private static final double SIGMOID_K = 6.0;

    // -----------------------------------------------------------------------
    //  Public API
    // -----------------------------------------------------------------------

    /**
     * {@inheritDoc}
     *
     * <p>Null features are treated as zero-contribution (conservative neutral),
     * not as high risk.  This ensures that missing evidence does not inflate
     * the ML component's probability output.
     */
    @Override
    public ModelPrediction predict(DerivedFeatures features) {
        log.debug("[MOCK_HEURISTIC] predict() called — this is NOT a trained model output");

        Map<String, Double> contributions = new LinkedHashMap<>();
        double rawScore = 0.0;

        // ── 1. Amount deviation ───────────────────────────────────────────
        // amountDeviation is already normalised [0,1] by FeatureService
        double amountContrib = W_AMOUNT_DEVIATION * safeDouble(features.getAmountDeviation());
        contributions.put("amountDeviation", amountContrib);
        rawScore += amountContrib;

        // ── 2. Balance-transfer ratio ─────────────────────────────────────
        double balanceContrib = W_BALANCE_RATIO * safeDouble(features.getBalanceTransferRatio());
        contributions.put("balanceTransferRatio", balanceContrib);
        rawScore += balanceContrib;

        // ── 3. New-beneficiary flag ───────────────────────────────────────
        double newBeneficiaryContrib = W_NEW_BENEFICIARY
                * (Boolean.TRUE.equals(features.getIsNewBeneficiary()) ? 1.0 : 0.0);
        contributions.put("isNewBeneficiary", newBeneficiaryContrib);
        rawScore += newBeneficiaryContrib;

        // ── 4. Confirmation-time deviation ────────────────────────────────
        // Also normalised [0,1] by FeatureService
        double confirmationContrib = W_CONFIRMATION_TIME
                * safeDouble(features.getConfirmationTimeDeviation());
        contributions.put("confirmationTimeDeviation", confirmationContrib);
        rawScore += confirmationContrib;

        // ── 5. Beneficiary risk score ─────────────────────────────────────
        double beneficiaryContrib = W_BENEFICIARY_RISK
                * safeDouble(features.getBeneficiaryRiskScore());
        contributions.put("beneficiaryRiskScore", beneficiaryContrib);
        rawScore += beneficiaryContrib;

        // ── 6. Manipulation context indicators ───────────────────────────
        // Each active indicator contributes additively.
        // High-threat compound combinations (safeAccount + urgency) amplify further.
        double contextContrib = computeContextContribution(features, contributions);
        rawScore += contextContrib;

        // ── 7. Non-linear sigmoid squash to [0, 1] ───────────────────────
        // sigmoid(x) = 1 / (1 + exp(-k * (x - 0.5)))
        // At rawScore = 0.5 → probability ≈ 0.5
        // At rawScore = 0.0 → probability ≈ sigmoid(-3) ≈ 0.05
        // At rawScore = 1.0 → probability ≈ sigmoid(+3) ≈ 0.95
        double probability = sigmoid(rawScore);

        log.info(
            "[MOCK_HEURISTIC] rawScore={:.4f}, probability={:.4f}, contributions={}  " +
            "| modelType=MOCK_HEURISTIC | NOT a trained XGBoost output",
            rawScore, probability, contributions
        );

        return new ModelPrediction(
                clamp01(probability),
                "MOCK_HEURISTIC",
                riskConfig.getModelVersion(),
                contributions
        );
    }

    // =======================================================================
    //  Private helpers
    // =======================================================================

    /**
     * Computes the aggregate context contribution from all nine manipulation
     * indicator flags.  Models that a single flag is already significant, and
     * that certain combinations are highly correlated with known APP scam patterns.
     *
     * @param features      derived features containing boolean context flags
     * @param contributions mutable map to receive individual indicator contributions
     * @return total context contribution to the raw score
     */
    private double computeContextContribution(DerivedFeatures features,
                                               Map<String, Double> contributions) {
        double total = 0.0;
        int activeCount = 0;

        // Individual indicator contributions
        total += addContextFlag("authorityImpersonation",
                features.getAuthorityImpersonation(), 0.30, contributions);
        if (Boolean.TRUE.equals(features.getAuthorityImpersonation())) activeCount++;

        total += addContextFlag("safeAccount",
                features.getSafeAccount(), 0.35, contributions);
        if (Boolean.TRUE.equals(features.getSafeAccount())) activeCount++;

        total += addContextFlag("externalInstruction",
                features.getExternalInstruction(), 0.30, contributions);
        if (Boolean.TRUE.equals(features.getExternalInstruction())) activeCount++;

        total += addContextFlag("urgency",
                features.getUrgency(), 0.20, contributions);
        if (Boolean.TRUE.equals(features.getUrgency())) activeCount++;

        total += addContextFlag("secrecy",
                features.getSecrecy(), 0.20, contributions);
        if (Boolean.TRUE.equals(features.getSecrecy())) activeCount++;

        total += addContextFlag("investmentPromise",
                features.getInvestmentPromise(), 0.25, contributions);
        if (Boolean.TRUE.equals(features.getInvestmentPromise())) activeCount++;

        total += addContextFlag("remoteInstruction",
                features.getRemoteInstruction(), 0.20, contributions);
        if (Boolean.TRUE.equals(features.getRemoteInstruction())) activeCount++;

        total += addContextFlag("invoiceRedirection",
                features.getInvoiceRedirection(), 0.25, contributions);
        if (Boolean.TRUE.equals(features.getInvoiceRedirection())) activeCount++;

        total += addContextFlag("emergencyStory",
                features.getEmergencyStory(), 0.20, contributions);
        if (Boolean.TRUE.equals(features.getEmergencyStory())) activeCount++;

        // --- Compound pattern boosts ---
        // safeAccount + urgency = classic "move money to safety now" pattern
        if (Boolean.TRUE.equals(features.getSafeAccount())
                && Boolean.TRUE.equals(features.getUrgency())) {
            double boost = 0.15;
            contributions.put("compound_safeAccount_urgency", boost);
            total += boost;
            log.debug("[MOCK_HEURISTIC] compound boost: safeAccount+urgency +{}", boost);
        }

        // authorityImpersonation + externalInstruction = impersonation-directed payment
        if (Boolean.TRUE.equals(features.getAuthorityImpersonation())
                && Boolean.TRUE.equals(features.getExternalInstruction())) {
            double boost = 0.12;
            contributions.put("compound_authority_external", boost);
            total += boost;
            log.debug("[MOCK_HEURISTIC] compound boost: authority+externalInstruction +{}", boost);
        }

        // Apply W_CONTEXT_INDICATOR weight to the raw sum
        // This keeps total context contribution bounded relative to other features
        double weightedTotal = W_CONTEXT_INDICATOR * total;
        contributions.put("contextTotal_weighted", weightedTotal);

        log.debug("[MOCK_HEURISTIC] context: activeCount={}, rawContextTotal={}, weighted={}",
                activeCount, total, weightedTotal);

        return weightedTotal;
    }

    /**
     * Adds a single boolean context flag's contribution to the map and returns it.
     *
     * @param name          feature name key
     * @param value         boxed boolean flag value (may be null = UNKNOWN)
     * @param baseWeight    the raw weight for this indicator when true
     * @param contributions output map to record contribution
     * @return contribution value (0.0 if null or false)
     */
    private double addContextFlag(String name, Boolean value,
                                   double baseWeight,
                                   Map<String, Double> contributions) {
        double contrib = Boolean.TRUE.equals(value) ? baseWeight : 0.0;
        if (Boolean.TRUE.equals(value)) {
            contributions.put(name, contrib);
        }
        return contrib;
    }

    /**
     * Sigmoid function: {@code 1 / (1 + exp(-k * (x - 0.5)))}.
     * Maps raw score (typically [0, ~2]) into probability [0, 1].
     * The {@code - 0.5} shift centres the inflection point at mid-scale input.
     */
    private double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-SIGMOID_K * (x - 0.5)));
    }

    /**
     * Null-safe Double to double: returns 0.0 for null inputs.
     * Used conservatively — missing features contribute nothing to the score.
     */
    private double safeDouble(Double value) {
        return (value != null) ? value : 0.0;
    }

    /** Clamps a double to [0.0, 1.0]. */
    private double clamp01(double v) {
        return Math.min(1.0, Math.max(0.0, v));
    }
}
