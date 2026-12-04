package bank_decision_engine_backend;

import bank_decision_engine_backend.model.PaymentRisk;
import bank_decision_engine_backend.model.RiskAssessmentResponse;
import bank_decision_engine_backend.model.SandboxPaymentRequest;
import bank_decision_engine_backend.model.entity.PaymentRiskAssessmentEntity;
import bank_decision_engine_backend.repository.PaymentRiskAssessmentRepository;
import bank_decision_engine_backend.service.RiskManagementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link RiskManagementService}.
 *
 * Verifies:
 * 1. An unrelated old HIGH / UNDER_REVIEW risk does not automatically block every payment.
 * 2. High-value transactions exceeding the LRS threshold (> INR 1,000,000) trigger a BLOCK decision.
 * 3. Transactions requiring enhanced due diligence (> INR 750,000) trigger a REVIEW decision (never silently approved).
 * 4. Destination banks or routes matching sanctions triggers a BLOCK decision.
 * 5. Resubmitting an unresolved flagged payment reference is blocked.
 * 6. Eligible payments pass automated screening with APPROVED audit trail.
 * 7. Risk resolution updates status, notes, and reviewer.
 */
class RiskManagementServiceTest {

    private PaymentRiskAssessmentRepository riskRepository;
    private RiskManagementService riskService;

    @BeforeEach
    void setUp() {
        riskRepository = mock(PaymentRiskAssessmentRepository.class);
        riskService = new RiskManagementService(riskRepository);

        // By default, saving an entity returns the same entity
        when(riskRepository.save(any(PaymentRiskAssessmentEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    @DisplayName("Unrelated old HIGH/UNDER_REVIEW risk record in database does NOT block an independent payment")
    void oldUnrelatedHighRisk_doesNotBlockNewPayment() {
        // Mock an old unrelated seed/demo record in DB
        PaymentRiskAssessmentEntity oldRisk = new PaymentRiskAssessmentEntity();
        oldRisk.setAssessmentId("RISK-OLD-01");
        oldRisk.setTransactionReference("SBX-INIT-02");
        oldRisk.setSeverity("HIGH");
        oldRisk.setResolutionStatus("UNDER_REVIEW");
        oldRisk.setDecision("BLOCK");

        when(riskRepository.findAllByOrderByAssessmentTimestampDesc()).thenReturn(List.of(oldRisk));
        // The new payment has a DIFFERENT reference, so exists check for new reference returns false
        when(riskRepository.existsByTransactionReferenceAndDecisionIgnoreCaseAndResolutionStatusIgnoreCase(
                eq("SBX-NEW-999"), eq("BLOCK"), eq("UNDER_REVIEW"))).thenReturn(false);

        SandboxPaymentRequest req = createPaymentRequest(new BigDecimal("500000"), "JPMorgan Chase", "India-to-USA");

        RiskManagementService.RiskEvaluationResult result = riskService.evaluatePreFlightRisk(req, "SBX-NEW-999");

        assertTrue(result.passed(), "Payment within threshold to standard bank should pass");
        assertEquals("PASS", result.decision());
        assertEquals("RULE-AUTOMATED-SCREENING-PASS", result.primaryRisk().getRuleId());
        assertEquals("APPROVED", result.primaryRisk().getResolutionStatus());
        verify(riskRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Payment exceeding LRS threshold (> INR 1,000,000) triggers a BLOCK decision")
    void amountExceedingLrsCap_triggersBlockDecision() {
        SandboxPaymentRequest req = createPaymentRequest(new BigDecimal("1500000"), "Bank of America", "India-to-USA");

        RiskManagementService.RiskEvaluationResult result = riskService.evaluatePreFlightRisk(req, "SBX-LRS-01");

        assertFalse(result.passed(), "High-value payment must not pass straight-through");
        assertTrue(result.isBlocked());
        assertEquals("BLOCK", result.decision());
        assertEquals("RULE-LRS-THRESHOLD", result.primaryRisk().getRuleId());
        assertEquals("HIGH", result.primaryRisk().getSeverity());
        assertEquals("UNDER_REVIEW", result.primaryRisk().getResolutionStatus());
        assertTrue(result.primaryRisk().getExplanation().contains("exceeds straight-through automated limit"));
        verify(riskRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Payment requiring enhanced review (> INR 750,000) is NOT silently approved")
    void amountRequiringDueDiligence_triggersReviewDecision() {
        SandboxPaymentRequest req = createPaymentRequest(new BigDecimal("850000"), "Citibank NA", "India-to-USA");

        RiskManagementService.RiskEvaluationResult result = riskService.evaluatePreFlightRisk(req, "SBX-EDD-01");

        assertFalse(result.passed(), "Payment requiring review must NOT be silently approved");
        assertTrue(result.isReviewRequired());
        assertEquals("REVIEW", result.decision());
        assertEquals("RULE-CORR-DUE-DILIGENCE", result.primaryRisk().getRuleId());
        assertEquals("MEDIUM", result.primaryRisk().getSeverity());
        assertEquals("UNDER_REVIEW", result.primaryRisk().getResolutionStatus());
        verify(riskRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Destination bank matching sanctions triggers a BLOCK decision")
    void destinationBankSanctioned_triggersBlockDecision() {
        SandboxPaymentRequest req = createPaymentRequest(new BigDecimal("200000"), "Sanctioned Entity Bank Ltd", "India-to-USA");

        RiskManagementService.RiskEvaluationResult result = riskService.evaluatePreFlightRisk(req, "SBX-SANC-01");

        assertFalse(result.passed());
        assertTrue(result.isBlocked());
        assertEquals("BLOCK", result.decision());
        assertEquals("RULE-OFAC-SANCTIONS", result.primaryRisk().getRuleId());
        assertEquals("HIGH", result.primaryRisk().getSeverity());
        assertTrue(result.primaryRisk().getExplanation().contains("restricted entity screening list"));
        verify(riskRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Resubmitting a payment reference with an unresolved BLOCK is blocked")
    void resubmissionOfUnresolvedBlockedPayment_isBlocked() {
        String existingRef = "SBX-FLAGGED-01";
        when(riskRepository.existsByTransactionReferenceAndDecisionIgnoreCaseAndResolutionStatusIgnoreCase(
                eq(existingRef), eq("BLOCK"), eq("UNDER_REVIEW"))).thenReturn(true);

        SandboxPaymentRequest req = createPaymentRequest(new BigDecimal("300000"), "Wells Fargo", "India-to-USA");

        RiskManagementService.RiskEvaluationResult result = riskService.evaluatePreFlightRisk(req, existingRef);

        assertFalse(result.passed());
        assertTrue(result.isBlocked());
        assertEquals("BLOCK", result.decision());
        assertEquals("RULE-RESUBMISSION-FLAG", result.primaryRisk().getRuleId());
        assertTrue(result.primaryRisk().getExplanation().contains("previous risk flag"));
    }

    @Test
    @DisplayName("Resolving a risk assessment updates status, reviewer, and notes")
    void resolveRisk_updatesEntityFields() {
        PaymentRiskAssessmentEntity existing = new PaymentRiskAssessmentEntity();
        existing.setAssessmentId("RISK-TEST-99");
        existing.setResolutionStatus("UNDER_REVIEW");

        when(riskRepository.findByAssessmentId("RISK-TEST-99")).thenReturn(Optional.of(existing));

        Optional<RiskAssessmentResponse> resp = riskService.resolveRisk("RISK-TEST-99", "APPROVED", "KYC verified by ops", "Compliance Officer Anita");

        assertTrue(resp.isPresent());
        assertEquals("APPROVED", existing.getResolutionStatus());
        assertEquals("KYC verified by ops", existing.getResolutionNotes());
        assertEquals("Compliance Officer Anita", existing.getResolvedBy());
        assertNotNull(existing.getResolvedAt());
    }

    @Test
    @DisplayName("getActiveRisks returns mapped PaymentRisk list")
    void getActiveRisks_returnsMappedList() {
        PaymentRiskAssessmentEntity entity = new PaymentRiskAssessmentEntity();
        entity.setAssessmentId("RISK-01");
        entity.setTransactionReference("SBX-01");
        entity.setSeverity("HIGH");
        entity.setResolutionStatus("UNDER_REVIEW");
        entity.setAssessmentTimestamp(LocalDateTime.now());

        when(riskRepository.findAllByOrderByAssessmentTimestampDesc()).thenReturn(List.of(entity));

        List<PaymentRisk> risks = riskService.getActiveRisks();
        assertEquals(1, risks.size());
        assertEquals("SBX-01", risks.get(0).transactionId());
        assertEquals("HIGH", risks.get(0).riskLevel());
    }

    private SandboxPaymentRequest createPaymentRequest(BigDecimal amount, String destinationBank, String corridor) {
        return new SandboxPaymentRequest(
                amount,
                null,
                new BigDecimal("83.10"),
                new BigDecimal("450.00"),
                new BigDecimal("150.00"),
                "ROUTE-A",
                "SBI Direct Clearing",
                "Direct",
                "Same Day",
                "State Bank of India",
                destinationBank,
                "Commercial Invoice Settlement",
                null
        );
    }
}
