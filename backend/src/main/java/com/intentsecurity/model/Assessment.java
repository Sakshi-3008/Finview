package com.intentsecurity.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Central audit document for one Intent Security evaluation of a payment.
 *
 * <p>
 * Design principles embedded in this schema:
 * <ul>
 * <li>Both {@code initialRisk} and {@code updatedRisk} are preserved separately
 * and immutably once set (sequential update design — Section 14 of spec).</li>
 * <li>All derived features, triggered rules, intervention, and customer
 * response
 * are stored for full auditability and offline retraining (Section 26).</li>
 * <li>No secrets (PINs, OTPs, CVVs, raw keystrokes) are ever stored here.</li>
 * <li>Model version and rule version are captured for every decision so that
 * a recommendation can be fully reconstructed post-hoc.</li>
 * </ul>
 *
 * Collection: assessments
 */
@Document(collection = "assessments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Assessment {

    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    /** Globally unique assessment identifier (e.g., "IAS-20260921-001"). */
    @Indexed(unique = true)
    private String assessmentId;

    /** Correlating bank transaction identifier. */
    @Indexed
    private String transactionId;

    /** Pseudonymous bank customer identifier. */
    @Indexed
    private String customerId;

    /** Bank-assigned pseudonymous beneficiary/payee identifier. */
    @Indexed
    private String beneficiaryId;

    /** Payment amount. */
    private Double amount;

    /** ISO 4217 currency code (e.g., "GBP", "INR"). */
    private String currency;

    // -----------------------------------------------------------------------
    // Lifecycle
    // -----------------------------------------------------------------------

    /**
     * Current assessment lifecycle state.
     *
     * @see AssessmentStatus
     */
    private AssessmentStatus assessmentStatus;

    // -----------------------------------------------------------------------
    // Risk scores (0 – 100 integer scale)
    // -----------------------------------------------------------------------

    /**
     * Intent Risk score computed from the initial evidence set (Range: 0–100).
     * Immutable once set; never overwritten by the sequential update.
     */
    private Integer initialRisk;

    /**
     * Intent Risk score after incorporating the customer's intervention response
     * as new evidence (Range: 0–100).
     * Null until the sequential update endpoint has been called.
     * Risk can increase OR decrease relative to {@code initialRisk}.
     */
    private Integer updatedRisk;

    // -----------------------------------------------------------------------
    // Classification
    // -----------------------------------------------------------------------

    /**
     * Calibrated risk band derived from the effective intent risk score.
     * Determined by thresholds stored in {@code risk.config}, not hard-coded.
     *
     * @see RiskLevel
     */
    private RiskLevel riskLevel;

    /**
     * Indicator of how much usable evidence was available for this assessment.
     *
     * @see EvidenceSufficiency
     */
    private EvidenceSufficiency evidenceSufficiency;

    /**
     * Operational recommendation returned to the calling bank.
     *
     * @see Recommendation
     */
    private Recommendation recommendation;

    // -----------------------------------------------------------------------
    // Feature store (full auditability — Section 26)
    // -----------------------------------------------------------------------

    /**
     * All derived feature values used in this assessment, keyed by feature name
     * (e.g., "amountDeviation", "newBeneficiary").
     *
     * <p>
     * Stored as {@code Map<String, Object>} to allow both numeric and boolean
     * features without requiring a separate schema migration when new features
     * are added. Consumers should handle null / missing keys gracefully.
     */
    private Map<String, Object> derivedFeatures;

    /**
     * Evidence group coverage flags (e.g., ["sender", "transaction", "behaviour"]).
     * Subset of: sender, transaction, behaviour, beneficiary, network, context.
     */
    private List<String> availableEvidenceGroups;

    // -----------------------------------------------------------------------
    // Explanation (Section 15)
    // -----------------------------------------------------------------------

    /**
     * Human-readable, explainable evidence reasons that drove the risk score.
     * Every assessment MUST have at least one reason.
     *
     * @see Reason
     */
    private List<Reason> reasons;

    /**
     * Narrative explanations of how the risk changed after the sequential update.
     * Empty until the intervention response is processed.
     */
    private List<String> riskChangeReasons;

    /**
     * Risk component score breakdown retained for explainability.
     */
    private RiskComponents components;

    // -----------------------------------------------------------------------
    // Intervention (Section 12)
    // -----------------------------------------------------------------------

    /**
     * Targeted intervention selected for this assessment when the risk is
     * uncertain.
     * Populated even when {@code assessmentStatus = COMPLETED} to retain the
     * full audit trail.
     *
     * @see Intervention
     */
    private Intervention intervention;

    /**
     * Customer's response to the presented intervention.
     * Null until the {@code POST /intent/{assessmentId}/response} endpoint is
     * called.
     *
     * @see InterventionResponse
     */
    private InterventionResponse interventionResponse;

    // -----------------------------------------------------------------------
    // Versioning (auditability — Section 26)
    // -----------------------------------------------------------------------

    /**
     * Version identifier of the ML risk model adapter used (e.g., "xgb-v1.2.0").
     * Stored so every decision can be traced back to an exact model artefact.
     */
    private String modelVersion;

    /**
     * Version of the intervention / context rule configuration applied.
     * Stored so every triggered rule can be reproduced.
     */
    private String ruleVersion;

    // -----------------------------------------------------------------------
    // Audit timestamps
    // -----------------------------------------------------------------------

    /** Timestamp when the assessment was first created. */
    private Instant createdAt;

    /** Timestamp of the most recent update (sequential update or status change). */
    private Instant updatedAt;

    // =======================================================================
    // Embedded value objects
    // =======================================================================

    /**
     * A single explainable evidence reason contributing to the intent risk score.
     *
     * <p>
     * Example:
     * 
     * <pre>
     * {
     *   "group": "TRANSACTION",
     *   "code": "HIGH_AMOUNT_DEVIATION",
     *   "message": "Payment amount is significantly above the customer's baseline."
     * }
     * </pre>
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Reason {

        /**
         * High-level evidence category.
         * One of: SENDER, TRANSACTION, BEHAVIOUR, RELATIONSHIP, BENEFICIARY, CONTEXT.
         */
        private String group;

        /**
         * Machine-readable reason code (e.g., "HIGH_AMOUNT_DEVIATION",
         * "FIRST_TIME_BENEFICIARY", "EXTERNAL_INSTRUCTION").
         */
        private String code;

        /**
         * Human-readable explanation of the specific evidence signal.
         * Must describe observable evidence, never claim to know intent.
         */
        private String message;
    }

    /**
     * Targeted intervention to be presented to the customer when the assessment
     * is uncertain and additional evidence is needed (Section 12).
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Intervention {

        /** Whether an intervention is required for this assessment. */
        private Boolean required;

        /**
         * Intervention type selected by the rule engine.
         * One of: NONE, CONTEXTUAL_QUESTION, ADDITIONAL_CONFIRMATION,
         * COOLING_PERIOD_RECOMMENDATION, HOLD_RECOMMENDATION, HUMAN_REVIEW.
         */
        private String type;

        /**
         * Machine-readable intervention code for client routing
         * (e.g., "AUTHORITY_VERIFICATION_CHECK", "EXTERNAL_INSTRUCTION_CHECK").
         */
        private String code;

        /**
         * Human-readable question template to present to the customer.
         * Loaded from {@code intervention.config}, not scattered through code.
         */
        private String question;
    }

    /**
     * Customer's response to a targeted intervention question (Section 14).
     *
     * <p>
     * A YES or NO answer is additional observable evidence — it does not
     * by itself prove fraud or legitimacy.
     *
     * <p>
     * The optional {@code additionalDetails} field captures any voluntary
     * free-text remarks the customer provided alongside their YES/NO answer.
     * Stored for audit purposes; never parsed to influence risk scores.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InterventionResponse {

        /**
         * Customer's answer to the intervention question (e.g., "YES", "NO").
         * Stored verbatim; semantic interpretation is done by the risk update engine.
         */
        private String answer;

        /**
         * Optional free-text remarks volunteered by the customer alongside
         * their YES/NO answer. Examples: "Someone from the bank called me",
         * "My son urgently needed the money".
         *
         * <p>
         * Stored verbatim for human investigator review only.
         * Must not contain any authentication secret (PIN, OTP, CVV).
         */
        private String additionalDetails;

        /** Timestamp when the customer submitted the intervention response. */
        private Instant respondedAt;
    }

    /**
     * Decomposed risk component scores returned for explainability (Section 9).
     *
     * <p>
     * Returned alongside the fused {@code intentRisk} so callers can understand
     * which component drove the score. Individual weights/thresholds stored in
     * config.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RiskComponents {

        /**
         * Raw probability-like output from the ML risk model adapter (0.0–1.0).
         * Null if the model service was unavailable (graceful degradation).
         */
        private Double mlRisk;

        /**
         * Personalised statistical deviation risk contribution (0–100).
         * Derived from robust deviation of amount, time, velocity features.
         */
        private Integer statisticalRisk;

        /**
         * Context / manipulation indicator risk contribution (0–100).
         * Derived from triggered context rules and beneficiary intelligence.
         */
        private Integer contextRisk;

        /**
         * Beneficiary network / relationship risk contribution (0–100).
         * Derived from beneficiaryRiskScore, isNewBeneficiary,
         * beneficiaryNewSenderRatio, and beneficiaryIncomingVelocity.
         */
        private Integer beneficiaryRisk;
    }
}
