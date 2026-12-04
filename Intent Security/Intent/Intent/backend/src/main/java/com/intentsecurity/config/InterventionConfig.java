package com.intentsecurity.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * Externally configurable intervention question templates and classification
 * thresholds for the targeted intervention rule engine.
 *
 * <h2>Design principle</h2>
 * Intervention questions are <strong>not</strong> scattered through rule code.
 * They live in {@code application.yml} under the {@code intent.intervention}
 * prefix, making it possible to:
 * <ul>
 *   <li>A/B test different question phrasings without code changes.</li>
 *   <li>Localise questions for different bank clients.</li>
 *   <li>Add new intervention codes without modifying service logic.</li>
 * </ul>
 *
 * <h2>Example application.yml block</h2>
 * <pre>
 * intent:
 *   intervention:
 *     medium-risk-threshold: 30
 *     high-risk-auto-hold-threshold: 80
 *     uncertain-band-lower: 30
 *     uncertain-band-upper: 80
 *     questions:
 *       AUTHORITY_VERIFICATION_CHECK: >
 *         Has anyone claiming to represent your bank, police, government,
 *         or another organisation asked you to make this payment?
 *       SAFE_ACCOUNT_CHECK: >
 *         Has anyone told you that your current account or money is unsafe
 *         and that you need to transfer it to another account?
 *       EXTERNAL_INSTRUCTION_CHECK: >
 *         Is another person currently instructing or guiding you to make
 *         this payment?
 *       INVESTMENT_CONTEXT_CHECK: >
 *         Are you making this payment because someone or a platform recently
 *         promised you an investment opportunity or financial return?
 *       EMERGENCY_STORY_CHECK: >
 *         Did you receive a message about a family emergency or urgent
 *         situation that prompted you to make this payment?
 *       GENERAL_SCAM_AWARENESS_CHECK: >
 *         Before proceeding, please confirm: are you making this payment
 *         entirely of your own free will, and not because of any pressure,
 *         urgency, or instruction from another person?
 * </pre>
 */
@Configuration
@ConfigurationProperties(prefix = "intent.intervention")
@Data
public class InterventionConfig {

    // =======================================================================
    //  Risk band thresholds for intervention selection
    // =======================================================================

    /**
     * Minimum intent risk score that triggers an intervention.
     * Scores below this → PROCEED (no intervention needed).
     * Default: 30 (aligned with RiskConfig.lowThreshold).
     */
    private int mediumRiskThreshold = 30;

    /**
     * Intent risk score at or above which the recommendation escalates to HOLD
     * or HUMAN_REVIEW without offering a customer intervention first.
     * Default: 80 (aligned with RiskConfig.highThreshold).
     */
    private int highRiskAutoHoldThreshold = 80;

    /**
     * The inclusive lower bound of the uncertain/VERIFY band.
     * Scores in [uncertainBandLower, uncertainBandUpper) → VERIFY + intervention.
     */
    private int uncertainBandLower = 30;

    /**
     * The exclusive upper bound of the uncertain/VERIFY band.
     */
    private int uncertainBandUpper = 80;

    // =======================================================================
    //  Intervention codes — canonical constants referenced by rule engine
    // =======================================================================

    public static final String CODE_AUTHORITY_CHECK         = "AUTHORITY_VERIFICATION_CHECK";
    public static final String CODE_SAFE_ACCOUNT_CHECK      = "SAFE_ACCOUNT_CHECK";
    public static final String CODE_EXTERNAL_INSTRUCTION    = "EXTERNAL_INSTRUCTION_CHECK";
    public static final String CODE_INVESTMENT_CHECK        = "INVESTMENT_CONTEXT_CHECK";
    public static final String CODE_EMERGENCY_CHECK         = "EMERGENCY_STORY_CHECK";
    public static final String CODE_GENERAL_SCAM_CHECK      = "GENERAL_SCAM_AWARENESS_CHECK";
    public static final String CODE_INVOICE_REDIRECT_CHECK  = "INVOICE_REDIRECTION_CHECK";

    // =======================================================================
    //  Question template map  (loaded from application.yml)
    // =======================================================================

    /**
     * Map of interventionCode → question template string.
     * Loaded from {@code intent.intervention.questions.*} in application.yml.
     * Falls back to {@link #getDefaultQuestions()} if not configured.
     */
    private Map<String, String> questions;

    // =======================================================================
    //  Risk-delta maps  (loaded from application.yml)
    // =======================================================================

    /**
     * Risk delta applied when a customer answers <strong>YES</strong> to an
     * intervention question.  Positive value = risk increases.
     *
     * <p>Loaded from {@code intent.intervention.yes-delta.*}.
     * If not configured, falls back to {@link #getDefaultYesDeltas()}.
     */
    private Map<String, Integer> yesDelta;

    /**
     * Risk delta applied when a customer answers <strong>NO</strong> to an
     * intervention question.  Negative value = risk decreases.
     *
     * <p>Loaded from {@code intent.intervention.no-delta.*}.
     * If not configured, falls back to {@link #getDefaultNoDeltas()}.
     *
     * <p>Note: deltas are passed as evidence signals to the re-fusion engine;
     * they do not directly override the computed fused score.
     */
    private Map<String, Integer> noDelta;

    /**
     * Returns the configured YES delta for the given intervention code,
     * or the compiled-in default.
     *
     * @param code intervention code
     * @param isYes true if the customer answered YES, false for NO
     * @return signed integer risk delta (positive → increases risk, negative → reduces)
     */
    public int getDelta(String code, boolean isYes) {
        Map<String, Integer> map = isYes ? yesDelta : noDelta;
        Map<String, Integer> defaults = isYes ? getDefaultYesDeltas() : getDefaultNoDeltas();
        if (map != null && map.containsKey(code)) {
            return map.get(code);
        }
        return defaults.getOrDefault(code, isYes ? 15 : -10);
    }

    /**
     * Default YES deltas — how much risk typically increases when a customer
     * confirms the scenario described by each intervention question.
     *
     * <p>Values are informed by APP scam research literature (Section 13 of spec)
     * and must be calibrated with labelled outcome data before production use.
     */
    public static Map<String, Integer> getDefaultYesDeltas() {
        return Map.of(
            CODE_AUTHORITY_CHECK,      30,   // Confirming authority impersonation = very high risk
            CODE_SAFE_ACCOUNT_CHECK,   28,   // Safe-account claim = classic APP scam indicator
            CODE_EXTERNAL_INSTRUCTION, 22,   // Explicit external instruction = strong risk signal
            CODE_INVESTMENT_CHECK,     20,   // Investment promise = romance/investment fraud indicator
            CODE_EMERGENCY_CHECK,      18,   // Emergency story = social engineering
            CODE_GENERAL_SCAM_CHECK,   15,   // General coercion confirmed
            CODE_INVOICE_REDIRECT_CHECK, 25  // Invoice redirect = business email compromise
        );
    }

    /**
     * Default NO deltas — how much risk is typically reduced when a customer
     * explicitly denies the scenario.  All values are negative.
     *
     * <p>NO responses are weaker exculpatory evidence than YES responses are
     * incriminating, since customers may deny under duress.
     */
    public static Map<String, Integer> getDefaultNoDeltas() {
        return Map.of(
            CODE_AUTHORITY_CHECK,      -15,
            CODE_SAFE_ACCOUNT_CHECK,   -12,
            CODE_EXTERNAL_INSTRUCTION, -15,
            CODE_INVESTMENT_CHECK,     -10,
            CODE_EMERGENCY_CHECK,      -10,
            CODE_GENERAL_SCAM_CHECK,   -20,  // NO to general check is more reassuring
            CODE_INVOICE_REDIRECT_CHECK, -12
        );
    }

    /**
     * Retrieves the question text for a given intervention code.
     * Uses compiled-in defaults if the question is not overridden in config.
     *
     * @param code intervention code (e.g., "AUTHORITY_VERIFICATION_CHECK")
     * @return non-null question text
     */
    public String getQuestion(String code) {
        if (questions != null && questions.containsKey(code)) {
            return questions.get(code);
        }
        return getDefaultQuestions().getOrDefault(code,
                "Please confirm that you are making this payment of your own free will.");
    }

    /**
     * Built-in default question texts used when {@code application.yml}
     * does not override them.  These match the spec verbatim (Section 13).
     */
    public static Map<String, String> getDefaultQuestions() {
        return Map.of(
            CODE_AUTHORITY_CHECK,
            "Has anyone claiming to represent your bank, police, government, " +
            "or another organisation asked you to make this payment?",

            CODE_SAFE_ACCOUNT_CHECK,
            "Has anyone told you that your current account or money is unsafe " +
            "and that you need to transfer it to another account?",

            CODE_EXTERNAL_INSTRUCTION,
            "Is another person currently instructing or guiding you to make " +
            "this payment?",

            CODE_INVESTMENT_CHECK,
            "Are you making this payment because someone or a platform recently " +
            "promised you an investment opportunity or financial return?",

            CODE_EMERGENCY_CHECK,
            "Did you receive a message about a family emergency or urgent situation " +
            "that prompted you to initiate this payment?",

            CODE_GENERAL_SCAM_CHECK,
            "Before proceeding, please confirm: are you making this payment entirely " +
            "of your own free will, and not because of any pressure, urgency, " +
            "or instruction from another person?",

            CODE_INVOICE_REDIRECT_CHECK,
            "Have you recently received a message asking you to change the account " +
            "details or bank account number for this payment?"
        );
    }
}
