package bank_decision_engine_backend;

import bank_decision_engine_backend.model.PaymentRisk;
import bank_decision_engine_backend.model.PaymentRiskException;
import bank_decision_engine_backend.model.SandboxPaymentRequest;
import bank_decision_engine_backend.model.SandboxPaymentResponse;
import bank_decision_engine_backend.model.SandboxSimulateRequest;
import bank_decision_engine_backend.model.entity.PaymentRiskAssessmentEntity;
import bank_decision_engine_backend.repository.CrossBorderTransactionRepository;
import bank_decision_engine_backend.repository.FxQuoteRepository;
import bank_decision_engine_backend.repository.PaymentStatusEventRepository;
import bank_decision_engine_backend.repository.TransactionRepository;
import bank_decision_engine_backend.service.MockSandboxPaymentProvider;
import bank_decision_engine_backend.service.RiskManagementService;
import bank_decision_engine_backend.service.SandboxPaymentService;
import bank_decision_engine_backend.service.WiseSandboxPaymentProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link SandboxPaymentService} and provider integrations.
 *
 * Verifies:
 * - Payment validation (amounts, missing fields)
 * - Mandatory risk gate compliance blocking & review distinction
 * - Scoped risk gate prevents unrelated records from blocking payments
 * - Multi-collection persistence (cross_border_transactions, fx_quotes, payment_status_events)
 * - Status transitions (PROCESSING -> SANDBOX_COMPLETED, SANDBOX_FAILED)
 * - Safe missing credentials handling and idempotency
 *
 * SANDBOX ONLY — no real money is transferred.
 */
class SandboxPaymentServiceTest {

    private SandboxPaymentService service;
    private MockSandboxPaymentProvider mockProvider;
    private RiskManagementService riskManagementService;
    private CrossBorderTransactionRepository crossBorderTxRepository;
    private FxQuoteRepository fxQuoteRepository;
    private PaymentStatusEventRepository statusEventRepository;
    private TransactionRepository transactionRepository;
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void setUp() {
        mockProvider = new MockSandboxPaymentProvider();
        riskManagementService = mock(RiskManagementService.class);

        // Default: Scoped risk evaluation passes
        PaymentRiskAssessmentEntity passEntity = new PaymentRiskAssessmentEntity();
        passEntity.setAssessmentId("RISK-PASS-01");
        passEntity.setRuleId("RULE-AUTOMATED-SCREENING-PASS");
        passEntity.setDecision("PASS");
        passEntity.setResolutionStatus("APPROVED");

        when(riskManagementService.evaluatePreFlightRisk(any(), any()))
                .thenReturn(new RiskManagementService.RiskEvaluationResult(true, "PASS", passEntity, List.of(passEntity)));
        when(riskManagementService.getActiveRisks()).thenReturn(List.of());

        crossBorderTxRepository = mock(CrossBorderTransactionRepository.class);
        when(crossBorderTxRepository.findByPaymentReference(anyString()))
                .thenAnswer(inv -> {
                    String ref = inv.getArgument(0);
                    if ("NON-EXISTENT".equals(ref)) {
                        return java.util.Optional.empty();
                    }
                    bank_decision_engine_backend.model.entity.CrossBorderTransactionEntity tx =
                            new bank_decision_engine_backend.model.entity.CrossBorderTransactionEntity();
                    tx.setPaymentReference(ref);
                    tx.setPaymentStatus("PROCESSING");
                    tx.setPrincipalAmount(new BigDecimal("500000"));
                    tx.setEstimatedRecipientAmount(new BigDecimal("6000.00"));
                    tx.setFxRate(new BigDecimal("83.10"));
                    tx.setTransferFee(new BigDecimal("450.00"));
                    tx.setIntermediaryFee(new BigDecimal("150.00"));
                    tx.setSelectedRouteId("A");
                    tx.setSelectedRouteName("SBI Direct Clearing");
                    tx.setBeneficiaryName("TechForward Global LLC");
                    tx.setMaskedAccountNumber("****-****-9012");
                    tx.setMaskedRoutingNumber("021*****1");
                    return java.util.Optional.of(tx);
                });

        fxQuoteRepository = mock(FxQuoteRepository.class);
        statusEventRepository = mock(PaymentStatusEventRepository.class);
        transactionRepository = mock(TransactionRepository.class);
        mongoTemplate = mock(MongoTemplate.class);

        service = new SandboxPaymentService(
                mockProvider,
                riskManagementService,
                crossBorderTxRepository,
                fxQuoteRepository,
                statusEventRepository,
                transactionRepository,
                mongoTemplate
        );
    }

    // ─── Valid Payment ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Valid payment passing all rules submits to mock provider and enters PROCESSING status")
    void validSandboxPayment_returnsProcessingStatus() {
        SandboxPaymentResponse response = service.submitPayment(validRequest());

        assertNotNull(response);
        assertEquals("PROCESSING", response.status());
        assertNotNull(response.paymentReference());
        assertTrue(response.paymentReference().startsWith("SBX-"));
        assertNotNull(response.sandboxLabel());
        assertTrue(response.sandboxLabel().contains("SANDBOX") || response.sandboxLabel().contains("SIMULATION"));
        assertNotNull(response.statusHistory());
        assertFalse(response.statusHistory().isEmpty());
        assertEquals("PROCESSING", response.statusHistory().get(0).status());

        // Verify persistence calls across collections
        verify(crossBorderTxRepository, times(1)).save(any());
        verify(fxQuoteRepository, times(1)).save(any());
        verify(statusEventRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Valid payment calculates recipient USD amount when omitted in request")
    void validPayment_calculatesRecipientAmountWhenOmitted() {
        SandboxPaymentRequest req = new SandboxPaymentRequest(
                new BigDecimal("500000"),
                null,
                new BigDecimal("83.10"),
                new BigDecimal("450.00"),
                new BigDecimal("150.00"),
                "A",
                "SBI Direct Clearing",
                "Direct",
                "Same Day",
                "State Bank of India",
                "JPMorgan Chase",
                "Commercial Invoice Settlement"
        );

        SandboxPaymentResponse response = service.submitPayment(req);

        assertNotNull(response.recipientAmountUsd());
        assertTrue(response.recipientAmountUsd().compareTo(BigDecimal.ZERO) > 0);
    }

    // ─── Scoped Risk Gate & Compliance Controls ────────────────────────────────

    @Test
    @DisplayName("Payment triggering configured BLOCK rule throws PaymentRiskException with BLOCK decision")
    void paymentTriggeringBlockRule_isBlockedAndLogsStatusEvent() {
        PaymentRiskAssessmentEntity blockEntity = new PaymentRiskAssessmentEntity();
        blockEntity.setAssessmentId("RISK-BLK-99");
        blockEntity.setRuleId("RULE-LRS-THRESHOLD");
        blockEntity.setRuleName("LRS High-Value Regulatory Cap");
        blockEntity.setDecision("BLOCK");
        blockEntity.setSeverity("HIGH");
        blockEntity.setExplanation("Exceeds straight-through limit of INR 1,000,000");

        when(riskManagementService.evaluatePreFlightRisk(any(), any()))
                .thenReturn(new RiskManagementService.RiskEvaluationResult(false, "BLOCK", blockEntity, List.of(blockEntity)));

        PaymentRiskException ex = assertThrows(PaymentRiskException.class, () ->
                service.submitPayment(validRequest())
        );

        assertEquals("BLOCK", ex.getDecision());
        assertEquals("RULE-LRS-THRESHOLD", ex.getRuleId());
        assertEquals("RISK-BLK-99", ex.getAssessmentId());
        assertTrue(ex.getMessage().contains("Exceeds straight-through limit"));

        // Ensure no successful transaction was persisted in cross_border_transactions
        verify(crossBorderTxRepository, never()).save(any());
        // Verify payment status event was recorded with BLOCKED
        verify(statusEventRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Payment requiring review triggers PaymentRiskException with REVIEW decision and is not silently approved")
    void paymentRequiringReview_isNotSilentlyApproved() {
        PaymentRiskAssessmentEntity reviewEntity = new PaymentRiskAssessmentEntity();
        reviewEntity.setAssessmentId("RISK-REV-01");
        reviewEntity.setRuleId("RULE-CORR-DUE-DILIGENCE");
        reviewEntity.setRuleName("Enhanced Correspondent Due Diligence");
        reviewEntity.setDecision("REVIEW");
        reviewEntity.setSeverity("MEDIUM");
        reviewEntity.setExplanation("Enhanced due diligence review required before settlement");

        when(riskManagementService.evaluatePreFlightRisk(any(), any()))
                .thenReturn(new RiskManagementService.RiskEvaluationResult(false, "REVIEW", reviewEntity, List.of(reviewEntity)));

        PaymentRiskException ex = assertThrows(PaymentRiskException.class, () ->
                service.submitPayment(validRequest())
        );

        assertEquals("REVIEW", ex.getDecision());
        assertEquals("RULE-CORR-DUE-DILIGENCE", ex.getRuleId());
        assertTrue(ex.getMessage().contains("Enhanced due diligence review required"));

        // Must not create a successful transaction record
        verify(crossBorderTxRepository, never()).save(any());
        // Status event recorded with UNDER_REVIEW
        verify(statusEventRepository, times(1)).save(any());
    }

    // ─── Validation Failures ──────────────────────────────────────────────────

    @Test
    @DisplayName("Missing amount throws IllegalArgumentException")
    void missingAmount_throwsIllegalArgument() {
        SandboxPaymentRequest req = new SandboxPaymentRequest(
                null, null, new BigDecimal("83.10"),
                null, null, "A", "Route A", "Direct",
                "Same Day", "SBI", "Chase", "Trade"
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.submitPayment(req)
        );
        assertTrue(ex.getMessage().contains("amountInr"));
    }

    @Test
    @DisplayName("Missing routeId throws IllegalArgumentException")
    void missingRoute_throwsIllegalArgument() {
        SandboxPaymentRequest req = new SandboxPaymentRequest(
                new BigDecimal("10000"), null, new BigDecimal("83.10"),
                null, null, "", "", "Direct",
                "Same Day", "SBI", "Chase", "Trade"
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.submitPayment(req)
        );
        assertTrue(ex.getMessage().contains("routeId"));
    }

    @Test
    @DisplayName("Amount below minimum transfer threshold throws IllegalArgumentException")
    void amountBelowMinimum_throwsIllegalArgument() {
        SandboxPaymentRequest req = new SandboxPaymentRequest(
                new BigDecimal("50"), null, new BigDecimal("83.10"),
                null, null, "A", "Route A", "Direct",
                "Same Day", "SBI", "Chase", "Trade"
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.submitPayment(req)
        );
        assertTrue(ex.getMessage().contains("Minimum sandbox transfer amount"));
    }

    // ─── Status Transitions ───────────────────────────────────────────────────

    @Test
    @DisplayName("Simulate transition to SANDBOX_COMPLETED updates status and appends event")
    void simulateTransition_toCompleted_updatesStatus() {
        SandboxPaymentResponse initial = service.submitPayment(validRequest());
        String ref = initial.paymentReference();

        SandboxSimulateRequest simReq = new SandboxSimulateRequest(ref, "SANDBOX_COMPLETED");
        SandboxPaymentResponse updated = service.simulateTransition(simReq);

        assertEquals("SANDBOX_COMPLETED", updated.status());
        assertEquals(ref, updated.paymentReference());
        assertNotNull(updated.sandboxLabel());
    }

    @Test
    @DisplayName("Simulate transition to SANDBOX_FAILED updates status and appends event")
    void simulateTransition_toFailed_updatesStatus() {
        SandboxPaymentResponse initial = service.submitPayment(validRequest());
        String ref = initial.paymentReference();

        SandboxSimulateRequest simReq = new SandboxSimulateRequest(ref, "SANDBOX_FAILED");
        SandboxPaymentResponse updated = service.simulateTransition(simReq);

        assertEquals("SANDBOX_FAILED", updated.status());
        assertEquals(ref, updated.paymentReference());
    }

    @Test
    @DisplayName("Simulate transition with invalid target status throws IllegalArgumentException")
    void simulateTransition_invalidTargetStatus_throwsException() {
        SandboxSimulateRequest simReq = new SandboxSimulateRequest("SBX-TEST", "UNKNOWN_STATUS");

        assertThrows(IllegalArgumentException.class, () ->
                service.simulateTransition(simReq)
        );
    }

    @Test
    @DisplayName("Simulate transition on unknown payment reference throws IllegalArgumentException")
    void simulateTransition_unknownPayment_throwsIllegalArgument() {
        SandboxSimulateRequest simReq = new SandboxSimulateRequest("NON-EXISTENT", "SANDBOX_COMPLETED");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.simulateTransition(simReq)
        );
        assertTrue(ex.getMessage().contains("Payment not found"));
    }

    @Test
    @DisplayName("Simulate transition cannot modify terminal status")
    void simulateTransition_terminalStatus_throwsIllegalState() {
        bank_decision_engine_backend.model.entity.CrossBorderTransactionEntity terminalTx =
                new bank_decision_engine_backend.model.entity.CrossBorderTransactionEntity();
        terminalTx.setPaymentReference("SBX-TERMINAL");
        terminalTx.setPaymentStatus("SANDBOX_COMPLETED");
        when(crossBorderTxRepository.findByPaymentReference("SBX-TERMINAL")).thenReturn(java.util.Optional.of(terminalTx));

        SandboxSimulateRequest simReq = new SandboxSimulateRequest("SBX-TERMINAL", "SANDBOX_FAILED");

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                service.simulateTransition(simReq)
        );
        assertTrue(ex.getMessage().contains("terminal state"));
    }

    // ─── US Recipient DTO Validation & Masking Tests ─────────────────────────

    @Test
    @DisplayName("Missing recipient legal name throws IllegalArgumentException")
    void missingRecipientName_throwsIllegalArgument() {
        SandboxPaymentRequest req = new SandboxPaymentRequest(
                new BigDecimal("500000"), new BigDecimal("83.10"), new BigDecimal("6000.00"),
                new BigDecimal("450.00"), new BigDecimal("150.00"),
                "A", "Route A", "Direct", "Same Day", "SBI", "Chase", "Trade", null,
                "Acme India", "VERIFIED_DEMO_KYC", "HDFC ••••4321",
                "", "BUSINESS", "JPMorgan Chase", "123456789012", "021000021", "383 Madison Ave", "FEDWIRE"
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.submitPayment(req)
        );
        assertTrue(ex.getMessage().contains("recipientName"));
    }

    @Test
    @DisplayName("Missing recipient bank name throws IllegalArgumentException")
    void missingRecipientBankName_throwsIllegalArgument() {
        SandboxPaymentRequest req = new SandboxPaymentRequest(
                new BigDecimal("500000"), new BigDecimal("83.10"), new BigDecimal("6000.00"),
                new BigDecimal("450.00"), new BigDecimal("150.00"),
                "A", "Route A", "Direct", "Same Day", "SBI", "Chase", "Trade", null,
                "Acme India", "VERIFIED_DEMO_KYC", "HDFC ••••4321",
                "US Beneficiary Corp", "BUSINESS", "", "123456789012", "021000021", "383 Madison Ave", "FEDWIRE"
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.submitPayment(req)
        );
        assertTrue(ex.getMessage().contains("recipientBankName"));
    }

    @Test
    @DisplayName("Invalid recipient account number format throws IllegalArgumentException")
    void invalidRecipientAccountNumber_throwsIllegalArgument() {
        SandboxPaymentRequest req = new SandboxPaymentRequest(
                new BigDecimal("500000"), new BigDecimal("83.10"), new BigDecimal("6000.00"),
                new BigDecimal("450.00"), new BigDecimal("150.00"),
                "A", "Route A", "Direct", "Same Day", "SBI", "Chase", "Trade", null,
                "Acme India", "VERIFIED_DEMO_KYC", "HDFC ••••4321",
                "US Beneficiary Corp", "BUSINESS", "JPMorgan Chase", "12A", "021000021", "383 Madison Ave", "FEDWIRE"
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.submitPayment(req)
        );
        assertTrue(ex.getMessage().contains("recipientAccountNumber"));
    }

    @Test
    @DisplayName("Invalid recipient routing number throws IllegalArgumentException")
    void invalidRecipientRoutingNumber_throwsIllegalArgument() {
        SandboxPaymentRequest req = new SandboxPaymentRequest(
                new BigDecimal("500000"), new BigDecimal("83.10"), new BigDecimal("6000.00"),
                new BigDecimal("450.00"), new BigDecimal("150.00"),
                "A", "Route A", "Direct", "Same Day", "SBI", "Chase", "Trade", null,
                "Acme India", "VERIFIED_DEMO_KYC", "HDFC ••••4321",
                "US Beneficiary Corp", "BUSINESS", "JPMorgan Chase", "123456789012", "12345", "383 Madison Ave", "FEDWIRE"
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.submitPayment(req)
        );
        assertTrue(ex.getMessage().contains("recipientRoutingNumber"));
    }

    @Test
    @DisplayName("Valid recipient details are masked safely in API response")
    void validPayment_masksRecipientIdentifiers() {
        SandboxPaymentRequest req = new SandboxPaymentRequest(
                new BigDecimal("500000"), new BigDecimal("83.10"), new BigDecimal("6000.00"),
                new BigDecimal("450.00"), new BigDecimal("150.00"),
                "A", "Route A", "Direct", "Same Day", "SBI", "Chase", "Trade", null,
                "Acme Corp India Private Limited", "VERIFIED_DEMO_KYC", "HDFC Bank ••••4321",
                "TechForward Global LLC", "BUSINESS", "JPMorgan Chase Bank, N.A.", "123456789012", "021000021", "383 Madison Ave, New York, NY", "FEDWIRE"
        );

        SandboxPaymentResponse res = service.submitPayment(req);

        assertNotNull(res);
        assertEquals("TechForward Global LLC", res.recipientName());
        assertEquals("****-****-9012", res.maskedAccountNumber());
        assertEquals("021*****1", res.maskedRoutingNumber());
        assertEquals("JPMorgan Chase Bank, N.A.", res.recipientBankName());
        assertEquals("FEDWIRE", res.payoutMethod());
    }

    @Test
    @DisplayName("Indian IFSC code is rejected for US recipient bank routing")
    void indianIfscCode_rejectedForUsRecipientBank() {
        SandboxPaymentRequest req = new SandboxPaymentRequest(
                new BigDecimal("500000"), new BigDecimal("83.10"), new BigDecimal("6000.00"),
                new BigDecimal("450.00"), new BigDecimal("150.00"),
                "A", "Route A", "Direct", "Same Day", "SBI", "Chase", "Trade", null,
                "Acme Corp India Private Limited", "VERIFIED_DEMO_KYC", "HDFC Bank ••••4321",
                "TechForward Global LLC", "BUSINESS", "JPMorgan Chase Bank, N.A.", "123456789012",
                "HDFC0001234", "383 Madison Ave, New York, NY", "FEDWIRE"
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.submitPayment(req)
        );
        assertTrue(ex.getMessage().contains("Indian IFSC code"));
    }

    @Test
    @DisplayName("Duplicate submission with an already existing paymentReference is prevented")
    void duplicateSubmission_throwsIllegalState() {
        SandboxPaymentRequest req = new SandboxPaymentRequest(
                new BigDecimal("500000"), new BigDecimal("83.10"), new BigDecimal("6000.00"),
                new BigDecimal("450.00"), new BigDecimal("150.00"),
                "A", "Route A", "Direct", "Same Day", "SBI", "Chase", "Trade", "SBX-ALREADY-EXISTS",
                "Acme Corp India Private Limited", "VERIFIED_DEMO_KYC", "HDFC Bank ••••4321",
                "TechForward Global LLC", "BUSINESS", "JPMorgan Chase Bank, N.A.", "123456789012",
                "021000021", "383 Madison Ave, New York, NY", "FEDWIRE"
        );

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                service.submitPayment(req)
        );
        assertTrue(ex.getMessage().contains("Duplicate submission prevented"));
    }

    // ─── External Wise Sandbox Provider Adapter Tests ─────────────────────────

    @Test
    @DisplayName("Wise provider reports not available when API key is missing")
    void wiseAdapter_missingCredentials_indicatesNotAvailable() {
        WiseSandboxPaymentProvider wiseProvider = new WiseSandboxPaymentProvider("", "", "");
        assertFalse(wiseProvider.isAvailable());
        assertEquals("EXTERNAL_SANDBOX", wiseProvider.getProviderMode());
        assertTrue(wiseProvider.getMissingPrerequisitesMessage().contains("WISE_SANDBOX_API_KEY"));
    }

    @Test
    @DisplayName("Wise provider reports available when credentials are configured")
    void wiseAdapter_withConfiguredCredentials_reportsAvailable() {
        WiseSandboxPaymentProvider wiseProvider = new WiseSandboxPaymentProvider("mock-key-123", "profile-456", "https://api.sandbox.transferwise.tech");
        assertTrue(wiseProvider.isAvailable());
        assertEquals("mock...-123", wiseProvider.getMaskedApiKey());
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    private SandboxPaymentRequest validRequest() {
        return new SandboxPaymentRequest(
                new BigDecimal("500000"),
                new BigDecimal("6000.00"),
                new BigDecimal("83.10"),
                new BigDecimal("450.00"),
                new BigDecimal("150.00"),
                "A",
                "SBI Direct Clearing",
                "Direct",
                "Same Day",
                "State Bank of India",
                "JPMorgan Chase",
                "Commercial Invoice Settlement"
        );
    }
}
