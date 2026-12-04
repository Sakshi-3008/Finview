package com.intentsecurity.rules;

import com.intentsecurity.config.InterventionConfig;
import com.intentsecurity.config.RiskConfig;
import com.intentsecurity.dto.DerivedFeatures;
import com.intentsecurity.dto.FusedRiskResult;
import com.intentsecurity.model.Assessment.Intervention;
import com.intentsecurity.model.Recommendation;
import com.intentsecurity.model.RiskLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Rule-based intervention selection engine.
 *
 * <h2>Principle of least disruption</h2>
 * The engine always selects the <em>least disruptive intervention justified
 * by the available evidence</em>.  A customer should receive the most
 * targeted question that the evidence supports — not a generic fraud warning.
 *
 * <h2>Intervention selection priority</h2>
 * <ol>
 *   <li>If risk is LOW → no intervention; return PROCEED.</li>
 *   <li>If risk is CRITICAL → HUMAN_REVIEW immediately; no question asked.</li>
 *   <li>If risk is HIGH → HOLD; optional contextual question if strong context indicators present.</li>
 *   <li>If risk is MEDIUM (uncertain band) → pick the most specific CONTEXTUAL_QUESTION:
 *       <ul>
 *         <li>authority / impersonation evidence → AUTHORITY_VERIFICATION_CHECK</li>
 *         <li>safe-account evidence → SAFE_ACCOUNT_CHECK</li>
 *         <li>investment promise → INVESTMENT_CONTEXT_CHECK</li>
 *         <li>invoice redirection → INVOICE_REDIRECTION_CHECK</li>
 *         <li>emergency story → EMERGENCY_STORY_CHECK</li>
 *         <li>external instruction / urgency / remote → EXTERNAL_INSTRUCTION_CHECK</li>
 *         <li>no dominant pattern → GENERAL_SCAM_AWARENESS_CHECK</li>
 *       </ul>
 *   </li>
 * </ol>
 *
 * <h2>Important semantics</h2>
 * Questions are contextual evidence acquisition, not ground truth.
 * A YES response does not automatically confirm a scam; a NO response
 * does not confirm legitimacy.  The risk update engine re-evaluates
 * risk probabilistically after receiving any response.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class InterventionRuleEngine {

    private final InterventionConfig interventionConfig;
    private final RiskConfig          riskConfig;

    // -----------------------------------------------------------------------
    //  Intervention type strings (canonical values matching spec Section 12)
    // -----------------------------------------------------------------------

    private static final String TYPE_NONE                         = "NONE";
    private static final String TYPE_CONTEXTUAL_QUESTION          = "CONTEXTUAL_QUESTION";
    private static final String TYPE_ADDITIONAL_CONFIRMATION      = "ADDITIONAL_CONFIRMATION";
    private static final String TYPE_COOLING_PERIOD               = "COOLING_PERIOD_RECOMMENDATION";
    private static final String TYPE_HOLD_RECOMMENDATION          = "HOLD_RECOMMENDATION";
    private static final String TYPE_HUMAN_REVIEW                 = "HUMAN_REVIEW";

    // =======================================================================
    //  Primary API
    // =======================================================================

    /**
     * Selects the optimal intervention for an assessment given the fused risk
     * result and the derived features.
     *
     * <p>Also derives the final {@link Recommendation} — the two are coupled
     * because the recommendation (PROCEED / VERIFY / HOLD / HUMAN_REVIEW)
     * depends on whether and what intervention was selected.
     *
     * @param fusedRisk the output of the risk fusion service
     * @param features  the derived features (used to select the most targeted question)
     * @return a fully populated {@link InterventionDecision} — never null
     */
    public InterventionDecision selectIntervention(FusedRiskResult fusedRisk,
                                                    DerivedFeatures features) {
        int score = fusedRisk.getIntentRiskScore();
        RiskLevel level = fusedRisk.getRiskLevel();

        log.debug("selectIntervention: score={}, riskLevel={}", score, level);

        return switch (level) {
            case LOW      -> buildNoIntervention(score);
            case CRITICAL -> buildHumanReview(score);
            case HIGH     -> buildHoldDecision(score, features);
            case MEDIUM   -> buildContextualQuestion(score, features);
        };
    }

    // =======================================================================
    //  Decision builders
    // =======================================================================

    private InterventionDecision buildNoIntervention(int score) {
        log.info("selectIntervention: score={} → PROCEED / no intervention", score);
        return InterventionDecision.builder()
                .recommendation(Recommendation.PROCEED)
                .intervention(Intervention.builder()
                        .required(false)
                        .type(TYPE_NONE)
                        .code("NONE")
                        .question(null)
                        .build())
                .requiresVerification(false)
                .build();
    }

    private InterventionDecision buildHumanReview(int score) {
        log.info("selectIntervention: score={} → HUMAN_REVIEW (CRITICAL)", score);
        return InterventionDecision.builder()
                .recommendation(Recommendation.HUMAN_REVIEW)
                .intervention(Intervention.builder()
                        .required(true)
                        .type(TYPE_HUMAN_REVIEW)
                        .code("ESCALATE_TO_ANALYST")
                        .question(null)
                        .build())
                .requiresVerification(false)
                .build();
    }

    private InterventionDecision buildHoldDecision(int score, DerivedFeatures features) {
        // For HIGH risk: recommend HOLD. If strong context signals exist, also
        // return a contextual question so the bank can still gather evidence.
        boolean hasContext = hasHighThreatContext(features);
        log.info("selectIntervention: score={} → HOLD (hasContextSignal={})", score, hasContext);

        Intervention intervention;
        if (hasContext) {
            // Provide a question alongside HOLD so the bank can document evidence
            String code     = selectBestContextCode(features);
            String question = interventionConfig.getQuestion(code);
            intervention = Intervention.builder()
                    .required(true)
                    .type(TYPE_HOLD_RECOMMENDATION)
                    .code(code)
                    .question(question)
                    .build();
        } else {
            intervention = Intervention.builder()
                    .required(true)
                    .type(TYPE_HOLD_RECOMMENDATION)
                    .code("HOLD_PENDING_REVIEW")
                    .question(null)
                    .build();
        }

        return InterventionDecision.builder()
                .recommendation(Recommendation.HOLD)
                .intervention(intervention)
                .requiresVerification(false)
                .build();
    }

    private InterventionDecision buildContextualQuestion(int score, DerivedFeatures features) {
        String code     = selectBestContextCode(features);
        String question = interventionConfig.getQuestion(code);

        log.info("selectIntervention: score={} → VERIFY / interventionCode={}", score, code);

        Intervention intervention = Intervention.builder()
                .required(true)
                .type(TYPE_CONTEXTUAL_QUESTION)
                .code(code)
                .question(question)
                .build();

        return InterventionDecision.builder()
                .recommendation(Recommendation.VERIFY)
                .intervention(intervention)
                .requiresVerification(true)
                .build();
    }

    // =======================================================================
    //  Context code selection logic
    // =======================================================================

    /**
     * Selects the single most specific intervention code based on which
     * context indicators and feature signals are present.
     *
     * <p>Priority is determined by the severity and specificity of individual
     * manipulation patterns, from highest-threat (authority impersonation) to
     * most general (general scam awareness check).
     *
     * @param features derived features
     * @return the most appropriate intervention code string
     */
    private String selectBestContextCode(DerivedFeatures features) {

        // 1. Authority impersonation — highest-priority specific question
        if (Boolean.TRUE.equals(features.getAuthorityImpersonation())) {
            return InterventionConfig.CODE_AUTHORITY_CHECK;
        }

        // 2. Safe-account claim — classic "move your money" pattern
        if (Boolean.TRUE.equals(features.getSafeAccount())) {
            return InterventionConfig.CODE_SAFE_ACCOUNT_CHECK;
        }

        // 3. Investment promise — romance/investment scam pattern
        if (Boolean.TRUE.equals(features.getInvestmentPromise())) {
            return InterventionConfig.CODE_INVESTMENT_CHECK;
        }

        // 4. Invoice redirection — business payment fraud
        if (Boolean.TRUE.equals(features.getInvoiceRedirection())) {
            return InterventionConfig.CODE_INVOICE_REDIRECT_CHECK;
        }

        // 5. Emergency story
        if (Boolean.TRUE.equals(features.getEmergencyStory())) {
            return InterventionConfig.CODE_EMERGENCY_CHECK;
        }

        // 6. External instruction / urgency / remote instruction — coaching patterns
        if (Boolean.TRUE.equals(features.getExternalInstruction())
                || Boolean.TRUE.equals(features.getUrgency())
                || Boolean.TRUE.equals(features.getRemoteInstruction())) {
            return InterventionConfig.CODE_EXTERNAL_INSTRUCTION;
        }

        // 7. Statistical anomaly without a clear context pattern:
        //    use general scam awareness check
        return InterventionConfig.CODE_GENERAL_SCAM_CHECK;
    }

    /**
     * Returns {@code true} if any high-threat context flag is explicitly active.
     * Used to decide whether to attach a question to a HOLD recommendation.
     */
    private boolean hasHighThreatContext(DerivedFeatures features) {
        return Boolean.TRUE.equals(features.getAuthorityImpersonation())
            || Boolean.TRUE.equals(features.getSafeAccount())
            || Boolean.TRUE.equals(features.getExternalInstruction())
            || Boolean.TRUE.equals(features.getInvestmentPromise())
            || Boolean.TRUE.equals(features.getInvoiceRedirection())
            || Boolean.TRUE.equals(features.getEmergencyStory());
    }

    // =======================================================================
    //  Result record
    // =======================================================================

    /**
     * Immutable result of one intervention selection decision.
     * Carries both the {@link Recommendation} and the selected
     * {@link Intervention} so the assessment service only needs to call
     * this engine once.
     */
    @lombok.Builder
    @lombok.Value
    public static class InterventionDecision {

        /** Final recommendation for this assessment. */
        Recommendation recommendation;

        /** The selected intervention (may be of type NONE). */
        Intervention intervention;

        /**
         * {@code true} if this assessment is being parked in
         * {@code NEEDS_VERIFICATION} state awaiting a customer response.
         */
        boolean requiresVerification;
    }
}
