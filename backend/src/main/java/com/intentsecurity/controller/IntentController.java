package com.intentsecurity.controller;

import com.intentsecurity.dto.AssessmentRequest;
import com.intentsecurity.dto.AssessmentResponse;
import com.intentsecurity.dto.InterventionResponseRequest;
import com.intentsecurity.dto.OutcomeRequest;
import com.intentsecurity.model.Assessment;
import com.intentsecurity.model.Outcome;
import com.intentsecurity.model.OutcomeLabel;
import com.intentsecurity.repository.AssessmentRepository;
import com.intentsecurity.repository.OutcomeRepository;
import com.intentsecurity.service.AssessmentOrchestrationService;
import com.intentsecurity.service.SequentialRiskUpdateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.intentsecurity.dto.RoleExplanationResponse;
import com.intentsecurity.dto.UserRole;
import com.intentsecurity.dto.ContextIndicators;
import com.intentsecurity.service.ExplanationService;
import com.intentsecurity.service.ContextExtractionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/v1/intent")
@RequiredArgsConstructor
@Slf4j
public class IntentController {

    private final AssessmentOrchestrationService orchestrationService;
    private final SequentialRiskUpdateService updateService;
    private final AssessmentRepository assessmentRepository;
    private final OutcomeRepository outcomeRepository;
    private final ExplanationService explanationService;
    private final ContextExtractionService contextExtractionService;

    @PostMapping({ "/assess", "/evaluate" })
    public ResponseEntity<AssessmentResponse> assess(@Valid @RequestBody AssessmentRequest request) {
        log.info("POST /assess or /evaluate - transactionId={}, customerId={}", request.getTransactionId(), request.getCustomerId());
        AssessmentResponse response = orchestrationService.assess(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<?> listRecentAssessments(
            @RequestParam(required = false) String riskLevel,
            @RequestParam(required = false) String recommendation,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String customerId) {
        List<Assessment> assessments = assessmentRepository.findAll().stream()
                .filter(a -> com.finview.platform.security.BankContext.matchesCurrentBank(a.getBankId()))
                .filter(a -> riskLevel == null || riskLevel.isBlank() || (a.getRiskLevel() != null && a.getRiskLevel().name().equalsIgnoreCase(riskLevel)))
                .filter(a -> recommendation == null || recommendation.isBlank() || (a.getRecommendation() != null && a.getRecommendation().name().equalsIgnoreCase(recommendation)))
                .filter(a -> status == null || status.isBlank() || (a.getAssessmentStatus() != null && a.getAssessmentStatus().name().equalsIgnoreCase(status)))
                .filter(a -> customerId == null || customerId.isBlank() || customerId.equals(a.getCustomerId()))
                .toList();
        return ResponseEntity.ok(Map.of(
                "assessments", assessments,
                "total", assessments.size()));
    }

    @GetMapping("/{assessmentId}")
    public ResponseEntity<Assessment> getAssessment(@PathVariable String assessmentId) {
        log.debug("GET /{}", assessmentId);
        Assessment assessment = assessmentRepository
                .findByAssessmentId(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found: " + assessmentId));
        com.finview.platform.security.BankContext.assertResourceBelongsToCurrentBank(assessment.getBankId(), "assessment");
        return ResponseEntity.ok(assessment);
    }

    @PostMapping("/{assessmentId}/response")
    public ResponseEntity<Assessment> submitResponse(@PathVariable String assessmentId,
                                                     @Valid @RequestBody InterventionResponseRequest request) {
        log.info("POST /{}/response - code={}, answer={}", assessmentId, request.getInterventionCode(), request.getAnswer());
        Assessment existing = assessmentRepository
                .findByAssessmentId(assessmentId)
                .orElseThrow(() -> new com.intentsecurity.exception.AssessmentNotFoundException(assessmentId));
        com.finview.platform.security.BankContext.assertResourceBelongsToCurrentBank(existing.getBankId(), "assessment");
        Assessment updated = updateService.processResponse(assessmentId, request);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{assessmentId}/outcome")
    public ResponseEntity<Outcome> recordOutcome(@PathVariable String assessmentId,
                                                 @Valid @RequestBody OutcomeRequest request) {
        log.info("POST /{}/outcome - label={}", assessmentId, request.getOutcomeLabel());
        Assessment assessment = assessmentRepository
                .findByAssessmentId(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found: " + assessmentId));
        com.finview.platform.security.BankContext.assertResourceBelongsToCurrentBank(assessment.getBankId(), "assessment");
        if (outcomeRepository.findByAssessmentId(assessmentId).isPresent()) {
            throw new IllegalStateException("An outcome for assessment " + assessmentId + " has already been recorded.");
        }
        OutcomeLabel label;
        try {
            label = OutcomeLabel.valueOf(request.getOutcomeLabel().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid outcomeLabel '" + request.getOutcomeLabel() + "'. Allowed values: " + java.util.Arrays.toString(OutcomeLabel.values()));
        }
        Outcome outcome = Outcome.builder()
                .bankId(assessment.getBankId())
                .outcomeId("OUT-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase())
                .assessmentId(assessmentId)
                .transactionId(assessment.getTransactionId())
                .customerId(assessment.getCustomerId())
                .outcomeLabel(label)
                .reportedRisk(assessment.getInitialRisk())
                .notes(request.getNotes())
                .source(request.getSource())
                .recordedAt(Instant.now())
                .build();
        Outcome saved = outcomeRepository.save(outcome);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Explanation endpoint
    @GetMapping("/{assessmentId}/explanation")
    public ResponseEntity<RoleExplanationResponse> getExplanation(@PathVariable String assessmentId,
            @RequestParam(defaultValue = "ANALYST") UserRole role) {
        Assessment assessment = assessmentRepository.findByAssessmentId(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found: " + assessmentId));
        com.finview.platform.security.BankContext.assertResourceBelongsToCurrentBank(assessment.getBankId(), "assessment");
        RoleExplanationResponse response = explanationService.generateExplanation(assessment, role);
        return ResponseEntity.ok(response);
    }

    // Context extraction endpoint
    @PostMapping("/extract-context")
    public ResponseEntity<ContextIndicators> extractContext(@RequestBody Map<String, String> payload) {
        String text = payload.getOrDefault("text", "");
        ContextIndicators indicators = contextExtractionService.extractContext(text);
        return ResponseEntity.ok(indicators);
    }

}
