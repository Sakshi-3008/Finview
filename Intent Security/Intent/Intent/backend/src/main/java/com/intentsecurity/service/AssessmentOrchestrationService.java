package com.intentsecurity.service;

import com.intentsecurity.adapter.RiskModelAdapter;
import com.intentsecurity.adapter.RiskModelAdapter.ModelPrediction;
import com.intentsecurity.config.RiskConfig;
import com.intentsecurity.dto.AssessmentRequest;
import com.intentsecurity.dto.AssessmentResponse;
import com.intentsecurity.dto.AssessmentResponse.InterventionBlock;
import com.intentsecurity.dto.DerivedFeatures;
import com.intentsecurity.dto.FusedRiskResult;
import com.intentsecurity.model.Assessment;
import com.intentsecurity.model.Assessment.Intervention;
import com.intentsecurity.model.Beneficiary;
import com.intentsecurity.model.CustomerProfile;
import com.intentsecurity.model.AssessmentStatus;
import com.intentsecurity.repository.AssessmentRepository;
import com.intentsecurity.repository.BeneficiaryRepository;
import com.intentsecurity.repository.TransactionRepository;
import com.intentsecurity.rules.InterventionRuleEngine;
import com.intentsecurity.rules.InterventionRuleEngine.InterventionDecision;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

/**
 * Orchestration service for the primary pre-payment assessment pipeline.
 *
 * <h2>Pipeline</h2>
 * <pre>
 *   AssessmentRequest
 *     │
 *     ├─ 1. Build Transaction snapshot
 *     ├─ 2. BaselineService.getOrCreateBaseline()
 *     ├─ 3. BeneficiaryRepository.findByBeneficiaryId()
 *     ├─ 4. FeatureService.extractFeatures()
 *     ├─ 5. RiskModelAdapter.predict()
 *     ├─ 6. RiskFusionService.fuse()
 *     ├─ 7. InterventionRuleEngine.selectIntervention()
 *     ├─ 8. Persist Assessment document
 *     └─ 9. Map → AssessmentResponse
 * </pre>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AssessmentOrchestrationService {

    private final BaselineService        baselineService;
    private final FeatureService         featureService;
    private final RiskModelAdapter       riskModelAdapter;
    private final RiskFusionService      riskFusionService;
    private final InterventionRuleEngine interventionRuleEngine;
    private final AssessmentRepository   assessmentRepository;
    private final BeneficiaryRepository  beneficiaryRepository;
    private final TransactionRepository  transactionRepository;
    private final RiskConfig             riskConfig;

    /**
     * Executes the full pre-payment assessment pipeline for a single request.
     *
     * @param request validated API request body
     * @return complete {@link AssessmentResponse} ready for the API layer
     */
    public AssessmentResponse assess(AssessmentRequest request) {
        Instant txTimestamp = parseTimestamp(request.getTimestamp());
        String assessmentId = "IAS-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();

        log.info("assess: assessmentId={}, transactionId={}, customerId={}",
                assessmentId, request.getTransactionId(), request.getCustomerId());

        // ── 1. Build transaction ───────────────────────────────────────────
        com.intentsecurity.model.Transaction tx = com.intentsecurity.model.Transaction.builder()
                .transactionId(request.getTransactionId())
                .customerId(request.getCustomerId())
                .beneficiaryId(request.getBeneficiaryId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .availableBalance(request.getAvailableBalance())
                .timestamp(txTimestamp)
                .build();
        transactionRepository.save(tx);

        // ── 2. Baseline ────────────────────────────────────────────────────
        CustomerProfile profile = baselineService.getOrCreateBaseline(
                request.getCustomerId(), txTimestamp);

        // ── 3. Beneficiary lookup ─────────────────────────────────────────
        Beneficiary beneficiary = beneficiaryRepository
                .findByBeneficiaryId(request.getBeneficiaryId())
                .orElse(null);

        // ── 4. Feature extraction ─────────────────────────────────────────
        DerivedFeatures features = featureService.extractFeatures(
                tx, request.getBehaviour(), request.getContext(), profile, beneficiary);

        // ── 5. ML prediction ──────────────────────────────────────────────
        ModelPrediction mlPrediction = riskModelAdapter.predict(features);

        // ── 6. Risk fusion ────────────────────────────────────────────────
        FusedRiskResult fusedRisk = riskFusionService.fuse(features, mlPrediction);

        // ── 7. Intervention selection ─────────────────────────────────────
        InterventionDecision decision = interventionRuleEngine.selectIntervention(
                fusedRisk, features);

        // ── 8. Persist assessment ─────────────────────────────────────────
        Assessment assessment = Assessment.builder()
                .assessmentId(assessmentId)
                .transactionId(request.getTransactionId())
                .customerId(request.getCustomerId())
                .beneficiaryId(request.getBeneficiaryId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .assessmentStatus(decision.isRequiresVerification()
                        ? AssessmentStatus.NEEDS_VERIFICATION
                        : AssessmentStatus.COMPLETED)
                .initialRisk(fusedRisk.getIntentRiskScore())
                .riskLevel(fusedRisk.getRiskLevel())
                .evidenceSufficiency(features.getEvidenceSufficiency())
                .recommendation(decision.getRecommendation())
                .derivedFeatures(features.toMap())
                .reasons(fusedRisk.getReasons())
                .components(fusedRisk.getComponents())
                .intervention(decision.getIntervention())
                .modelVersion(riskConfig.getModelVersion())
                .ruleVersion(riskConfig.getRuleVersion())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        assessmentRepository.save(assessment);
        log.info("assess: persisted assessmentId={}, status={}, risk={}, level={}",
                assessmentId, assessment.getAssessmentStatus(),
                fusedRisk.getIntentRiskScore(), fusedRisk.getRiskLevel());

        // ── 9. Build response ─────────────────────────────────────────────
        return buildResponse(assessment, fusedRisk, decision.getIntervention());
    }

    /**
     * Maps the persisted {@link Assessment} + supplementary data to a clean
     * {@link AssessmentResponse} for the API layer.
     */
    public AssessmentResponse buildResponse(Assessment assessment,
                                             FusedRiskResult fusedRisk,
                                             Intervention intervention) {
        InterventionBlock block = null;
        if (intervention != null && Boolean.TRUE.equals(intervention.getRequired())) {
            block = InterventionBlock.builder()
                    .required(true)
                    .type(intervention.getType())
                    .code(intervention.getCode())
                    .question(intervention.getQuestion())
                    .build();
        }

        return AssessmentResponse.builder()
                .assessmentId(assessment.getAssessmentId())
                .transactionId(assessment.getTransactionId())
                .intentRiskScore(assessment.getInitialRisk())
                .riskLevel(assessment.getRiskLevel())
                .recommendation(assessment.getRecommendation())
                .evidenceSufficiency(assessment.getEvidenceSufficiency())
                .intervention(block)
                .reasons(fusedRisk.getReasons())
                .components(fusedRisk.getComponents())
                .modelVersion(riskConfig.getModelVersion())
                .ruleVersion(riskConfig.getRuleVersion())
                .assessedAt(assessment.getCreatedAt().toString())
                .build();
    }

    private Instant parseTimestamp(String ts) {
        try {
            return Instant.parse(ts);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid timestamp format '" + ts +
                    "'. Expected ISO-8601 (e.g., 2026-10-24T11:00:00Z)");
        }
    }
}


