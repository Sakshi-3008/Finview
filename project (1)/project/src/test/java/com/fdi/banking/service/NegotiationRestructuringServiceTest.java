package com.fdi.banking.service;

import com.fdi.banking.dto.Requests;
import com.fdi.banking.dto.Responses;
import com.fdi.banking.model.*;
import com.fdi.banking.repository.*;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class NegotiationRestructuringServiceTest {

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

    private NegotiationService service;

    private final String customerId = "CUST2001";
    private final String loanAccount = "LN-4829107";
    private final String requestId = "REQ2001";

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
                profiles
        );
    }

    private NegotiationRequest createMockRequest() {
        return NegotiationRequest.builder()
                .id("REQDOC2001")
                .requestId(requestId)
                .customerId(customerId)
                .loanAccount(loanAccount)
                .reason("Need lower EMI")
                .customerMessage("Please help with lower monthly EMI.")
                .status(Enums.NegotiationStatus.SUBMITTED)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    private Loan createMockLoan(String status) {
        return Loan.builder()
                .id("LOAN2001")
                .customerId(customerId)
                .loanAccount(loanAccount)
                .outstanding(380000.0)
                .interestRate(11.5)
                .remainingTenure(20)
                .emi(22000.0)
                .productType("Personal Loan")
                .status(status)
                .build();
    }

    private void mockValidCustomerAndProfile() {
        Customer cust = Customer.builder()
                .id(customerId)
                .name("Amit Sharma")
                .status("ACTIVE")
                .onboardingCompleted(true)
                .build();
        when(customers.findById(customerId)).thenReturn(Optional.of(cust));

        FinancialProfile fp = FinancialProfile.builder()
                .id("PROF2001")
                .customerId(customerId)
                .monthlyIncome(75000.0)
                .monthlyExpenses(32000.0)
                .otherObligations(8000.0)
                .otherIncome(0.0) // legitimate zero
                .build();
        when(profiles.findByCustomerId(customerId)).thenReturn(Optional.of(fp));
    }

    @Test
    @DisplayName("No Heuristics: Default call returns Baseline and Policy Input Required, without +6, +12, or 75% multipliers")
    void testBaselineAndPolicyInputRequiredWhenNoScenarioGiven() {
        var req = createMockRequest();
        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(loans.findAllByCustomerIdAndLoanAccount(customerId, loanAccount))
                .thenReturn(List.of(createMockLoan("ACTIVE")));
        mockValidCustomerAndProfile();

        List<Responses.RepaymentPlanCandidate> candidates = service.generatePlanCandidates(requestId);

        assertNotNull(candidates);
        assertEquals(2, candidates.size());

        // Candidate 1: Mathematical Baseline (tenure = 20, not +6 or +12)
        var baseline = candidates.get(0);
        assertEquals("Theoretical Reducing-Balance Baseline", baseline.planName());
        assertEquals(20, baseline.tenure());
        assertEquals(20969.58, baseline.emi(), 0.01);
        assertEquals(419391.67, baseline.estimatedTotalRepayment(), 0.01);
        assertEquals("MATHEMATICAL_BASELINE", baseline.proposalType());
        assertEquals("AFFORDABLE_POSITIVE_CASHFLOW", baseline.affordabilityStatus());

        // Candidate 2: Informational Policy Input Required
        var policyRequired = candidates.get(1);
        assertEquals("Policy Approval / Scenario Input Required", policyRequired.planName());
        assertEquals("ADDITIONAL_POLICY_INPUT_REQUIRED", policyRequired.mathematicalStatus());
        assertEquals("POLICY_APPROVAL_PENDING", policyRequired.proposalType());
        assertEquals(0.0, policyRequired.emi());

        // Prove no +6 or +12 or 75% assumptions exist
        for (var c : candidates) {
            assertNotEquals("Moderate Extension (+6 mos)", c.planName());
            assertNotEquals("Extended Relief (+12 mos)", c.planName());
            assertNotEquals(26, c.tenure());
            assertNotEquals(32, c.tenure());
        }
    }

    @Test
    @DisplayName("Explicit Requested Target EMI Scenario: Solves exact integer tenure")
    void testExplicitTargetEmiScenarioSolving() {
        var req = createMockRequest();
        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(loans.findAllByCustomerIdAndLoanAccount(customerId, loanAccount))
                .thenReturn(List.of(createMockLoan("ACTIVE")));
        mockValidCustomerAndProfile();

        // Credit Manager requests target EMI = 15,000
        List<Responses.RepaymentPlanCandidate> candidates = service.generatePlanCandidates(requestId, 15000.0, null);

        assertEquals(2, candidates.size());

        // Candidate 1: Baseline
        assertEquals("MATHEMATICAL_BASELINE", candidates.get(0).proposalType());

        // Candidate 2: User Requested Target EMI Scenario
        var requested = candidates.get(1);
        assertEquals("USER_REQUESTED_SCENARIO", requested.proposalType());
        assertEquals("Requested Target EMI Scenario (30 mos)", requested.planName());
        assertEquals(30, requested.tenure());
        assertEquals(14634.81, requested.emi(), 0.01);
        assertEquals(439044.41, requested.estimatedTotalRepayment(), 0.01);
        assertEquals(14634.92, requested.finalPayment(), 0.01);
        assertEquals("AFFORDABLE_POSITIVE_CASHFLOW", requested.affordabilityStatus());
        assertEquals("VALID_AMORTIZING", requested.mathematicalStatus());
    }

    @Test
    @DisplayName("Explicit Requested Target Tenure Scenario: Evaluates exact requested term")
    void testExplicitTargetTenureScenario() {
        var req = createMockRequest();
        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(loans.findAllByCustomerIdAndLoanAccount(customerId, loanAccount))
                .thenReturn(List.of(createMockLoan("ACTIVE")));
        mockValidCustomerAndProfile();

        // Credit Manager requests target tenure = 30 months
        List<Responses.RepaymentPlanCandidate> candidates = service.generatePlanCandidates(requestId, null, 30);

        assertEquals(2, candidates.size());

        var requested = candidates.get(1);
        assertEquals("USER_REQUESTED_SCENARIO", requested.proposalType());
        assertEquals("Requested Tenure Scenario (30 mos)", requested.planName());
        assertEquals(30, requested.tenure());
        assertEquals(14634.81, requested.emi(), 0.01);
        assertEquals(439044.41, requested.estimatedTotalRepayment(), 0.01);
        assertEquals(14634.92, requested.finalPayment(), 0.01);
    }

    @Test
    @DisplayName("Invalid Target Parameters are Rejected")
    void testInvalidTargetParametersRejection() {
        var req = createMockRequest();
        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(loans.findAllByCustomerIdAndLoanAccount(customerId, loanAccount))
                .thenReturn(List.of(createMockLoan("ACTIVE")));
        mockValidCustomerAndProfile();

        // Negative/zero target EMI
        assertThrows(IllegalArgumentException.class, () ->
                service.generatePlanCandidates(requestId, -500.0, null)
        );

        // Zero target tenure
        assertThrows(IllegalArgumentException.class, () ->
                service.generatePlanCandidates(requestId, null, 0)
        );

        // Target EMI below monthly interest returns non-amortizing result with NOT_APPLICABLE_INVALID_SCHEDULE
        var nonAmortizingList = service.generatePlanCandidates(requestId, 3500.0, null);
        var nonAmort = nonAmortizingList.get(1);
        assertEquals("NON_AMORTIZING_LOAN", nonAmort.mathematicalStatus());
        assertEquals(0, nonAmort.tenure());
        assertEquals("NOT_APPLICABLE_INVALID_SCHEDULE", nonAmort.affordabilityStatus());
    }

    @Test
    @DisplayName("Zero Matching Loans Rejection")
    void testZeroMatchingLoansRejection() {
        var req = createMockRequest();
        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(loans.findAllByCustomerIdAndLoanAccount(customerId, loanAccount))
                .thenReturn(Collections.emptyList());

        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () ->
                service.generatePlanCandidates(requestId)
        );
        assertTrue(ex.getMessage().contains("No loan found matching account"));
    }

    @Test
    @DisplayName("Duplicate Matching Loans Integrity Rejection")
    void testDuplicateMatchingLoansRejection() {
        var req = createMockRequest();
        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(loans.findAllByCustomerIdAndLoanAccount(customerId, loanAccount))
                .thenReturn(List.of(createMockLoan("ACTIVE"), createMockLoan("ACTIVE")));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                service.generatePlanCandidates(requestId)
        );
        assertTrue(ex.getMessage().contains("Multiple loan records found for account"));
    }

    @Test
    @DisplayName("Inactive Loan Rejection")
    void testInactiveLoanRejection() {
        var req = createMockRequest();
        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(loans.findAllByCustomerIdAndLoanAccount(customerId, loanAccount))
                .thenReturn(List.of(createMockLoan("CLOSED")));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                service.generatePlanCandidates(requestId)
        );
        assertTrue(ex.getMessage().contains("INACTIVE_LOAN_ACCOUNT"));
    }

    @Test
    @DisplayName("Incomplete Onboarding: Returns FINANCIAL_DATA_UNAVAILABLE")
    void testIncompleteOnboardingReturnsUnavailable() {
        var req = createMockRequest();
        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(loans.findAllByCustomerIdAndLoanAccount(customerId, loanAccount))
                .thenReturn(List.of(createMockLoan("ACTIVE")));

        Customer cust = Customer.builder()
                .id(customerId)
                .name("New Customer")
                .status("ACTIVE")
                .onboardingCompleted(false)
                .build();
        when(customers.findById(customerId)).thenReturn(Optional.of(cust));

        FinancialProfile fp = FinancialProfile.builder()
                .id("PROF2001")
                .customerId(customerId)
                .monthlyIncome(0.0)
                .monthlyExpenses(0.0)
                .otherObligations(0.0)
                .build();
        when(profiles.findByCustomerId(customerId)).thenReturn(Optional.of(fp));

        List<Responses.RepaymentPlanCandidate> candidates = service.generatePlanCandidates(requestId);
        assertNotNull(candidates);
        for (var c : candidates) {
            assertEquals("FINANCIAL_DATA_UNAVAILABLE", c.affordabilityStatus());
        }
    }

    @Test
    @DisplayName("Missing Financial Profile: Returns FINANCIAL_DATA_UNAVAILABLE")
    void testMissingFinancialProfileReturnsUnavailable() {
        var req = createMockRequest();
        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(loans.findAllByCustomerIdAndLoanAccount(customerId, loanAccount))
                .thenReturn(List.of(createMockLoan("ACTIVE")));

        Customer cust = Customer.builder()
                .id(customerId)
                .name("Amit Sharma")
                .status("ACTIVE")
                .onboardingCompleted(true)
                .build();
        when(customers.findById(customerId)).thenReturn(Optional.of(cust));
        when(profiles.findByCustomerId(customerId)).thenReturn(Optional.empty());

        List<Responses.RepaymentPlanCandidate> candidates = service.generatePlanCandidates(requestId);
        for (var c : candidates) {
            assertEquals("FINANCIAL_DATA_UNAVAILABLE", c.affordabilityStatus());
        }
    }

    @Test
    @DisplayName("Negative Post-Restructuring Cash Flow (TC-18 scenario)")
    void testNegativeCashFlowReported() {
        var req = createMockRequest();
        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(loans.findAllByCustomerIdAndLoanAccount(customerId, loanAccount))
                .thenReturn(List.of(createMockLoan("ACTIVE")));

        Customer cust = Customer.builder()
                .id(customerId)
                .name("Low Cashflow Customer")
                .status("ACTIVE")
                .onboardingCompleted(true)
                .build();
        when(customers.findById(customerId)).thenReturn(Optional.of(cust));

        // Income 20,000, Expenses 15,000 -> D_pre_debt = 5,000.
        // Baseline EMI is 20,969.58 -> Post-EMI cash flow = 5,000 - 20,969.58 = -15,969.58 < 0
        FinancialProfile fp = FinancialProfile.builder()
                .id("PROF2001")
                .customerId(customerId)
                .monthlyIncome(20000.0)
                .monthlyExpenses(15000.0)
                .otherObligations(0.0)
                .otherIncome(0.0)
                .build();
        when(profiles.findByCustomerId(customerId)).thenReturn(Optional.of(fp));

        List<Responses.RepaymentPlanCandidate> candidates = service.generatePlanCandidates(requestId);
        var baseline = candidates.get(0);
        assertEquals("NEGATIVE_CASHFLOW", baseline.affordabilityStatus());
        assertTrue(baseline.postRestructuringCashFlow() < 0);
    }

    @Test
    @DisplayName("Independence: Non-amortizing scenario with positive cash flow receives NOT_APPLICABLE_INVALID_SCHEDULE")
    void testMathematicalValidityAndAffordabilityIndependence() {
        var req = createMockRequest();
        when(requests.findByRequestId(requestId)).thenReturn(Optional.of(req));
        when(loans.findAllByCustomerIdAndLoanAccount(customerId, loanAccount))
                .thenReturn(List.of(createMockLoan("ACTIVE")));

        Customer cust = Customer.builder()
                .id(customerId)
                .name("High Cashflow Customer")
                .status("ACTIVE")
                .onboardingCompleted(true)
                .build();
        when(customers.findById(customerId)).thenReturn(Optional.of(cust));

        // Income 75,000, Expenses 32,000, Other debts 8,000 -> D_pre_debt = 35,000
        // Target EMI = 3500 <= monthly interest (380000 * 11.5% / 12 = 3641.67)
        // Post cash flow = 35,000 - 3,500 = +31,500 > 0.
        // Even though cash flow is positive, the schedule is mathematically NON_AMORTIZING_LOAN.
        // It must NOT be falsely marked as AFFORDABLE_POSITIVE_CASHFLOW, nor falsely forced to NEGATIVE_CASHFLOW.
        FinancialProfile fp = FinancialProfile.builder()
                .id("PROF2001")
                .customerId(customerId)
                .monthlyIncome(75000.0)
                .monthlyExpenses(32000.0)
                .otherObligations(8000.0)
                .otherIncome(0.0)
                .build();
        when(profiles.findByCustomerId(customerId)).thenReturn(Optional.of(fp));

        var candidates = service.generatePlanCandidates(requestId, 3500.0, null);
        var nonAmort = candidates.get(1);

        assertEquals("NON_AMORTIZING_LOAN", nonAmort.mathematicalStatus());
        assertEquals("NOT_APPLICABLE_INVALID_SCHEDULE", nonAmort.affordabilityStatus());
        assertEquals(31500.0, nonAmort.postRestructuringCashFlow(), 0.01);
        assertEquals(0, nonAmort.tenure());
    }

    @Test
    @DisplayName("Backend Proposal Validation: Rejects proposal request with zero or negative tenure or emi")
    void testProposalCreationRejectsNonAmortizingZeroTenure() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        // Attempting to propose a non-amortizing candidate with tenure = 0
        var invalidReq = new Requests.ProposalRequest(
                "Requested Target EMI (Non-Amortizing)",
                3500.0,
                0, // invalid tenure
                0.0,
                "Extreme",
                "High",
                "Pending Committee Policy",
                "Non-Amortizing: Target EMI Below Monthly Interest",
                "Test message",
                "CM001"
        );

        var violations = validator.validate(invalidReq);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("tenure")));
    }
}
