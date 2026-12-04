package com.fdi.banking.service;

import com.fdi.banking.model.*;
import com.fdi.banking.model.Enums.NegotiationStatus;
import com.fdi.banking.model.Enums.ProposalStatus;
import com.fdi.banking.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class NegotiationWorkflowProtectionTest {

    private NegotiationRequestRepository requests;
    private CustomerRepository customers;
    private LoanRepository loans;
    private FinancialTwinRepository twins;
    private SimulationRepository simulations;
    private RepaymentProposalRepository proposals;
    private NegotiationMessageRepository messages;
    private AuditEventRepository audit;
    private FinancialAnalysisService analysis;
    private LoanCalculationService loanCalculationService;
    private FinancialProfileRepository profiles;
    private ApplicationEventPublisher eventPublisher;

    private NegotiationService service;

    private final String customerId = "CUST-A-8933";
    private final String requestId = "REQ1003";

    @BeforeEach
    void setUp() {
        requests = Mockito.mock(NegotiationRequestRepository.class);
        customers = Mockito.mock(CustomerRepository.class);
        loans = Mockito.mock(LoanRepository.class);
        twins = Mockito.mock(FinancialTwinRepository.class);
        simulations = Mockito.mock(SimulationRepository.class);
        proposals = Mockito.mock(RepaymentProposalRepository.class);
        messages = Mockito.mock(NegotiationMessageRepository.class);
        audit = Mockito.mock(AuditEventRepository.class);
        analysis = new FinancialAnalysisService();
        loanCalculationService = new LoanCalculationService();
        profiles = Mockito.mock(FinancialProfileRepository.class);
        eventPublisher = Mockito.mock(ApplicationEventPublisher.class);

        service = new NegotiationService(
                requests,
                customers,
                loans,
                twins,
                simulations,
                proposals,
                messages,
                audit,
                analysis,
                loanCalculationService,
                profiles,
                eventPublisher
        );
    }

    @Test
    @DisplayName("Valid approval succeeds before customer acceptance")
    void testValidApprovalBeforeAcceptance() {
        NegotiationRequest req = NegotiationRequest.builder()
                .requestId(requestId)
                .customerId(customerId)
                .status(NegotiationStatus.PROPOSAL_DRAFT)
                .build();
        RepaymentProposal prop = RepaymentProposal.builder()
                .id("PROP-1")
                .requestId(requestId)
                .version(1)
                .status(ProposalStatus.DRAFT)
                .build();

        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(proposals.findByRequestIdAndVersion(requestId, 1)).thenReturn(Optional.of(prop));
        when(proposals.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(requests.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RepaymentProposal approved = service.approveProposal(requestId, 1, "CM2001");

        assertNotNull(approved);
        assertEquals(ProposalStatus.SENT, approved.getStatus());
        assertEquals(NegotiationStatus.PROPOSAL_APPROVED, req.getStatus());
        verify(proposals, times(1)).save(prop);
        verify(requests, times(1)).save(req);
    }

    @Test
    @DisplayName("Repeated approval when already approved is idempotent and prevents duplicate audit events")
    void testApproveProposalIsIdempotentAndDoesNotDuplicateAuditEvent() {
        NegotiationRequest req = NegotiationRequest.builder()
                .requestId(requestId)
                .customerId(customerId)
                .status(NegotiationStatus.PROPOSAL_APPROVED)
                .build();
        RepaymentProposal prop = RepaymentProposal.builder()
                .id("PROP-1")
                .requestId(requestId)
                .version(1)
                .status(ProposalStatus.SENT)
                .build();

        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(proposals.findByRequestIdAndVersion(requestId, 1)).thenReturn(Optional.of(prop));

        RepaymentProposal result = service.approveProposal(requestId, 1, "CM2001");

        assertNotNull(result);
        assertEquals(ProposalStatus.SENT, result.getStatus());
        // Verify no duplicate saves or audit events occurred
        verify(proposals, never()).save(any());
        verify(requests, never()).save(any());
        verify(audit, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Valid decline of an eligible under-review request succeeds")
    void testValidDeclineUnderReview() {
        NegotiationRequest req = NegotiationRequest.builder()
                .requestId(requestId)
                .customerId(customerId)
                .status(NegotiationStatus.UNDER_REVIEW)
                .build();

        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(requests.save(any())).thenAnswer(inv -> inv.getArgument(0));

        NegotiationRequest declined = service.status(requestId, NegotiationStatus.PROPOSAL_DECLINED, "CM2001", "Ineligible");

        assertNotNull(declined);
        assertEquals(NegotiationStatus.PROPOSAL_DECLINED, declined.getStatus());
        assertEquals("Ineligible", declined.getDeclineReason());
        verify(requests, times(1)).save(req);
    }

    @Test
    @DisplayName("Attempting approval after customer acceptance is rejected without database modification")
    void testApproveRejectedWhenPendingFinalProcessing() {
        NegotiationRequest req = NegotiationRequest.builder()
                .requestId(requestId)
                .customerId(customerId)
                .status(NegotiationStatus.PENDING_FINAL_PROCESSING)
                .build();
        RepaymentProposal prop = RepaymentProposal.builder()
                .id("PROP-1")
                .requestId(requestId)
                .version(1)
                .status(ProposalStatus.ACCEPTED)
                .build();

        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(proposals.findByRequestIdAndVersion(requestId, 1)).thenReturn(Optional.of(prop));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.approveProposal(requestId, 1, "CM2001")
        );

        assertTrue(ex.getMessage().contains("already been accepted"));
        // Verify no database writes were made
        verify(proposals, never()).save(any());
        verify(requests, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Attempting decline after customer acceptance is rejected without database modification")
    void testDeclineRejectedWhenPendingFinalProcessing() {
        NegotiationRequest req = NegotiationRequest.builder()
                .requestId(requestId)
                .customerId(customerId)
                .status(NegotiationStatus.PENDING_FINAL_PROCESSING)
                .build();

        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.status(requestId, NegotiationStatus.PROPOSAL_DECLINED, "CM2001", "Decline attempt")
        );

        assertTrue(ex.getMessage().contains("already accepted"));
        verify(requests, never()).save(any());
    }

    @Test
    @DisplayName("Attempting decline when status is CUSTOMER_ACCEPTED is rejected")
    void testDeclineRejectedWhenCustomerAccepted() {
        NegotiationRequest req = NegotiationRequest.builder()
                .requestId(requestId)
                .customerId(customerId)
                .status(NegotiationStatus.CUSTOMER_ACCEPTED)
                .build();

        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.status(requestId, NegotiationStatus.PROPOSAL_DECLINED, "CM2001", "Decline attempt")
        );

        assertTrue(ex.getMessage().contains("already accepted"));
        verify(requests, never()).save(any());
    }

    @Test
    @DisplayName("Attempting backward transition from COMPLETED is rejected")
    void testCompletedRequestCannotBeMovedBackward() {
        NegotiationRequest req = NegotiationRequest.builder()
                .requestId(requestId)
                .customerId(customerId)
                .status(NegotiationStatus.COMPLETED)
                .build();

        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.status(requestId, NegotiationStatus.PROPOSAL_APPROVED, "CM2001", "Reopen")
        );

        assertTrue(ex.getMessage().contains("COMPLETED"));
        verify(requests, never()).save(any());
    }

    @Test
    @DisplayName("Attempting approval after request has been declined is rejected")
    void testApproveRejectedWhenProposalDeclined() {
        NegotiationRequest req = NegotiationRequest.builder()
                .requestId(requestId)
                .customerId(customerId)
                .status(NegotiationStatus.PROPOSAL_DECLINED)
                .build();
        RepaymentProposal prop = RepaymentProposal.builder()
                .id("PROP-1")
                .requestId(requestId)
                .version(1)
                .status(ProposalStatus.DECLINED)
                .build();

        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(proposals.findByRequestIdAndVersion(requestId, 1)).thenReturn(Optional.of(prop));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.approveProposal(requestId, 1, "CM2001")
        );

        assertTrue(ex.getMessage().contains("declined"));
        verify(proposals, never()).save(any());
        verify(requests, never()).save(any());
    }

    @Test
    @DisplayName("Successful final processing updates loan EMI and tenure, completes request, and publishes lifecycle event")
    void testSuccessfulFinalizeRestructuring() {
        NegotiationRequest req = NegotiationRequest.builder()
                .requestId(requestId)
                .customerId(customerId)
                .loanAccount("LN-CUST-A-8933")
                .bankId("BANK-A")
                .status(NegotiationStatus.PENDING_FINAL_PROCESSING)
                .build();

        RepaymentProposal acceptedProp = RepaymentProposal.builder()
                .id("PROP-1")
                .requestId(requestId)
                .version(1)
                .emi(11898.0)
                .tenure(29)
                .status(ProposalStatus.ACCEPTED)
                .build();

        Loan loan = Loan.builder()
                .id("LOAN-1")
                .customerId(customerId)
                .loanAccount("LN-CUST-A-8933")
                .bankId("BANK-A")
                .emi(18000.0)
                .remainingTenure(24)
                .outstanding(300000.0)
                .interestRate(11.5)
                .status("ACTIVE")
                .build();

        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(proposals.findByRequestIdOrderByVersionDesc(requestId)).thenReturn(java.util.List.of(acceptedProp));
        when(loans.findAllByCustomerIdAndLoanAccount(customerId, "LN-CUST-A-8933")).thenReturn(java.util.List.of(loan));
        when(loans.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));
        when(requests.save(any(NegotiationRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        NegotiationRequest result = service.finalizeRestructuring(requestId, "CM2001", "Committee approved");

        assertNotNull(result);
        assertEquals(NegotiationStatus.COMPLETED, result.getStatus());
        assertEquals(11898.0, loan.getEmi());
        assertEquals(29, loan.getRemainingTenure());
        assertEquals("ACTIVE", loan.getStatus());

        verify(loans, times(1)).save(loan);
        verify(requests, times(1)).save(req);
        verify(audit, times(1)).save(any(AuditEvent.class));
        verify(eventPublisher, times(1)).publishEvent(any(Object.class));
    }

    @Test
    @DisplayName("Attempting final processing when request is not in PENDING_FINAL_PROCESSING or CUSTOMER_ACCEPTED is rejected")
    void testFinalizeRestructuringRejectedWhenNotPendingFinalProcessing() {
        NegotiationRequest req = NegotiationRequest.builder()
                .requestId(requestId)
                .customerId(customerId)
                .loanAccount("LN-CUST-A-8933")
                .bankId("BANK-A")
                .status(NegotiationStatus.UNDER_REVIEW)
                .build();

        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                service.finalizeRestructuring(requestId, "CM2001", "premature")
        );

        assertTrue(ex.getMessage().contains("Cannot finalize restructuring"));
        verify(loans, never()).save(any());
        verify(requests, never()).save(any());
    }

    @Test
    @DisplayName("Attempting final processing without an accepted proposal is rejected")
    void testFinalizeRestructuringRejectedWhenNoAcceptedProposal() {
        NegotiationRequest req = NegotiationRequest.builder()
                .requestId(requestId)
                .customerId(customerId)
                .loanAccount("LN-CUST-A-8933")
                .bankId("BANK-A")
                .status(NegotiationStatus.PENDING_FINAL_PROCESSING)
                .build();

        RepaymentProposal sentProp = RepaymentProposal.builder()
                .id("PROP-1")
                .requestId(requestId)
                .version(1)
                .emi(11898.0)
                .tenure(29)
                .status(ProposalStatus.SENT)
                .build();

        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(proposals.findByRequestIdOrderByVersionDesc(requestId)).thenReturn(java.util.List.of(sentProp));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                service.finalizeRestructuring(requestId, "CM2001", "missing acceptance")
        );

        assertTrue(ex.getMessage().contains("No accepted proposal found"));
        verify(loans, never()).save(any());
        verify(requests, never()).save(any());
    }

    @Test
    @DisplayName("Attempting final processing when request is already completed is rejected")
    void testFinalizeRestructuringRejectedWhenAlreadyCompleted() {
        NegotiationRequest req = NegotiationRequest.builder()
                .requestId(requestId)
                .customerId(customerId)
                .loanAccount("LN-CUST-A-8933")
                .bankId("BANK-A")
                .status(NegotiationStatus.COMPLETED)
                .build();

        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                service.finalizeRestructuring(requestId, "CM2001", "duplicate")
        );

        assertTrue(ex.getMessage().contains("Cannot finalize restructuring"));
        verify(loans, never()).save(any());
    }
}
