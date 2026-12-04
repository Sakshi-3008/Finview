package bank_decision_engine_backend.service;

import bank_decision_engine_backend.model.PaymentRisk;
import bank_decision_engine_backend.model.RiskAssessmentResponse;
import bank_decision_engine_backend.model.SandboxPaymentRequest;
import bank_decision_engine_backend.model.entity.PaymentRiskAssessmentEntity;
import bank_decision_engine_backend.repository.PaymentRiskAssessmentRepository;
import com.finview.platform.security.BankContext;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Manages persisted risk assessments in MongoDB ('payment_risk_assessments' collection).
 * Enforces properly scoped, explainable compliance controls before route execution.
 */
@Service
public class RiskManagementService {

    private static final BigDecimal LRS_BLOCK_THRESHOLD_INR = new BigDecimal("1000000"); // 10 Lakh INR
    private static final BigDecimal ENHANCED_DUE_DILIGENCE_THRESHOLD_INR = new BigDecimal("750000"); // 7.5 Lakh INR

    private final PaymentRiskAssessmentRepository riskRepository;

    public RiskManagementService(PaymentRiskAssessmentRepository riskRepository) {
        this.riskRepository = riskRepository;
    }

    /**
     * Backward-compatible method returning List<PaymentRisk>
     */
    public List<PaymentRisk> getActiveRisks() {
        return riskRepository.findAllByOrderByAssessmentTimestampDesc()
                .stream()
                .filter(e -> BankContext.matchesCurrentBank(e.getBankId()))
                .map(this::toPaymentRisk)
                .collect(Collectors.toList());
    }

    /**
     * Comprehensive risk assessments for the redeveloped Risk Management UI
     */
    public List<RiskAssessmentResponse> getAllRiskAssessments() {
        return riskRepository.findAllByOrderByAssessmentTimestampDesc()
                .stream()
                .filter(e -> BankContext.matchesCurrentBank(e.getBankId()))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Backward-compatible overload for pre-flight risk evaluation.
     */
    public RiskEvaluationResult evaluatePreFlightRisk(SandboxPaymentRequest req) {
        String ref = (req.paymentReference() != null && !req.paymentReference().isBlank())
                ? req.paymentReference()
                : "SBX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return evaluatePreFlightRisk(req, ref);
    }

    /**
     * Evaluates pre-flight risk for a specific payment attempt.
     * Evaluates only the criteria relevant to the current payment and corridor context,
     * ensuring unrelated historical demo records do not block independent payments.
     *
     * @param req The payment request parameters.
     * @param targetPaymentReference The unique reference for this payment attempt.
     * @return {@link RiskEvaluationResult} indicating PASS, REVIEW, or BLOCK.
     */
    public RiskEvaluationResult evaluatePreFlightRisk(SandboxPaymentRequest req, String targetPaymentReference) {
        String currentBankId = BankContext.resolveBankIdOrDefault("BANK-A");
        List<PaymentRiskAssessmentEntity> triggered = new ArrayList<>();
        String effectiveRef = (targetPaymentReference != null && !targetPaymentReference.isBlank())
                ? targetPaymentReference
                : "SBX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // ── Rule 1: Resubmission of Previously Flagged Unresolved Payment ───────────
        // Prevents a user from bypassing an unresolved blocking risk simply by resubmitting the same reference.
        if (targetPaymentReference != null && !targetPaymentReference.isBlank()) {
            boolean hasUnresolvedBlock = riskRepository.existsByTransactionReferenceAndDecisionIgnoreCaseAndResolutionStatusIgnoreCase(
                    targetPaymentReference, "BLOCK", "UNDER_REVIEW"
            );
            if (hasUnresolvedBlock) {
                PaymentRiskAssessmentEntity resubmitRisk = new PaymentRiskAssessmentEntity();
                resubmitRisk.setBankId(currentBankId);
                resubmitRisk.setAssessmentId("RISK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                resubmitRisk.setTransactionReference(targetPaymentReference);
                resubmitRisk.setRuleId("RULE-RESUBMISSION-FLAG");
                resubmitRisk.setRuleName("Unresolved Compliance Block Resubmission");
                resubmitRisk.setSeverity("HIGH");
                resubmitRisk.setDecision("BLOCK");
                resubmitRisk.setExplanation("Payment resubmission blocked: previous risk flag on reference ["
                        + targetPaymentReference + "] is currently UNDER_REVIEW. Resolve or approve in Risk Management desk before resubmitting.");
                resubmitRisk.setStage("Compliance Review");
                resubmitRisk.setResolutionStatus("UNDER_REVIEW");
                resubmitRisk.setCountryCorridor("India-to-USA");
                resubmitRisk.setAmount(req.amountInr());
                resubmitRisk.setCurrency("INR");
                resubmitRisk.setAssessmentTimestamp(LocalDateTime.now());
                riskRepository.save(resubmitRisk);
                triggered.add(resubmitRisk);

                return new RiskEvaluationResult(false, "BLOCK", resubmitRisk, triggered);
            }
        }

        // ── Rule 2: Sanctions & Restricted Entity Screening ───────────────────────
        String destBankLower = (req.destinationBank() != null) ? req.destinationBank().toLowerCase() : "";
        String routePathLower = (req.routePath() != null) ? req.routePath().toLowerCase() : "";
        String purposeLower = (req.paymentPurpose() != null) ? req.paymentPurpose().toLowerCase() : "";

        if (destBankLower.contains("sanctioned") || routePathLower.contains("sanctioned")
                || destBankLower.contains("north korea") || destBankLower.contains("iran") || destBankLower.contains("syria")) {
            PaymentRiskAssessmentEntity sanctionRisk = new PaymentRiskAssessmentEntity();
            sanctionRisk.setBankId(currentBankId);
            sanctionRisk.setAssessmentId("RISK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            sanctionRisk.setTransactionReference(effectiveRef);
            sanctionRisk.setRuleId("RULE-OFAC-SANCTIONS");
            sanctionRisk.setRuleName("Sanctions Screening");
            sanctionRisk.setSeverity("HIGH");
            sanctionRisk.setDecision("BLOCK");
            sanctionRisk.setExplanation("Destination institution or routing clearing node ['"
                    + req.destinationBank() + "'] matches restricted entity screening list. Prohibited under international sanctions controls.");
            sanctionRisk.setStage("Compliance Review");
            sanctionRisk.setResolutionStatus("UNDER_REVIEW");
            sanctionRisk.setCountryCorridor("India-to-USA");
            sanctionRisk.setAmount(req.amountInr());
            sanctionRisk.setCurrency("INR");
            sanctionRisk.setAssessmentTimestamp(LocalDateTime.now());
            riskRepository.save(sanctionRisk);
            triggered.add(sanctionRisk);

            return new RiskEvaluationResult(false, "BLOCK", sanctionRisk, triggered);
        }

        // ── Rule 3: LRS Regulatory High-Value Cap (> INR 1,000,000) ────────────────
        if (req.amountInr() != null && req.amountInr().compareTo(LRS_BLOCK_THRESHOLD_INR) > 0) {
            PaymentRiskAssessmentEntity highValRisk = new PaymentRiskAssessmentEntity();
            highValRisk.setBankId(currentBankId);
            highValRisk.setAssessmentId("RISK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            highValRisk.setTransactionReference(effectiveRef);
            highValRisk.setRuleId("RULE-LRS-THRESHOLD");
            highValRisk.setRuleName("LRS High-Value Regulatory Cap");
            highValRisk.setSeverity("HIGH");
            highValRisk.setDecision("BLOCK");
            highValRisk.setExplanation("Payment amount (INR " + req.amountInr().toPlainString()
                    + ") exceeds straight-through automated limit of INR 1,000,000. Under RBI FEMA regulations, mandatory Form A2 declaration and source-of-funds verification must be completed before release.");
            highValRisk.setStage("Compliance Review");
            highValRisk.setResolutionStatus("UNDER_REVIEW");
            highValRisk.setCountryCorridor("India-to-USA");
            highValRisk.setAmount(req.amountInr());
            highValRisk.setCurrency("INR");
            highValRisk.setAssessmentTimestamp(LocalDateTime.now());
            riskRepository.save(highValRisk);
            triggered.add(highValRisk);

            return new RiskEvaluationResult(false, "BLOCK", highValRisk, triggered);
        }

        // ── Rule 4: Enhanced Due Diligence Review (> INR 750,000) ───────────────────
        if (req.amountInr() != null && req.amountInr().compareTo(ENHANCED_DUE_DILIGENCE_THRESHOLD_INR) > 0) {
            PaymentRiskAssessmentEntity reviewRisk = new PaymentRiskAssessmentEntity();
            reviewRisk.setBankId(currentBankId);
            reviewRisk.setAssessmentId("RISK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            reviewRisk.setTransactionReference(effectiveRef);
            reviewRisk.setRuleId("RULE-CORR-DUE-DILIGENCE");
            reviewRisk.setRuleName("Enhanced Correspondent Due Diligence");
            reviewRisk.setSeverity("MEDIUM");
            reviewRisk.setDecision("REVIEW");
            reviewRisk.setExplanation("Transfer amount (INR " + req.amountInr().toPlainString()
                    + ") requires enhanced correspondent bank due diligence and manual compliance sign-off before settlement.");
            reviewRisk.setStage("Compliance Review");
            reviewRisk.setResolutionStatus("UNDER_REVIEW");
            reviewRisk.setCountryCorridor("India-to-USA");
            reviewRisk.setAmount(req.amountInr());
            reviewRisk.setCurrency("INR");
            reviewRisk.setAssessmentTimestamp(LocalDateTime.now());
            riskRepository.save(reviewRisk);
            triggered.add(reviewRisk);

            // A payment requiring review must not be silently approved
            return new RiskEvaluationResult(false, "REVIEW", reviewRisk, triggered);
        }

        // ── Rule 5: Automated Corridor Screening Pass ─────────────────────────────
        // Baseline verification passes: audit record created and approved
        PaymentRiskAssessmentEntity passRisk = new PaymentRiskAssessmentEntity();
        passRisk.setBankId(currentBankId);
        passRisk.setAssessmentId("RISK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        passRisk.setTransactionReference(effectiveRef);
        passRisk.setRuleId("RULE-AUTOMATED-SCREENING-PASS");
        passRisk.setRuleName("Automated Corridor Screening");
        passRisk.setSeverity("LOW");
        passRisk.setDecision("PASS");
        passRisk.setExplanation("Automated corridor screening passed. Route, recipient institution, and payment threshold verified within standard straight-through processing parameters.");
        passRisk.setStage("Compliance Review");
        passRisk.setResolutionStatus("APPROVED");
        passRisk.setCountryCorridor("India-to-USA");
        passRisk.setAmount(req.amountInr());
        passRisk.setCurrency("INR");
        passRisk.setAssessmentTimestamp(LocalDateTime.now());
        riskRepository.save(passRisk);
        triggered.add(passRisk);

        return new RiskEvaluationResult(true, "PASS", passRisk, triggered);
    }

    /**
     * Resolves an existing risk assessment (e.g. APPROVED, DISMISSED, FLAGGED).
     */
    public Optional<RiskAssessmentResponse> resolveRisk(String assessmentId, String action, String notes, String reviewer) {
        Optional<PaymentRiskAssessmentEntity> opt = riskRepository.findByAssessmentId(assessmentId);
        if (opt.isEmpty()) return Optional.empty();

        PaymentRiskAssessmentEntity entity = opt.get();
        BankContext.assertResourceBelongsToCurrentBank(entity.getBankId(), "risk assessment");
        entity.setResolutionStatus(action != null ? action.toUpperCase() : "RESOLVED");
        entity.setResolutionNotes(notes);
        entity.setResolvedBy(reviewer != null ? reviewer : "Compliance Officer");
        entity.setResolvedAt(LocalDateTime.now());

        PaymentRiskAssessmentEntity saved = riskRepository.save(entity);
        return Optional.of(toResponse(saved));
    }

    private PaymentRisk toPaymentRisk(PaymentRiskAssessmentEntity e) {
        long mins = 60;
        if (e.getAssessmentTimestamp() != null) {
            mins = Math.max(1, Duration.between(e.getAssessmentTimestamp(), LocalDateTime.now()).toMinutes());
        }
        return new PaymentRisk(
                e.getTransactionReference() != null ? e.getTransactionReference() : e.getAssessmentId(),
                e.getStage() != null ? e.getStage() : "Compliance Review",
                e.getSeverity() != null ? e.getSeverity() : "Medium",
                e.getResolutionStatus() != null ? e.getResolutionStatus() : "UNDER_REVIEW",
                e.getExplanation() != null ? e.getExplanation() : e.getRuleName(),
                "Review regulatory compliance and correspondent bank details",
                mins,
                e.getAssessmentTimestamp() != null ? e.getAssessmentTimestamp() : LocalDateTime.now()
        );
    }

    private RiskAssessmentResponse toResponse(PaymentRiskAssessmentEntity e) {
        long mins = 60;
        if (e.getAssessmentTimestamp() != null) {
            mins = Math.max(1, Duration.between(e.getAssessmentTimestamp(), LocalDateTime.now()).toMinutes());
        }
        return new RiskAssessmentResponse(
                e.getAssessmentId(),
                e.getTransactionReference(),
                e.getRuleId(),
                e.getRuleName(),
                e.getSeverity(),
                e.getSeverity(),
                e.getDecision(),
                e.getResolutionStatus(),
                e.getStage(),
                e.getExplanation(),
                "Review regulatory compliance and correspondent bank details",
                e.getCountryCorridor(),
                e.getAmount(),
                e.getCurrency(),
                mins,
                e.getResolutionStatus(),
                e.getResolvedBy(),
                e.getResolvedAt(),
                e.getAssessmentTimestamp()
        );
    }

    public record RiskEvaluationResult(
            boolean passed,
            String decision,
            PaymentRiskAssessmentEntity primaryRisk,
            List<PaymentRiskAssessmentEntity> triggeredRisks
    ) {
        public boolean isBlocked() {
            return "BLOCK".equalsIgnoreCase(decision);
        }

        public boolean isReviewRequired() {
            return "REVIEW".equalsIgnoreCase(decision);
        }
    }
}