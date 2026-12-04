package com.intentsecurity.dto;

import com.intentsecurity.model.Assessment.Reason;
import com.intentsecurity.model.Assessment.RiskComponents;
import com.intentsecurity.model.EvidenceSufficiency;
import com.intentsecurity.model.Recommendation;
import com.intentsecurity.model.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Response body for {@code POST /api/v1/intent/assess} and
 * {@code POST /api/v1/intent/{assessmentId}/response}.
 *
 * <h2>Fields returned to the bank</h2>
 * <ul>
 *   <li>The opaque {@code assessmentId} for subsequent polling/response calls.</li>
 *   <li>An integer intent risk score (0–100) that the bank can use to decide
 *       whether to proceed, delay, or halt the payment.</li>
 *   <li>A categorical {@code riskLevel} band (LOW / MEDIUM / HIGH / CRITICAL).</li>
 *   <li>A human-readable {@code recommendation} (PROCEED / VERIFY / HOLD / HUMAN_REVIEW).</li>
 *   <li>An optional {@code intervention} block if a customer question is needed.</li>
 *   <li>Full {@code reasons} list for transparency and audit.</li>
 *   <li>Component score breakdown and evidence sufficiency for explainability.</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentResponse {

    /** Opaque assessment identifier for subsequent API calls. */
    private String assessmentId;

    /** Correlating transaction identifier (echo from request). */
    private String transactionId;

    /** Final fused Intent Risk score [0–100]. */
    private int intentRiskScore;

    /** Calibrated risk band derived from {@code intentRiskScore}. */
    private RiskLevel riskLevel;

    /** Actionable recommendation returned to the bank. */
    private Recommendation recommendation;

    /** Indicator of how much evidence was available. */
    private EvidenceSufficiency evidenceSufficiency;

    /**
     * Intervention block. Present when {@code recommendation == VERIFY} or
     * the assessment requires additional evidence from the customer.
     */
    private InterventionBlock intervention;

    /** Human-readable evidence reasons driving the risk score. */
    private List<Reason> reasons;

    /** Decomposed component scores for explainability. */
    private RiskComponents components;

    /** Version of the ML model adapter used. */
    private String modelVersion;

    /** Version of the rule/config set applied. */
    private String ruleVersion;

    /** ISO-8601 timestamp of when this assessment was created. */
    private String assessedAt;

    // -----------------------------------------------------------------------
    //  Nested DTO for intervention block
    // -----------------------------------------------------------------------

    /**
     * Intervention details included in the response when the risk level
     * requires customer verification before the bank proceeds.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InterventionBlock {
        /** Whether an intervention is required. */
        private boolean required;
        /** Intervention type (e.g., "CONTEXTUAL_QUESTION", "HOLD_RECOMMENDATION"). */
        private String type;
        /** Machine-readable intervention code for client-side routing. */
        private String code;
        /** Human-readable question to present to the customer. */
        private String question;
    }
}
