package com.intentsecurity.dto;

import com.intentsecurity.model.Assessment;
import com.intentsecurity.model.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Complete output of one hybrid risk fusion operation.
 *
 * <p>Produced by {@link com.intentsecurity.service.RiskFusionService#fuse} and
 * consumed by the assessment orchestration service to:
 * <ol>
 *   <li>Populate the {@link Assessment} audit document.</li>
 *   <li>Drive intervention selection.</li>
 *   <li>Construct the REST API response.</li>
 * </ol>
 *
 * <h2>Transparency design</h2>
 * All four component scores and their human-readable reasons are returned
 * together so callers can present the full evidence picture — not just a
 * single opaque number — to bank operators, compliance systems, and
 * customer-facing intervention questions.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FusedRiskResult {

    /**
     * Final fused Intent Risk score on an integer scale of 0–100.
     *
     * <p>This is the <em>evidence-based</em> risk estimate — the probability
     * that the observable evidence surrounding this payment is consistent
     * with APP-scam manipulation.  It is <strong>not</strong> a claim of
     * fraudulent intent.
     */
    private int intentRiskScore;

    /**
     * Categorical risk band derived from {@code intentRiskScore} using
     * configurable thresholds from {@link com.intentsecurity.config.RiskConfig}.
     *
     * @see RiskLevel
     */
    private RiskLevel riskLevel;

    /**
     * Decomposed risk component scores for full transparency and explainability.
     * Each component score is on a 0–100 scale.
     *
     * <p>Components:
     * <ul>
     *   <li>{@code mlRisk} — probability from the ML adapter (as a 0–100 scaled integer)</li>
     *   <li>{@code statisticalRisk} — personalised statistical deviation score</li>
     *   <li>{@code contextRisk} — manipulation-context indicator score</li>
     *   <li>{@code beneficiaryRisk} — beneficiary network/relationship score</li>
     * </ul>
     */
    private Assessment.RiskComponents components;

    /**
     * Ordered list of human-readable evidence reasons that drove the risk score.
     *
     * <p>Rules for reason messages:
     * <ul>
     *   <li>Always describe <em>observable evidence</em> (e.g., amounts, ratios, flags).</li>
     *   <li>Never claim to know the customer's intent or assert fraud as a fact.</li>
     *   <li>Never say "AI thinks this is fraud".</li>
     *   <li>Use the customer's personalised baseline in quantitative descriptions
     *       (e.g., "4.8× above your typical payment amount") not universal thresholds.</li>
     * </ul>
     */
    private List<Assessment.Reason> reasons;

    /**
     * Version of the ML model adapter used to produce {@code components.mlRisk}.
     * Stored in the Assessment audit trail; sourced from
     * {@link com.intentsecurity.config.RiskConfig#getModelVersion()}.
     */
    private String modelVersion;

    /**
     * Version of the rule/configuration set used for context scoring and
     * reason generation.  Stored in the Assessment audit trail; sourced from
     * {@link com.intentsecurity.config.RiskConfig#getRuleVersion()}.
     */
    private String ruleVersion;
}
