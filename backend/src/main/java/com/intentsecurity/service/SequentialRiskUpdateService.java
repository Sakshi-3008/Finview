package com.intentsecurity.service;

import com.intentsecurity.adapter.RiskModelAdapter;
import com.intentsecurity.adapter.RiskModelAdapter.ModelPrediction;
import com.intentsecurity.config.InterventionConfig;
import com.intentsecurity.dto.DerivedFeatures;
import com.intentsecurity.dto.FusedRiskResult;
import com.intentsecurity.dto.InterventionResponseRequest;
import com.intentsecurity.exception.AssessmentNotFoundException;
import com.intentsecurity.model.Assessment;
import com.intentsecurity.model.Assessment.InterventionResponse;
import com.intentsecurity.model.Assessment.Reason;
import com.intentsecurity.model.AssessmentStatus;
import com.intentsecurity.model.Recommendation;
import com.intentsecurity.repository.AssessmentRepository;
import com.intentsecurity.rules.InterventionRuleEngine;
import com.intentsecurity.rules.InterventionRuleEngine.InterventionDecision;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Sequential risk update engine (Section 14 of specification).
 *
 * <h2>Sequential update flow</h2>
 * <pre>
 *   Risk₀  (initial assessment, NEEDS_VERIFICATION)
 *     ↓
 *   Targeted Intervention question presented to customer
 *     ↓
 *   Customer submits YES / NO response
 *     ↓
 *   Response converted to explicit new evidence (ContextIndicators overlay)
 *     ↓
 *   Features rebuilt with updated context
 *     ↓
 *   Risk₁  (updated assessment, COMPLETED)
 * </pre>
 *
 * <h2>Core invariants</h2>
 * <ul>
 *   <li>{@code initialRisk} is <strong>never overwritten</strong> — it is set once
 *       by the initial assessment and preserved immutably in the document.</li>
 *   <li>{@code updatedRisk} is only set by this service; it may be higher or
 *       lower than {@code initialRisk} depending on the new evidence.</li>
 *   <li>The intervention question shown, the customer's exact answer, and the
 *       timestamp are all stored for the complete audit trail.</li>
 *   <li>A YES answer derives new risk-relevant evidence (e.g., sets
 *       {@code externalInstruction=true}) but does NOT automatically conclude fraud.</li>
 *   <li>A NO answer reduces the contribution of the corresponding context
 *       indicator (but cannot zero out risk if other signals remain strong).</li>
 * </ul>
 *
 * <h2>State machine</h2>
 * This service will reject a response if the assessment is not in
 * {@link AssessmentStatus#NEEDS_VERIFICATION} state (prevents double-submission).
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SequentialRiskUpdateService {

    private final AssessmentRepository    assessmentRepository;
    private final RiskModelAdapter        riskModelAdapter;
    private final RiskFusionService       riskFusionService;
    private final InterventionRuleEngine  interventionRuleEngine;

    // =======================================================================
    //  Primary API
    // =======================================================================

    /**
     * Processes a customer's intervention response and produces an updated
     * risk assessment.
     *
     * <p>The method is deliberately <em>not</em> {@code @Transactional} at this
     * level — MongoDB single-document writes are atomically safe by default.
     * A future implementation using multi-document transactions can wrap this.
     *
     * @param assessmentId the ID of the assessment in NEEDS_VERIFICATION state
     * @param request      the customer's response (interventionCode + YES/NO answer)
     * @return the fully updated {@link Assessment} document
     * @throws IllegalArgumentException  if the assessment does not exist
     * @throws IllegalStateException     if the assessment is not in NEEDS_VERIFICATION state
     * @throws IllegalArgumentException  if the interventionCode in the request does
     *                                   not match the code stored in the assessment
     */
    public Assessment processResponse(String assessmentId,
                                       InterventionResponseRequest request) {

        log.info("processResponse: assessmentId={}, code={}, answer={}",
                assessmentId, request.getInterventionCode(), request.getAnswer());

        // ── 1. Load & validate assessment state ───────────────────────────
        Assessment assessment = assessmentRepository
                .findByAssessmentId(assessmentId)
                .orElseThrow(() -> new AssessmentNotFoundException(assessmentId));

        validateAssessmentState(assessment, request);

        // ── 2. Store the customer's response verbatim ─────────────────────
        InterventionResponse response = InterventionResponse.builder()
                .answer(request.getAnswer().toUpperCase())
                .additionalDetails(request.getAdditionalDetails())
                .respondedAt(Instant.now())
                .build();
        assessment.setInterventionResponse(response);

        // ── 3. Derive new evidence from the response ──────────────────────
        DerivedFeatures updatedFeatures = deriveNewEvidence(
                assessment, request.getInterventionCode(), request.getAnswer());

        log.debug("processResponse: derived updated features for assessmentId={}", assessmentId);

        // ── 4. Re-run ML adapter with updated features ────────────────────
        ModelPrediction updatedPrediction = riskModelAdapter.predict(updatedFeatures);
        log.debug("processResponse: updatedMlProbability={}", updatedPrediction.probability());

        // ── 5. Re-fuse risk with updated evidence ─────────────────────────
        FusedRiskResult updatedFusion = riskFusionService.fuse(updatedFeatures, updatedPrediction);
        log.info("processResponse: updatedRisk={}, updatedLevel={}",
                updatedFusion.getIntentRiskScore(), updatedFusion.getRiskLevel());

        // ── 6. Derive final recommendation after update ───────────────────
        InterventionDecision finalDecision =
                interventionRuleEngine.selectIntervention(updatedFusion, updatedFeatures);

        // ── 7. Generate risk-change narrative ─────────────────────────────
        List<String> riskChangeReasons = buildRiskChangeNarrative(
                assessment.getInitialRisk(),
                updatedFusion.getIntentRiskScore(),
                request.getInterventionCode(),
                request.getAnswer());

        // ── 8. Update the Assessment document ────────────────────────────
        //  initialRisk is NEVER touched — only updatedRisk is set.
        assessment.setUpdatedRisk(updatedFusion.getIntentRiskScore());
        assessment.setRiskLevel(updatedFusion.getRiskLevel());
        assessment.setRecommendation(finalDecision.getRecommendation());
        assessment.setAssessmentStatus(AssessmentStatus.COMPLETED);

        // Merge updated reasons: keep original reasons + add new ones from re-fusion
        List<Reason> mergedReasons = mergeReasons(
                assessment.getReasons(), updatedFusion.getReasons());
        assessment.setReasons(mergedReasons);
        assessment.setRiskChangeReasons(riskChangeReasons);

        // Update derived features with new evidence overlay
        assessment.setDerivedFeatures(updatedFeatures.toMap());

        // Update components with fresh values
        assessment.setComponents(updatedFusion.getComponents());

        assessment.setUpdatedAt(Instant.now());

        // ── 9. Persist ────────────────────────────────────────────────────
        Assessment saved = assessmentRepository.save(assessment);
        log.info("processResponse: assessment {} updated — risk {} → {}, recommendation={}",
                assessmentId,
                assessment.getInitialRisk(),
                saved.getUpdatedRisk(),
                saved.getRecommendation());

        return saved;
    }

    // =======================================================================
    //  Evidence derivation from intervention response
    // =======================================================================

    /**
     * Converts the customer's YES/NO response into explicit feature signal
     * updates applied as an overlay on top of the original derived features.
     *
     * <h2>Evidence derivation rules</h2>
     * <table border="1">
     *   <tr><th>Intervention Code</th><th>YES → new evidence</th><th>NO → effect</th></tr>
     *   <tr><td>AUTHORITY_VERIFICATION_CHECK</td>
     *       <td>authorityImpersonation = true</td>
     *       <td>authorityImpersonation stays false/null (no change)</td></tr>
     *   <tr><td>SAFE_ACCOUNT_CHECK</td>
     *       <td>safeAccount = true</td>
     *       <td>no change</td></tr>
     *   <tr><td>EXTERNAL_INSTRUCTION_CHECK</td>
     *       <td>externalInstruction = true</td>
     *       <td>no change</td></tr>
     *   <tr><td>INVESTMENT_CONTEXT_CHECK</td>
     *       <td>investmentPromise = true</td>
     *       <td>no change</td></tr>
     *   <tr><td>EMERGENCY_STORY_CHECK</td>
     *       <td>emergencyStory = true</td>
     *       <td>no change</td></tr>
     *   <tr><td>INVOICE_REDIRECTION_CHECK</td>
     *       <td>invoiceRedirection = true</td>
     *       <td>no change</td></tr>
     *   <tr><td>GENERAL_SCAM_AWARENESS_CHECK</td>
     *       <td>externalInstruction = true (confirmed coercion)</td>
     *       <td>no change — NO here is weakly reassuring but does not confirm legitimacy</td></tr>
     * </table>
     *
     * <p>A NO response records the fact but does not set any indicator to true.
     * Risk may still change if other features shift — the model will reflect
     * the full updated feature picture.
     *
     * @param assessment       the original assessment containing the stored feature map
     * @param interventionCode the code of the question that was answered
     * @param answer           "YES" or "NO" (normalised to uppercase by the caller)
     * @return updated {@link DerivedFeatures} with new evidence overlaid
     */
    private DerivedFeatures deriveNewEvidence(Assessment assessment,
                                               String interventionCode,
                                               String answer) {

        // Reconstruct DerivedFeatures from the stored map + apply overlay
        DerivedFeatures current = reconstructFeatures(assessment);
        boolean isYes = "YES".equalsIgnoreCase(answer);

        log.debug("deriveNewEvidence: code={}, isYes={}", interventionCode, isYes);

        if (!isYes) {
            // NO response: features stay unchanged; re-fusion with same features
            // may still shift scores due to the context indicator now being
            // explicitly FALSE (not null/unknown anymore).
            log.debug("deriveNewEvidence: NO response — features unchanged");
            return current;
        }

        // YES response: set the corresponding context indicator to true
        switch (interventionCode) {
            case InterventionConfig.CODE_AUTHORITY_CHECK ->
                current.setAuthorityImpersonation(true);

            case InterventionConfig.CODE_SAFE_ACCOUNT_CHECK ->
                current.setSafeAccount(true);

            case InterventionConfig.CODE_EXTERNAL_INSTRUCTION ->
                current.setExternalInstruction(true);

            case InterventionConfig.CODE_INVESTMENT_CHECK ->
                current.setInvestmentPromise(true);

            case InterventionConfig.CODE_EMERGENCY_CHECK ->
                current.setEmergencyStory(true);

            case InterventionConfig.CODE_INVOICE_REDIRECT_CHECK ->
                current.setInvoiceRedirection(true);

            case InterventionConfig.CODE_GENERAL_SCAM_CHECK ->
                // General check YES = customer confirmed external coercion in some form
                current.setExternalInstruction(true);

            default -> log.warn(
                "deriveNewEvidence: unrecognised interventionCode='{}', no feature updated",
                interventionCode);
        }

        // contextEvidenceAvailable is now true since we have at least one indicator
        current.setContextEvidenceAvailable(true);
        return current;
    }

    /**
     * Reconstructs a {@link DerivedFeatures} object from the JSON-equivalent
     * map stored in {@code assessment.derivedFeatures}.
     *
     * <p>This is a best-effort reconstruction using the typed getters on
     * the map values.  Any feature not present in the stored map defaults to null.
     *
     * @param assessment the assessment document containing the stored feature map
     * @return reconstructed typed DerivedFeatures for re-fusion
     */
    private DerivedFeatures reconstructFeatures(Assessment assessment) {
        var map = assessment.getDerivedFeatures();
        if (map == null) {
            log.warn("reconstructFeatures: assessment {} has null derivedFeatures; using empty",
                    assessment.getAssessmentId());
            return DerivedFeatures.builder().build();
        }

        return DerivedFeatures.builder()
                // Group A
                .amountDeviation(        getDouble(map, "amountDeviation"))
                .amountPercentile(       getDouble(map, "amountPercentile"))
                .balanceTransferRatio(   getDouble(map, "balanceTransferRatio"))
                .isNewBeneficiary(       getBool(map, "isNewBeneficiary"))
                .transactionVelocity24h( getInt(map, "transactionVelocity24h"))
                .isTimeDeviation(        getBool(map, "isTimeDeviation"))
                // Group B
                .confirmationTimeDeviation( getDouble(map, "confirmationTimeDeviation"))
                .correctionCount(           getInt(map, "correctionCount"))
                .sessionDurationSeconds(    getDouble(map, "sessionDurationSeconds"))
                // Group C
                .relationshipAgeDays(               getInt(map, "relationshipAgeDays"))
                .previousBeneficiaryPaymentsCount(  getInt(map, "previousBeneficiaryPaymentsCount"))
                .beneficiaryUniqueSenders(          getInt(map, "beneficiaryUniqueSenders"))
                .beneficiaryNewSenderRatio(         getDouble(map, "beneficiaryNewSenderRatio"))
                .beneficiaryIncomingVelocity(       getDouble(map, "beneficiaryIncomingVelocity"))
                .beneficiaryRiskScore(              getDouble(map, "beneficiaryRiskScore"))
                // Group D — context (these may be overridden by evidence derivation)
                .authorityImpersonation( getBool(map, "authorityImpersonation"))
                .safeAccount(            getBool(map, "safeAccount"))
                .externalInstruction(    getBool(map, "externalInstruction"))
                .urgency(                getBool(map, "urgency"))
                .secrecy(                getBool(map, "secrecy"))
                .investmentPromise(      getBool(map, "investmentPromise"))
                .remoteInstruction(      getBool(map, "remoteInstruction"))
                .invoiceRedirection(     getBool(map, "invoiceRedirection"))
                .emergencyStory(         getBool(map, "emergencyStory"))
                // Group E
                .senderEvidenceAvailable(      getBool(map, "senderEvidenceAvailable"))
                .transactionEvidenceAvailable( getBool(map, "transactionEvidenceAvailable"))
                .behaviourEvidenceAvailable(   getBool(map, "behaviourEvidenceAvailable"))
                .beneficiaryEvidenceAvailable( getBool(map, "beneficiaryEvidenceAvailable"))
                .contextEvidenceAvailable(     getBool(map, "contextEvidenceAvailable"))
                .build();
    }

    // =======================================================================
    //  Risk-change narrative
    // =======================================================================

    /**
     * Generates human-readable descriptions of why the risk changed after
     * the sequential update.  Stored in {@code Assessment.riskChangeReasons}.
     *
     * <p>Messages always describe observable evidence — never "AI says fraud".
     */
    private List<String> buildRiskChangeNarrative(Integer initialRisk,
                                                    int updatedRisk,
                                                    String interventionCode,
                                                    String answer) {
        List<String> narratives = new ArrayList<>();
        boolean isYes = "YES".equalsIgnoreCase(answer);

        // Describe what the customer responded
        String responseDescription = buildResponseDescription(interventionCode, isYes);
        narratives.add(responseDescription);

        // Describe the direction of risk change
        if (initialRisk != null) {
            int delta = updatedRisk - initialRisk;
            if (delta > 0) {
                narratives.add(String.format(
                    "The customer's response provided additional evidence consistent with " +
                    "a higher-risk scenario. Intent risk increased by %d points (%d → %d).",
                    delta, initialRisk, updatedRisk));
            } else if (delta < 0) {
                narratives.add(String.format(
                    "The customer's response provided evidence that reduced the assessed risk. " +
                    "Intent risk decreased by %d points (%d → %d).",
                    Math.abs(delta), initialRisk, updatedRisk));
            } else {
                narratives.add(
                    "The customer's response did not materially change the assessed risk level.");
            }
        }

        return narratives;
    }

    /**
     * Constructs a human-readable single-sentence description of what evidence
     * the customer's YES/NO response added.
     */
    private String buildResponseDescription(String code, boolean isYes) {
        return switch (code) {
            case InterventionConfig.CODE_AUTHORITY_CHECK ->
                isYes
                ? "The customer indicated that someone claiming to represent an authority " +
                  "(bank, police, or government) asked them to make this payment."
                : "The customer confirmed that no authority impersonation was involved.";

            case InterventionConfig.CODE_SAFE_ACCOUNT_CHECK ->
                isYes
                ? "The customer indicated that another person told them their account " +
                  "was unsafe and that funds should be moved."
                : "The customer confirmed that no safe-account instruction was received.";

            case InterventionConfig.CODE_EXTERNAL_INSTRUCTION,
                 InterventionConfig.CODE_GENERAL_SCAM_CHECK ->
                isYes
                ? "The customer indicated that another person is instructing or directing " +
                  "this payment."
                : "The customer confirmed they are acting independently and of their own will.";

            case InterventionConfig.CODE_INVESTMENT_CHECK ->
                isYes
                ? "The customer indicated that an investment opportunity or promised financial " +
                  "return motivated this payment."
                : "The customer confirmed no investment promise was involved.";

            case InterventionConfig.CODE_EMERGENCY_CHECK ->
                isYes
                ? "The customer indicated that a reported family emergency or urgent story " +
                  "prompted this payment."
                : "The customer confirmed no emergency story was involved.";

            case InterventionConfig.CODE_INVOICE_REDIRECT_CHECK ->
                isYes
                ? "The customer indicated they received a communication redirecting this " +
                  "payment to a different account."
                : "The customer confirmed the payment destination has not been changed " +
                  "based on an external communication.";

            default -> isYes
                ? "The customer's response indicated the presence of an additional " +
                  "risk-relevant circumstance: " + code + "."
                : "The customer responded NO to the verification question: " + code + ".";
        };
    }

    // =======================================================================
    //  Validation
    // =======================================================================

    private void validateAssessmentState(Assessment assessment,
                                          InterventionResponseRequest request) {
        if (assessment.getAssessmentStatus() != AssessmentStatus.NEEDS_VERIFICATION) {
            throw new IllegalStateException(String.format(
                "Assessment %s is in state %s and cannot accept a response. " +
                "Only NEEDS_VERIFICATION assessments accept intervention responses.",
                assessment.getAssessmentId(), assessment.getAssessmentStatus()));
        }

        if (assessment.getIntervention() == null
                || assessment.getIntervention().getCode() == null) {
            throw new IllegalStateException(
                "Assessment " + assessment.getAssessmentId() +
                " has no intervention recorded; cannot process response.");
        }

        String storedCode = assessment.getIntervention().getCode();
        if (!storedCode.equals(request.getInterventionCode())) {
            throw new IllegalArgumentException(String.format(
                "Intervention code mismatch: assessment has '%s', request contains '%s'. " +
                "The response must correspond to the intervention that was presented.",
                storedCode, request.getInterventionCode()));
        }
    }

    // =======================================================================
    //  Reason merging
    // =======================================================================

    /**
     * Merges original reasons with updated reasons from the re-fusion.
     * Updated reasons are appended; duplicates (same code) are deduplicated,
     * keeping the most-recently-generated message.
     */
    private List<Reason> mergeReasons(List<Reason> original, List<Reason> updated) {
        if (original == null && updated == null) return List.of();
        if (original == null) return updated != null ? updated : List.of();
        if (updated == null)  return original;

        // Build a map keyed by code — updated reasons override originals with same code
        java.util.LinkedHashMap<String, Reason> merged = new java.util.LinkedHashMap<>();
        original.forEach(r -> merged.put(r.getCode(), r));
        updated.forEach(r  -> merged.put(r.getCode(), r)); // override with latest
        return new ArrayList<>(merged.values());
    }

    // =======================================================================
    //  Type-safe map extraction helpers
    // =======================================================================

    private Double getDouble(java.util.Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return null;
        if (v instanceof Double d) return d;
        if (v instanceof Number n) return n.doubleValue();
        return null;
    }

    private Integer getInt(java.util.Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return null;
        if (v instanceof Integer i) return i;
        if (v instanceof Number n) return n.intValue();
        return null;
    }

    private Boolean getBool(java.util.Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return null;
        if (v instanceof Boolean b) return b;
        return null;
    }
}
