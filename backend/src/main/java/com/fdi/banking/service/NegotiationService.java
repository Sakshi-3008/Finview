package com.fdi.banking.service;

import com.fdi.banking.dto.Requests;
import com.fdi.banking.dto.Responses;
import com.fdi.banking.event.NegotiationLifecycleEvent;
import com.fdi.banking.model.*;
import com.fdi.banking.model.Enums.*;
import com.fdi.banking.repository.*;
import com.finview.platform.security.BankContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
public class NegotiationService {

    private final NegotiationRequestRepository requests;
    private final CustomerRepository customers;
    private final LoanRepository loans;
    private final FinancialTwinRepository twins;
    private final SimulationRepository simulations;
    private final RepaymentProposalRepository proposals;
    private final NegotiationMessageRepository messages;
    private final AuditEventRepository audit;
    private final FinancialAnalysisService analysis;
    private final LoanCalculationService loanCalculationService;
    private final FinancialProfileRepository profiles;
    private final ApplicationEventPublisher eventPublisher;

    public NegotiationService(
            NegotiationRequestRepository r,
            CustomerRepository c,
            LoanRepository l,
            FinancialTwinRepository t,
            SimulationRepository s,
            RepaymentProposalRepository p,
            NegotiationMessageRepository m,
            AuditEventRepository a,
            FinancialAnalysisService analysis,
            LoanCalculationService loanCalculationService,
            FinancialProfileRepository profiles) {
        this(r, c, l, t, s, p, m, a, analysis, loanCalculationService, profiles, null);
    }

    @Autowired
    public NegotiationService(
            NegotiationRequestRepository r,
            CustomerRepository c,
            LoanRepository l,
            FinancialTwinRepository t,
            SimulationRepository s,
            RepaymentProposalRepository p,
            NegotiationMessageRepository m,
            AuditEventRepository a,
            FinancialAnalysisService analysis,
            LoanCalculationService loanCalculationService,
            FinancialProfileRepository profiles,
            @Autowired(required = false) ApplicationEventPublisher eventPublisher) {
        this.requests = r;
        this.customers = c;
        this.loans = l;
        this.twins = t;
        this.simulations = s;
        this.proposals = p;
        this.messages = m;
        this.audit = a;
        this.analysis = analysis;
        this.loanCalculationService = loanCalculationService;
        this.profiles = profiles;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public NegotiationRequest create(Requests.NegotiationCreateRequest x) {
        Customer customer = customers.findById(x.customerId()).orElseThrow();
        BankContext.assertResourceBelongsToCurrentBank(customer.getBankId(), "customer");
        String effectiveBankId = (customer.getBankId() != null && !customer.getBankId().isBlank())
                ? customer.getBankId()
                : BankContext.resolveBankIdOrDefault("BANK-A");
        // Exact loan matching on creation
        List<Loan> matching = loans.findAllByCustomerIdAndLoanAccount(x.customerId(), x.loanAccount());
        if (matching.isEmpty()) {
            throw new NoSuchElementException(
                    "No loan found matching account " + x.loanAccount() + " for customer " + x.customerId());
        }
        var now = Instant.now();
        var req = NegotiationRequest.builder()
                .id("REQDOC-" + UUID.randomUUID())
                .bankId(effectiveBankId)
                .requestId(nextRequestId())
                .customerId(x.customerId())
                .loanAccount(x.loanAccount())
                .reason(x.reason())
                .customerMessage(x.customerMessage())
                .requestedSupport(x.requestedSupport())
                .twinSnapshotId(x.twinSnapshotId())
                .scenarioId(x.scenarioId())
                .status(NegotiationStatus.SUBMITTED)
                .createdAt(now)
                .updatedAt(now)
                .build();
        req = requests.save(req);
        messages.save(NegotiationMessage.builder()
                .id("MSG-" + UUID.randomUUID())
                .requestId(req.getRequestId())
                .senderRole(Role.CUSTOMER)
                .senderId(x.customerId())
                .message(x.customerMessage())
                .createdAt(now)
                .build());
        event(req, null, NegotiationStatus.SUBMITTED, "Request submitted", x.customerId(), Role.CUSTOMER);
        if (eventPublisher != null) {
            eventPublisher.publishEvent(NegotiationLifecycleEvent.negotiationSubmitted(req.getRequestId(), req.getCustomerId(), x.customerId()));
        }
        return req;
    }

    public Responses.NegotiationCase getCase(String requestId) {
        var r = get(requestId);
        Loan resolvedLoan = null;
        if (r.getLoanAccount() != null && !r.getLoanAccount().isBlank()) {
            List<Loan> matched = loans.findAllByCustomerIdAndLoanAccount(r.getCustomerId(), r.getLoanAccount());
            if (!matched.isEmpty()) {
                resolvedLoan = matched.get(0);
            }
        }
        if (resolvedLoan == null) {
            resolvedLoan = loans.findByCustomerId(r.getCustomerId()).orElse(null);
        }

        return new Responses.NegotiationCase(
                r,
                customers.findById(r.getCustomerId()).orElse(null),
                resolvedLoan,
                twins.findTopByCustomerIdOrderByVersionDesc(r.getCustomerId()).orElse(null),
                simulations.findByCustomerIdOrderByCreatedAtDesc(r.getCustomerId()),
                proposals.findByRequestIdOrderByVersionDesc(requestId),
                messages.findByRequestIdOrderByCreatedAtAsc(requestId),
                audit.findByRequestIdOrderByCreatedAtAsc(requestId));
    }

    public NegotiationRequest get(String id) {
        NegotiationRequest req = requests.findByRequestId(id)
                .or(() -> requests.findById(id))
                .orElseThrow(() -> new NoSuchElementException("Negotiation request not found: " + id));
        BankContext.assertResourceBelongsToCurrentBank(req.getBankId(), "negotiation request");
        return req;
    }

    public List<NegotiationRequest> mine(String customerId) {
        return requests.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .filter(r -> BankContext.matchesCurrentBank(r.getBankId()))
                .toList();
    }

    public List<NegotiationRequest> all() {
        return requests.findAllByOrderByCreatedAtDesc().stream()
                .filter(r -> BankContext.matchesCurrentBank(r.getBankId()))
                .toList();
    }

    public List<Responses.RepaymentPlanCandidate> generatePlanCandidates(String id) {
        return generatePlanCandidates(id, null, null);
    }

    public List<Responses.RepaymentPlanCandidate> generatePlanCandidates(String id, Double targetEmi,
            Integer targetTenure) {
        var req = get(id);

        // 1. Exact Loan Matching by customerId AND loanAccount
        List<Loan> matchedLoans = loans.findAllByCustomerIdAndLoanAccount(req.getCustomerId(), req.getLoanAccount());
        if (matchedLoans.isEmpty()) {
            throw new NoSuchElementException(
                    "No loan found matching account " + req.getLoanAccount() + " for customer " + req.getCustomerId());
        }
        if (matchedLoans.size() > 1) {
            throw new IllegalStateException(
                    "Data integrity error: Multiple loan records found for account " + req.getLoanAccount());
        }
        Loan loan = matchedLoans.get(0);
        if (loan.getStatus() == null || !loan.getStatus().equalsIgnoreCase("ACTIVE")) {
            throw new IllegalStateException(
                    "INACTIVE_LOAN_ACCOUNT: Loan account " + req.getLoanAccount() + " has status " + loan.getStatus());
        }

        double outstanding = loan.getOutstanding();
        double annualRate = loan.getInterestRate();
        int remainingTenure = loan.getRemainingTenure();
        double storedContractualEmi = loan.getEmi();
        double estimatedContractualRemainingOutflow = storedContractualEmi * remainingTenure;

        // 2. Compute Theoretical Baseline Amortization at current remaining tenure
        LoanCalculationService.AmortizationResult theoreticalBaseline = loanCalculationService
                .calculateSchedule(outstanding, annualRate, remainingTenure);
        double theoreticalReducingBalanceRepayment = theoreticalBaseline.totalRepayment().doubleValue();

        // 3. Verify Financial Profile Completeness
        Customer customer = customers.findById(req.getCustomerId()).orElse(null);
        FinancialProfile profile = profiles.findByCustomerId(req.getCustomerId()).orElse(null);

        boolean isProfileComplete = customer != null
                && customer.isOnboardingCompleted()
                && profile != null
                && profile.getMonthlyIncome() > 0
                && profile.getMonthlyExpenses() > 0
                && !Double.isNaN(profile.getMonthlyIncome())
                && !Double.isInfinite(profile.getMonthlyIncome())
                && !Double.isNaN(profile.getMonthlyExpenses())
                && !Double.isInfinite(profile.getMonthlyExpenses())
                && profile.getOtherIncome() >= 0
                && profile.getOtherObligations() >= 0;

        double disposableIncomePreDebt = 0.0;
        if (isProfileComplete) {
            disposableIncomePreDebt = (profile.getMonthlyIncome() + profile.getOtherIncome())
                    - profile.getMonthlyExpenses()
                    - profile.getOtherObligations();
        }

        List<Responses.RepaymentPlanCandidate> candidates = new ArrayList<>();

        // Candidate 1: Mathematical Baseline (Current remaining tenure at contractual
        // rate)
        candidates.add(buildCandidate(
                "Theoretical Reducing-Balance Baseline",
                theoreticalBaseline,
                loan,
                theoreticalReducingBalanceRepayment,
                isProfileComplete,
                disposableIncomePreDebt,
                profile,
                "MATHEMATICAL_BASELINE",
                "Current Contractual Terms",
                "Theoretical Baseline"));

        // Candidate 2: User / Credit-Manager Requested Tenure Scenario (if specified)
        if (targetTenure != null) {
            if (targetTenure < 1) {
                throw new IllegalArgumentException("Target tenure must be at least 1 month");
            }
            LoanCalculationService.AmortizationResult tenureSched = loanCalculationService
                    .calculateSchedule(outstanding, annualRate, targetTenure);
            String policy = targetTenure <= 84
                    ? "Within Operational Search Bound (<= 84 mos)"
                    : "Exceeds Operational Search Bound (> 84 mos)";
            candidates.add(buildCandidate(
                    "Requested Tenure Scenario (" + targetTenure + " mos)",
                    tenureSched,
                    loan,
                    theoreticalReducingBalanceRepayment,
                    isProfileComplete,
                    disposableIncomePreDebt,
                    profile,
                    "USER_REQUESTED_SCENARIO",
                    policy,
                    "Pending Committee Policy"));
        }

        // Candidate 3: User / Credit-Manager Requested Target EMI Scenario (if
        // specified)
        if (targetEmi != null) {
            if (targetEmi <= 0.0) {
                throw new IllegalArgumentException("Target EMI must be greater than zero");
            }
            LoanCalculationService.TenureSolverResult solverResult = loanCalculationService
                    .solveTenureForTargetEmi(outstanding, annualRate, targetEmi, 84);

            if ("SOLVED_TARGET_EMI".equals(solverResult.status()) && solverResult.schedule() != null) {
                candidates.add(buildCandidate(
                        "Requested Target EMI Scenario (" + solverResult.solvedTenure() + " mos)",
                        solverResult.schedule(),
                        loan,
                        theoreticalReducingBalanceRepayment,
                        isProfileComplete,
                        disposableIncomePreDebt,
                        profile,
                        "USER_REQUESTED_SCENARIO",
                        "Within Operational Search Bound (<= 84 mos)",
                        "Pending Committee Policy"));
            } else if ("TENURE_EXCEEDS_SEARCH_BOUND".equals(solverResult.status())) {
                LoanCalculationService.AmortizationResult maxBoundSched = loanCalculationService
                        .calculateSchedule(outstanding, annualRate, 84);
                candidates.add(new Responses.RepaymentPlanCandidate(
                        "Requested Target EMI (Exceeds Search Bound)",
                        maxBoundSched.regularEmi().doubleValue(),
                        84,
                        maxBoundSched.totalRepayment().doubleValue(),
                        "High",
                        "Medium",
                        "Pending Committee Policy",
                        "Operational Search Bound Limit Reached (Target Unmet)",
                        maxBoundSched.finalPayment().doubleValue(),
                        maxBoundSched.totalInterest().doubleValue(),
                        storedContractualEmi,
                        estimatedContractualRemainingOutflow,
                        theoreticalReducingBalanceRepayment,
                        maxBoundSched.totalRepayment().doubleValue() - theoreticalReducingBalanceRepayment,
                        storedContractualEmi - maxBoundSched.regularEmi().doubleValue(),
                        isProfileComplete ? (disposableIncomePreDebt - maxBoundSched.regularEmi().doubleValue()) : 0.0,
                        "TENURE_EXCEEDS_SEARCH_BOUND",
                        isProfileComplete ? ((disposableIncomePreDebt - maxBoundSched.regularEmi().doubleValue() < 0)
                                ? "NEGATIVE_CASHFLOW"
                                : "AFFORDABLE_POSITIVE_CASHFLOW") : "FINANCIAL_DATA_UNAVAILABLE",
                        "USER_REQUESTED_SCENARIO"));
            } else if ("NON_AMORTIZING_LOAN".equals(solverResult.status())) {
                double postCashFlow = isProfileComplete ? (disposableIncomePreDebt - targetEmi) : 0.0;
                candidates.add(new Responses.RepaymentPlanCandidate(
                        "Requested Target EMI (Non-Amortizing)",
                        targetEmi,
                        0,
                        0.0,
                        "Extreme",
                        "High",
                        "Pending Committee Policy",
                        "Non-Amortizing: Target EMI Below Monthly Interest",
                        0.0,
                        0.0,
                        storedContractualEmi,
                        estimatedContractualRemainingOutflow,
                        theoreticalReducingBalanceRepayment,
                        0.0,
                        0.0,
                        postCashFlow,
                        "NON_AMORTIZING_LOAN",
                        isProfileComplete ? "NOT_APPLICABLE_INVALID_SCHEDULE" : "FINANCIAL_DATA_UNAVAILABLE",
                        "USER_REQUESTED_SCENARIO"));
            }
        }

        // If no explicit scenario parameters provided, expose baseline and
        // informational pending policy candidate
        if (targetTenure == null && targetEmi == null) {
            candidates.add(new Responses.RepaymentPlanCandidate(
                    "Policy Approval / Scenario Input Required",
                    0.0,
                    0,
                    0.0,
                    "Pending Input",
                    "Pending Input",
                    "Pending Policy Configuration",
                    "No approved institutional policy or target parameter configured; awaiting credit manager or customer scenario input.",
                    0.0,
                    0.0,
                    storedContractualEmi,
                    estimatedContractualRemainingOutflow,
                    theoreticalReducingBalanceRepayment,
                    0.0,
                    0.0,
                    0.0,
                    "ADDITIONAL_POLICY_INPUT_REQUIRED",
                    isProfileComplete ? "EVALUATION_PENDING_SCENARIO_INPUT" : "FINANCIAL_DATA_UNAVAILABLE",
                    "POLICY_APPROVAL_PENDING"));
        }

        return candidates;
    }

    private Responses.RepaymentPlanCandidate buildCandidate(
            String planName,
            LoanCalculationService.AmortizationResult sched,
            Loan loan,
            double theoreticalReducingBalanceRepayment,
            boolean isProfileComplete,
            double disposableIncomePreDebt,
            FinancialProfile profile,
            String proposalType,
            String policyConstraint,
            String expectedRecovery) {
        double candidateEmi = sched.regularEmi().doubleValue();
        int candidateTenure = sched.tenure();
        double candidateTotalRepayment = sched.totalRepayment().doubleValue();
        double finalPayment = sched.finalPayment().doubleValue();
        double totalInterest = sched.totalInterest().doubleValue();

        double storedContractualEmi = loan.getEmi();
        double estimatedContractualRemainingOutflow = storedContractualEmi * loan.getRemainingTenure();
        double totalRepaymentDifference = candidateTotalRepayment - theoreticalReducingBalanceRepayment;
        double monthlyCashFlowRelief = storedContractualEmi - candidateEmi;

        String stress = "Moderate";
        String risk = "Low";
        String affordabilityStatus;
        double postRestructuringCashFlow = 0.0;

        if (isProfileComplete) {
            postRestructuringCashFlow = disposableIncomePreDebt - candidateEmi;
            affordabilityStatus = postRestructuringCashFlow < 0 ? "NEGATIVE_CASHFLOW" : "AFFORDABLE_POSITIVE_CASHFLOW";

            var metrics = analysis.analyze(
                    profile.getMonthlyIncome() + profile.getOtherIncome(),
                    profile.getMonthlyExpenses(),
                    profile.getOtherObligations(),
                    candidateEmi);
            stress = metrics.getFinancialStress();
            risk = metrics.getRepaymentRisk();
        } else {
            affordabilityStatus = "FINANCIAL_DATA_UNAVAILABLE";
            stress = "Data Incomplete";
            risk = "Pending Disclosure";
        }

        return new Responses.RepaymentPlanCandidate(
                planName,
                candidateEmi,
                candidateTenure,
                candidateTotalRepayment,
                stress,
                risk,
                expectedRecovery,
                policyConstraint,
                finalPayment,
                totalInterest,
                storedContractualEmi,
                estimatedContractualRemainingOutflow,
                theoreticalReducingBalanceRepayment,
                totalRepaymentDifference,
                monthlyCashFlowRelief,
                postRestructuringCashFlow,
                sched.mathematicalStatus(),
                affordabilityStatus,
                proposalType);
    }

    @Transactional
    public NegotiationRequest status(String id, NegotiationStatus target, String actorId, String message) {
        if (target == null) {
            throw new IllegalArgumentException("Target status cannot be null");
        }
        var r = get(id);
        var old = r.getStatus();

        validateStateTransition(id, old, target);

        r.setStatus(target);
        r.setUpdatedAt(Instant.now());
        if (target == NegotiationStatus.PROPOSAL_DECLINED) {
            r.setDeclineReason(message);
        }
        r = requests.save(r);
        event(r, old, target, message, actorId,
                actorId != null && actorId.startsWith("CM") ? Role.CREDIT_MANAGER : Role.CUSTOMER);
        if (target == NegotiationStatus.PROPOSAL_DECLINED && eventPublisher != null) {
            int latestVersion = proposals.findByRequestIdOrderByVersionDesc(id).stream()
                    .mapToInt(RepaymentProposal::getVersion)
                    .max()
                    .orElse(0);
            eventPublisher.publishEvent(NegotiationLifecycleEvent.proposalDeclined(id, r.getCustomerId(), latestVersion, actorId, message));
        }
        return r;
    }

    private void validateStateTransition(String requestId, NegotiationStatus current, NegotiationStatus target) {
        if (current == null || current == target) {
            return;
        }

        // Terminal state COMPLETED cannot be moved backward
        if (current == NegotiationStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Cannot transition request " + requestId + " from COMPLETED to " + target + ". Request is in a terminal completed state.");
        }

        // Post-acceptance protection: customer has accepted, request is pending final processing
        if (current == NegotiationStatus.PENDING_FINAL_PROCESSING || current == NegotiationStatus.CUSTOMER_ACCEPTED) {
            if (target == NegotiationStatus.PROPOSAL_APPROVED ||
                target == NegotiationStatus.PROPOSAL_DECLINED ||
                target == NegotiationStatus.PROPOSAL_DRAFT ||
                target == NegotiationStatus.SUBMITTED ||
                target == NegotiationStatus.UNDER_REVIEW ||
                target == NegotiationStatus.CUSTOMER_REVIEW ||
                target == NegotiationStatus.MODIFICATION_REQUESTED ||
                target == NegotiationStatus.NEGOTIATION_IN_PROGRESS) {
                throw new IllegalArgumentException(
                        "Invalid state transition: Cannot transition request " + requestId + " from " + current + " to " + target + ". Customer has already accepted the proposal.");
            }
        }

        // Terminal declined state protection
        if (current == NegotiationStatus.PROPOSAL_DECLINED) {
            if (target == NegotiationStatus.PROPOSAL_APPROVED ||
                target == NegotiationStatus.CUSTOMER_REVIEW ||
                target == NegotiationStatus.CUSTOMER_ACCEPTED ||
                target == NegotiationStatus.PENDING_FINAL_PROCESSING ||
                target == NegotiationStatus.COMPLETED) {
                throw new IllegalArgumentException(
                        "Invalid state transition: Cannot transition request " + requestId + " from PROPOSAL_DECLINED to " + target + ". Request has already been declined.");
            }
        }
    }

    @Transactional
    public RepaymentProposal createProposal(String id, Requests.ProposalRequest x) {
        var r = get(id);
        int v = proposals.findByRequestIdOrderByVersionDesc(id).stream()
                .mapToInt(RepaymentProposal::getVersion).max().orElse(0) + 1;
        var p = RepaymentProposal.builder()
                .id("PROP-" + UUID.randomUUID())
                .requestId(id)
                .version(v)
                .planName(x.planName())
                .emi(x.emi())
                .tenure(x.tenure())
                .estimatedTotalRepayment(x.estimatedTotalRepayment())
                .estimatedStress(x.estimatedStress())
                .estimatedRisk(x.estimatedRisk())
                .expectedRecovery(x.expectedRecovery())
                .policyConstraintStatus(x.policyConstraintStatus())
                .status(ProposalStatus.DRAFT)
                .creditManagerMessage(x.creditManagerMessage())
                .createdBy(x.createdBy())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        p = proposals.save(p);
        status(id, NegotiationStatus.PROPOSAL_DRAFT, x.createdBy(), "Proposal V" + v + " drafted");
        return p;
    }

    @Transactional
    public RepaymentProposal approveProposal(String id, int version, String managerId) {
        var req = get(id);
        var p = proposals.findByRequestIdAndVersion(id, version).orElseThrow(
                () -> new NoSuchElementException("Proposal V" + version + " not found for request " + id));

        // Idempotency: if proposal already approved and sent to customer, prevent duplicate transition and audit event
        if (req.getStatus() == NegotiationStatus.PROPOSAL_APPROVED && p.getStatus() == ProposalStatus.SENT) {
            return p;
        }

        // Validate request state before database writes
        if (req.getStatus() == NegotiationStatus.PENDING_FINAL_PROCESSING ||
            req.getStatus() == NegotiationStatus.CUSTOMER_ACCEPTED) {
            throw new IllegalArgumentException(
                    "Cannot approve proposal: Request " + id + " has already been accepted by customer.");
        }
        if (req.getStatus() == NegotiationStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Cannot approve proposal: Request " + id + " is already completed.");
        }
        if (req.getStatus() == NegotiationStatus.PROPOSAL_DECLINED) {
            throw new IllegalArgumentException(
                    "Cannot approve proposal: Request " + id + " has been declined.");
        }

        // Validate proposal state before database writes
        if (p.getStatus() == ProposalStatus.ACCEPTED) {
            throw new IllegalArgumentException(
                    "Cannot approve proposal: Proposal V" + version + " has already been accepted by customer.");
        }
        if (p.getStatus() == ProposalStatus.DECLINED) {
            throw new IllegalArgumentException(
                    "Cannot approve proposal: Proposal V" + version + " has been declined.");
        }

        p.setStatus(ProposalStatus.SENT);
        p.setUpdatedAt(Instant.now());
        p = proposals.save(p);
        status(id, NegotiationStatus.PROPOSAL_APPROVED, managerId,
                "Proposal V" + version + " approved and sent to customer");
        if (eventPublisher != null) {
            eventPublisher.publishEvent(NegotiationLifecycleEvent.proposalApproved(id, req.getCustomerId(), p.getId(), version, managerId));
        }
        return p;
    }

    @Transactional
    public RepaymentProposal accept(String id, int version, String customerId) {
        var p = proposals.findByRequestIdAndVersion(id, version).orElseThrow();
        p.setStatus(ProposalStatus.ACCEPTED);
        p.setUpdatedAt(Instant.now());
        p = proposals.save(p);
        status(id, NegotiationStatus.PENDING_FINAL_PROCESSING, customerId,
                "Proposal accepted; pending final bank processing");
        if (eventPublisher != null) {
            eventPublisher.publishEvent(NegotiationLifecycleEvent.proposalAccepted(id, customerId, version));
        }
        return p;
    }

    @Transactional
    public NegotiationRequest finalizeRestructuring(String id, String managerId, String notes) {
        var req = get(id);
        BankContext.assertResourceBelongsToCurrentBank(req.getBankId(), "negotiation request");

        // Validate request state: Must be PENDING_FINAL_PROCESSING or CUSTOMER_ACCEPTED
        if (req.getStatus() != NegotiationStatus.PENDING_FINAL_PROCESSING &&
            req.getStatus() != NegotiationStatus.CUSTOMER_ACCEPTED) {
            throw new IllegalStateException(
                    "Cannot finalize restructuring: Request " + id + " is in status " + req.getStatus() +
                    ". Only requests in PENDING_FINAL_PROCESSING or CUSTOMER_ACCEPTED can be finalized.");
        }

        // Find the customer-accepted proposal
        var acceptedProposal = proposals.findByRequestIdOrderByVersionDesc(id).stream()
                .filter(p -> p.getStatus() == ProposalStatus.ACCEPTED)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Cannot finalize restructuring: No accepted proposal found for request " + id));

        // Validate accepted proposal terms
        if (acceptedProposal.getEmi() <= 0.0 || acceptedProposal.getTenure() <= 0) {
            throw new IllegalStateException(
                    "Cannot finalize restructuring: Accepted proposal has invalid terms (EMI: " +
                    acceptedProposal.getEmi() + ", Tenure: " + acceptedProposal.getTenure() + ").");
        }

        // Retrieve contractual loan record
        List<Loan> matchedLoans = loans.findAllByCustomerIdAndLoanAccount(req.getCustomerId(), req.getLoanAccount());
        Loan loan;
        if (!matchedLoans.isEmpty()) {
            loan = matchedLoans.get(0);
        } else {
            loan = loans.findByCustomerId(req.getCustomerId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Cannot finalize restructuring: No loan record found for customer " + req.getCustomerId()));
        }

        double oldEmi = loan.getEmi();
        int oldTenure = loan.getRemainingTenure();
        double newEmi = acceptedProposal.getEmi();
        int newTenure = acceptedProposal.getTenure();

        // Update loan terms in core banking record
        loan.setEmi(newEmi);
        loan.setRemainingTenure(newTenure);
        loan.setStatus("ACTIVE");
        loans.save(loan);

        // Transition request status to COMPLETED and record audit event
        String auditMsg = "Loan restructuring finalized by credit manager. Contractual EMI updated from ₹" +
                Math.round(oldEmi) + " to ₹" + Math.round(newEmi) + ", tenure updated from " +
                oldTenure + " to " + newTenure + " months." +
                (notes != null && !notes.isBlank() ? " Notes: " + notes.trim() : "");

        NegotiationRequest updatedReq = status(id, NegotiationStatus.COMPLETED, managerId, auditMsg);

        // Publish lifecycle event
        if (eventPublisher != null) {
            eventPublisher.publishEvent(NegotiationLifecycleEvent.restructuringFinalized(
                    id, req.getCustomerId(), acceptedProposal.getId(), acceptedProposal.getVersion(), managerId));
        }

        return updatedReq;
    }

    @Transactional
    public NegotiationRequest requestModification(String id, Requests.ModificationRequest x, String customerId) {
        var r = status(id, NegotiationStatus.MODIFICATION_REQUESTED, customerId, x.message());
        var msg = saveMessageInternal(id, customerId, Role.CUSTOMER, x.message(), null);
        if (eventPublisher != null) {
            eventPublisher.publishEvent(NegotiationLifecycleEvent.modificationRequested(id, customerId, msg.getId(), x.message()));
        }
        return r;
    }

    @Transactional
    public NegotiationMessage sendMessage(String id, Requests.MessageRequest x) {
        var req = get(id);
        var msg = saveMessageInternal(id, x.senderId(), x.senderRole(), x.message(), x.proposalId());
        if (eventPublisher != null) {
            eventPublisher.publishEvent(NegotiationLifecycleEvent.chatMessageSent(id, req.getCustomerId(), msg.getId(), x.senderId(), x.senderRole(), x.message()));
        }
        return msg;
    }

    private NegotiationMessage saveMessageInternal(String id, String senderId, Role senderRole, String message, String proposalId) {
        return messages.save(NegotiationMessage.builder()
                .id("MSG-" + UUID.randomUUID())
                .requestId(id)
                .senderRole(senderRole)
                .senderId(senderId)
                .message(message)
                .proposalId(proposalId)
                .createdAt(Instant.now())
                .build());
    }

    private void event(NegotiationRequest r, NegotiationStatus from, NegotiationStatus to, String msg, String actor,
            Role role) {
        audit.save(AuditEvent.builder()
                .id("AUD-" + UUID.randomUUID())
                .requestId(r.getRequestId())
                .actorId(actor)
                .actorRole(role)
                .eventType("STATUS_CHANGE")
                .fromStatus(from == null ? null : from.name())
                .toStatus(to.name())
                .message(msg)
                .createdAt(Instant.now())
                .build());
    }

    private String nextRequestId() {
        return "REQ" + String.format("%04d", requests.count() + 1001);
    }
}
