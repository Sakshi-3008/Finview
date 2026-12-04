package com.fdi.banking.service;

import com.fdi.banking.dto.*;
import com.fdi.banking.dto.Responses.*;
import com.fdi.banking.event.NegotiationLifecycleEvent;
import com.fdi.banking.model.*;
import com.fdi.banking.repository.*;
import com.finview.platform.security.BankContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class DigitalTwinService {
    private final FinancialTwinRepository twins;
    private final CustomerRepository customers;
    private final LoanRepository loans;
    private final FinancialProfileRepository profiles;
    private final SimulationRepository simulations;
    private final FinancialGoalRepository goals;
    private final FinancialAnalysisService analysis;
    private final ApplicationEventPublisher eventPublisher;

    public DigitalTwinService(
            FinancialTwinRepository t,
            CustomerRepository c,
            LoanRepository l,
            FinancialProfileRepository p,
            SimulationRepository s,
            FinancialGoalRepository g,
            FinancialAnalysisService a) {
        this(t, c, l, p, s, g, a, null);
    }

    @Autowired
    public DigitalTwinService(
            FinancialTwinRepository t,
            CustomerRepository c,
            LoanRepository l,
            FinancialProfileRepository p,
            SimulationRepository s,
            FinancialGoalRepository g,
            FinancialAnalysisService a,
            @Autowired(required = false) ApplicationEventPublisher eventPublisher) {
        twins = t;
        customers = c;
        loans = l;
        profiles = p;
        simulations = s;
        goals = g;
        analysis = a;
        this.eventPublisher = eventPublisher;
    }

    public FinancialTwin get(String customerId) {
        var source = buildFromSource(customerId);
        var latest = twins.findTopByCustomerIdOrderByVersionDesc(customerId).orElse(null);
        if (latest != null && sameSource(latest, source))
            return latest;
        int version = latest == null ? 1 : latest.getVersion() + 1;
        source.setId("TWIN-" + UUID.randomUUID());
        source.setVersion(version);
        return twins.save(source);
    }

    public List<FinancialTwin> history(String customerId) {
        if (BankContext.getCurrentPrincipal() != null) {
            customers.findById(customerId).ifPresent(c -> BankContext.assertResourceBelongsToCurrentBank(c.getBankId(), "customer"));
        }
        return twins.findByCustomerIdOrderByVersionDesc(customerId).stream()
                .filter(t -> BankContext.matchesCurrentBank(t.getBankId()))
                .toList();
    }

    boolean sameSource(FinancialTwin a, FinancialTwin b) {
        if (a == null && b == null)
            return true;
        if (a == null || b == null)
            return false;

        boolean sameProfile = Math.abs(a.getIncome() - b.getIncome()) < .001 &&
                Math.abs(a.getExpenses() - b.getExpenses()) < .001 &&
                Math.abs(a.getOtherObligations() - b.getOtherObligations()) < .001 &&
                Math.abs(a.getSavings() - b.getSavings()) < .001 &&
                Math.abs(a.getEmergencyReserve() - b.getEmergencyReserve()) < .001;

        if (!sameProfile)
            return false;

        var l = a.getLoan();
        var n = b.getLoan();
        if (l == null && n == null)
            return true;
        if (l == null || n == null)
            return false;

        return Math.abs(l.getEmi() - n.getEmi()) < .001 &&
                Math.abs(l.getOutstanding() - n.getOutstanding()) < .001 &&
                Math.abs(l.getInterestRate() - n.getInterestRate()) < .001 &&
                l.getRemainingTenure() == n.getRemainingTenure();
    }

    private FinancialTwin buildFromSource(String customerId) {
        Customer cust = customers.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        BankContext.assertResourceBelongsToCurrentBank(cust.getBankId(), "customer");
        String effectiveBankId = (cust.getBankId() != null && !cust.getBankId().isBlank())
                ? cust.getBankId()
                : BankContext.resolveBankIdOrDefault("BANK-A");
        var l = loans.findByCustomerId(customerId).orElse(null);
        var p = profiles.findByCustomerId(customerId).orElse(null);

        double income = p != null ? p.getMonthlyIncome() + p.getOtherIncome() : 0;
        double expenses = p != null ? p.getMonthlyExpenses() : 0;
        double obligations = p != null ? p.getOtherObligations() : 0;
        double savings = p != null ? p.getSavings() : 0;
        double emergencyReserve = p != null ? p.getEmergencyReserve() : 0;

        double emi = l != null ? l.getEmi() : 0;
        double outstanding = l != null ? l.getOutstanding() : 0;
        double rate = l != null ? l.getInterestRate() : 0;
        int tenure = l != null ? Math.max(1, l.getRemainingTenure()) : 1;
        String loanAccount = l != null ? l.getLoanAccount() : "NO-LOAN-" + customerId;

        var m = analysis.analyze(income, expenses, obligations, emi);
        if (p != null && p.getAvailableBalance() > 0) {
            m.setAvailableBalance(p.getAvailableBalance());
        }

        return FinancialTwin.builder()
                .bankId(effectiveBankId)
                .customerId(customerId)
                .income(income)
                .expenses(expenses)
                .otherObligations(obligations)
                .savings(savings)
                .emergencyReserve(emergencyReserve)
                .loan(FinancialTwin.LoanSnapshot.builder()
                        .loanAccount(loanAccount)
                        .outstanding(outstanding)
                        .emi(emi)
                        .interestRate(rate)
                        .remainingTenure(tenure)
                        .build())
                .financialMetrics(m)
                .state("ACTIVE")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Transactional
    public FinancialTwin saveOnboarding(String customerId, Requests.OnboardingRequest req) {
        Customer c = customers.findById(customerId).orElseGet(() -> {
            String bId = BankContext.resolveBankIdOrDefault("BANK-A");
            return Customer.builder()
                    .id(customerId)
                    .bankId(bId)
                    .status("ACTIVE")
                    .onboardingCompleted(false)
                    .build();
        });
        BankContext.assertResourceBelongsToCurrentBank(c.getBankId(), "customer");
        String effectiveBankId = (c.getBankId() != null && !c.getBankId().isBlank())
                ? c.getBankId()
                : BankContext.resolveBankIdOrDefault("BANK-A");
        c.setBankId(effectiveBankId);
        boolean wasAlreadyCompleted = c.isOnboardingCompleted();

        if (req.fullName() != null && !req.fullName().isBlank())
            c.setName(req.fullName().trim());
        if (req.email() != null && !req.email().isBlank())
            c.setEmail(req.email().trim());
        if (req.contact() != null && !req.contact().isBlank())
            c.setContact(req.contact().trim());
        c.setDob(req.dob());
        c.setEmploymentType(req.employmentType());
        c.setOccupation(req.occupation());
        c.setCity(req.city());
        c.setOnboardingCompleted(true);
        customers.save(c);

        FinancialProfile p = profiles.findByCustomerId(customerId)
                .orElseGet(() -> FinancialProfile.builder()
                        .id("PROFILE-" + customerId)
                        .bankId(effectiveBankId)
                        .customerId(customerId)
                        .build());
        p.setBankId(effectiveBankId);

        double totalExpenses = req.rentExpenses() + req.foodExpenses() + req.utilitiesExpenses() +
                req.transportExpenses() + req.healthcareExpenses() + req.educationExpenses() +
                req.entertainmentExpenses() + req.otherExpenses();

        double totalObligations = req.familySupportObligation() + req.insuranceObligation() +
                req.educationObligation() + req.otherObligationsBreakdown();

        p.setMonthlyIncome(req.primaryMonthlyIncome());
        p.setOtherIncome(req.otherMonthlyIncome());
        p.setPrimaryIncome(req.primaryMonthlyIncome());
        p.setIncomeFrequency(req.incomeFrequency());
        p.setIncomeStability(req.incomeStability());

        p.setMonthlyExpenses(totalExpenses);
        p.setRentExpenses(req.rentExpenses());
        p.setFoodExpenses(req.foodExpenses());
        p.setUtilitiesExpenses(req.utilitiesExpenses());
        p.setTransportExpenses(req.transportExpenses());
        p.setHealthcareExpenses(req.healthcareExpenses());
        p.setEducationExpenses(req.educationExpenses());
        p.setEntertainmentExpenses(req.entertainmentExpenses());
        p.setOtherExpenses(req.otherExpenses());

        p.setOtherObligations(totalObligations);
        p.setFamilySupportObligation(req.familySupportObligation());
        p.setInsuranceObligation(req.insuranceObligation());
        p.setEducationObligation(req.educationObligation());
        p.setOtherObligationsBreakdown(req.otherObligationsBreakdown());

        p.setAvailableBalance(req.availableBalance());
        p.setSavings(req.savings());
        p.setEmergencyReserve(req.emergencyFund());
        p.setInvestments(req.investments());
        profiles.save(p);

        if (req.hasExistingLoans() && req.loansList() != null && !req.loansList().isEmpty()) {
            double totalEmi = 0;
            double totalOutstanding = 0;
            double weightedRateSum = 0;
            int maxTenure = 1;

            for (var item : req.loansList()) {
                totalEmi += item.monthlyEmi();
                totalOutstanding += item.outstandingPrincipal();
                weightedRateSum += (item.interestRate() * item.outstandingPrincipal());
                maxTenure = Math.max(maxTenure, item.remainingTenure());
            }

            double avgRate = totalOutstanding > 0 ? (weightedRateSum / totalOutstanding)
                    : req.loansList().get(0).interestRate();
            String prodType = req.loansList().size() == 1 ? req.loansList().get(0).loanType()
                    : "Multiple Loans (" + req.loansList().size() + ")";

            Loan l = loans.findByCustomerId(customerId)
                    .orElseGet(() -> Loan.builder().id("LOAN-" + customerId).bankId(effectiveBankId).customerId(customerId).build());
            l.setBankId(effectiveBankId);
            l.setLoanAccount("LN-" + customerId);
            l.setOutstanding(totalOutstanding);
            l.setEmi(totalEmi);
            l.setInterestRate(avgRate);
            l.setRemainingTenure(maxTenure);
            l.setProductType(prodType);
            l.setStatus("ACTIVE");
            loans.save(l);
        } else {
            Loan l = loans.findByCustomerId(customerId)
                    .orElseGet(() -> Loan.builder().id("LOAN-" + customerId).bankId(effectiveBankId).customerId(customerId).build());
            l.setBankId(effectiveBankId);
            l.setLoanAccount("NO-LOAN-" + customerId);
            l.setOutstanding(0);
            l.setEmi(0);
            l.setInterestRate(0);
            l.setRemainingTenure(1);
            l.setProductType("No Loans");
            l.setStatus("NO_ACTIVE_LOAN");
            loans.save(l);
        }

        goals.deleteByCustomerId(customerId);
        if (req.goalsList() != null) {
            for (var gi : req.goalsList()) {
                if (gi.goalType() != null && !gi.goalType().isBlank()) {
                    goals.save(FinancialGoal.builder()
                            .id("GOAL-" + UUID.randomUUID())
                            .bankId(effectiveBankId)
                            .customerId(customerId)
                            .goalType(gi.goalType())
                            .targetAmount(gi.targetAmount())
                            .targetDate(gi.targetDate())
                            .monthlyContribution(gi.monthlyContribution())
                            .build());
                }
            }
        }

        FinancialTwin source = buildFromSource(customerId);
        var latest = twins.findTopByCustomerIdOrderByVersionDesc(customerId).orElse(null);
        int version = latest == null ? 1 : latest.getVersion() + 1;
        source.setId("TWIN-" + UUID.randomUUID());
        source.setVersion(version);
        FinancialTwin saved = twins.save(source);
        if (eventPublisher != null) {
            if (!wasAlreadyCompleted) {
                eventPublisher.publishEvent(NegotiationLifecycleEvent.customerOnboarded(customerId, saved.getId()));
            } else {
                eventPublisher
                        .publishEvent(NegotiationLifecycleEvent.customerProfileUpdated(customerId, saved.getId()));
            }
        }
        return saved;
    }

    public List<FinancialGoal> getGoals(String customerId) {
        if (BankContext.getCurrentPrincipal() != null) {
            customers.findById(customerId).ifPresent(c -> BankContext.assertResourceBelongsToCurrentBank(c.getBankId(), "customer"));
        }
        return goals.findByCustomerId(customerId).stream()
                .filter(g -> BankContext.matchesCurrentBank(g.getBankId()))
                .toList();
    }

    public FinancialProfileResponse profile(String customerId) {
        var c = customers.findById(customerId).orElseThrow();
        BankContext.assertResourceBelongsToCurrentBank(c.getBankId(), "customer");
        var p = profiles.findByCustomerId(customerId).orElseThrow();
        var l = loans.findByCustomerId(customerId).orElse(null);
        double emi = l != null ? l.getEmi() : 0;
        double outstanding = l != null ? l.getOutstanding() : 0;
        double rate = l != null ? l.getInterestRate() : 0;
        int tenure = l != null ? l.getRemainingTenure() : 1;

        var m = analysis.analyze(p.getMonthlyIncome() + p.getOtherIncome(), p.getMonthlyExpenses(),
                p.getOtherObligations(), emi);
        if (p.getAvailableBalance() > 0)
            m.setAvailableBalance(p.getAvailableBalance());

        return new FinancialProfileResponse(
                customerId, c.getName(), p.getMonthlyIncome(), p.getMonthlyExpenses(),
                p.getOtherObligations(), p.getSavings(), p.getEmergencyReserve(), p.getOtherIncome(),
                emi, outstanding, rate, tenure, m);
    }

    public SimulationResponse simulate(String customerId, Requests.SimulationRequest r) {
        if (r == null) {
            throw new IllegalArgumentException("Simulation request cannot be null");
        }
        if (r.scenarioType() == null) {
            throw new IllegalArgumentException("Scenario type is required for simulation");
        }

        var b = get(customerId);
        var current = state(b);
        double income = b.getIncome(), expenses = b.getExpenses(), obligations = b.getOtherObligations();
        double emi = b.getLoan() != null ? b.getLoan().getEmi() : 0.0;
        double rate = b.getLoan() != null ? b.getLoan().getInterestRate() : 0.0;
        int tenure = b.getLoan() != null ? b.getLoan().getRemainingTenure() : 1;
        double outstanding = b.getLoan() != null ? b.getLoan().getOutstanding() : 0.0;

        switch (r.scenarioType()) {
            case INCOME_CHANGE -> {
                double pct = r.incomeChangePercent() == null ? 0 : r.incomeChangePercent();
                if (pct < -100.0) {
                    throw new IllegalArgumentException("Income reduction cannot exceed 100%");
                }
                if (pct > 1000.0) {
                    throw new IllegalArgumentException("Income increase percentage cannot exceed 1000%");
                }
                income = income * (1 + pct / 100.0);
            }
            case EXPENSE_CHANGE -> {
                double delta = r.expenseChange() == null ? 0 : r.expenseChange();
                if (expenses + delta < 0) {
                    throw new IllegalArgumentException("Expense change cannot reduce monthly expenses below zero");
                }
                expenses = expenses + delta;
            }
            case INTEREST_RATE_CHANGE -> {
                if (b.getLoan() == null || outstanding <= 0) {
                    throw new IllegalArgumentException(
                            "Cannot simulate interest rate change: customer has no active loan outstanding");
                }
                if (r.interestRate() == null) {
                    throw new IllegalArgumentException("Interest rate is required for INTEREST_RATE_CHANGE scenario");
                }
                if (r.interestRate() < 0.0 || r.interestRate() > 100.0) {
                    throw new IllegalArgumentException("Interest rate must be between 0% and 100%");
                }
                rate = r.interestRate();
                emi = monthlyPayment(outstanding, rate, tenure);
            }
            case EMI_TENURE_CHANGE -> {
                if (b.getLoan() == null || outstanding <= 0) {
                    throw new IllegalArgumentException(
                            "Cannot simulate EMI or tenure change: customer has no active loan outstanding");
                }
                if (r.emi() == null && r.tenure() == null) {
                    throw new IllegalArgumentException(
                            "Either EMI or tenure must be provided for EMI_TENURE_CHANGE scenario");
                }
                if (r.emi() != null && r.tenure() == null) {
                    if (r.emi() <= 0) {
                        throw new IllegalArgumentException("EMI must be greater than zero");
                    }
                    emi = r.emi();
                    tenure = calculateTenure(outstanding, rate, emi);
                } else if (r.tenure() != null && r.emi() == null) {
                    if (r.tenure() <= 0) {
                        throw new IllegalArgumentException("Tenure must be greater than zero");
                    }
                    tenure = r.tenure();
                    emi = monthlyPayment(outstanding, rate, tenure);
                } else {
                    // Both supplied: validate mathematical consistency
                    if (r.emi() <= 0) {
                        throw new IllegalArgumentException("EMI must be greater than zero");
                    }
                    if (r.tenure() <= 0) {
                        throw new IllegalArgumentException("Tenure must be greater than zero");
                    }
                    int minTenure = calculateTenure(outstanding, rate, r.emi());
                    if (r.tenure() < minTenure) {
                        throw new IllegalArgumentException(String.format(
                                "Supplied EMI of %.2f cannot amortize outstanding loan of %.2f within %d months (minimum %d months required)",
                                r.emi(), outstanding, r.tenure(), minTenure));
                    }
                    emi = r.emi();
                    tenure = r.tenure();
                }
            }
            case NEW_OBLIGATION -> {
                if (r.newObligation() == null) {
                    throw new IllegalArgumentException("New obligation amount is required for NEW_OBLIGATION scenario");
                }
                if (r.newObligation() < 0) {
                    throw new IllegalArgumentException("New obligation amount cannot be negative");
                }
                obligations = obligations + r.newObligation();
            }
            case COMBINED -> {
                if (r.simulatedIncome() != null) {
                    if (r.simulatedIncome() < 0) {
                        throw new IllegalArgumentException("Simulated income cannot be negative");
                    }
                    income = r.simulatedIncome();
                } else if (r.incomeChangePercent() != null) {
                    income = income * (1 + r.incomeChangePercent() / 100.0);
                }

                if (r.simulatedExpenses() != null) {
                    if (r.simulatedExpenses() < 0) {
                        throw new IllegalArgumentException("Simulated expenses cannot be negative");
                    }
                    expenses = r.simulatedExpenses();
                } else if (r.expenseChange() != null) {
                    expenses = Math.max(0, expenses + r.expenseChange());
                }

                if (r.newObligation() != null) {
                    if (r.newObligation() < 0) {
                        throw new IllegalArgumentException("New obligation amount cannot be negative");
                    }
                    obligations = obligations + r.newObligation();
                }

                if (r.interestRate() != null) {
                    if (r.interestRate() < 0.0 || r.interestRate() > 100.0) {
                        throw new IllegalArgumentException("Interest rate must be between 0% and 100%");
                    }
                    rate = r.interestRate();
                }

                if (r.emi() != null && r.emi() > 0) {
                    emi = r.emi();
                }
                if (r.tenure() != null && r.tenure() > 0) {
                    tenure = r.tenure();
                }
            }
        }
        if (income < 0 || expenses < 0 || obligations < 0 || emi < 0 || rate < 0 || tenure <= 0) {
            throw new IllegalArgumentException("Calculated simulation values are invalid");
        }
        var m = analysis.analyze(income, expenses, obligations, emi);

        // BK-02: Preserve baseline available balance stock metric from digital twin
        // baseline
        double baselineAvailableBalance = current.metrics() != null ? current.metrics().getAvailableBalance() : 0.0;
        m.setAvailableBalance(baselineAvailableBalance);

        // BK-05: Make simulation impact comparisons null-safe
        var currentMetrics = current.metrics();
        String currentStress = currentMetrics != null && currentMetrics.getFinancialStress() != null
                ? currentMetrics.getFinancialStress()
                : "";
        String currentRisk = currentMetrics != null && currentMetrics.getRepaymentRisk() != null
                ? currentMetrics.getRepaymentRisk()
                : "";
        String simStress = m.getFinancialStress() != null ? m.getFinancialStress() : "";
        String simRisk = m.getRepaymentRisk() != null ? m.getRepaymentRisk() : "";
        double currentDisposable = currentMetrics != null ? currentMetrics.getDisposableIncome() : 0.0;

        var impact = new SimulationImpact(
                income - current.monthlyIncome(),
                expenses - current.monthlyExpenses(),
                obligations - current.otherObligations(),
                emi - current.currentEmi(),
                rate - current.interestRate(),
                m.getDisposableIncome() - currentDisposable,
                Objects.equals(simStress, currentStress) ? "Unchanged" : simStress,
                Objects.equals(simRisk, currentRisk) ? "Unchanged" : simRisk);

        var sim = Simulation.builder()
                .id("SIM-" + UUID.randomUUID())
                .bankId(b.getBankId() != null ? b.getBankId() : BankContext.resolveBankIdOrDefault("BANK-A"))
                .customerId(customerId)
                .name(r.name() != null ? r.name() : r.scenarioType().name())
                .changeDescription(r.changeDescription())
                .scenarioType(r.scenarioType())
                .baseTwinId(b.getId())
                .baseTwinVersion(b.getVersion())
                .simulatedState(Simulation.SimulationState.builder()
                        .income(income)
                        .expenses(expenses)
                        .obligations(obligations)
                        .emi(emi)
                        .tenure(tenure)
                        .rate(rate)
                        .balance(m.getDisposableIncome())
                        .build())
                .impact(m)
                .estimatedTotalRepayment(analysis.totalRepayment(emi, tenure))
                .createdAt(Instant.now())
                .build();
        sim = simulations.save(sim);
        var simState = new FinancialTwinState(income, expenses, obligations, b.getSavings(), b.getEmergencyReserve(),
                emi, outstanding, rate, tenure, m);
        return new SimulationResponse(sim.getId(), r.scenarioType().name(), current, simState, impact, sim);
    }

    public int calculateTenure(double principal, double annualRate, double emi) {
        if (principal <= 0)
            return 1;
        if (emi <= 0)
            throw new IllegalArgumentException("EMI must be greater than zero");
        double r = annualRate / 1200.0;
        if (r == 0) {
            return Math.max(1, (int) Math.ceil(principal / emi));
        }
        double monthlyInterest = principal * r;
        if (emi <= monthlyInterest) {
            throw new IllegalArgumentException(String.format(
                    "Monthly EMI (%.2f) must exceed monthly interest charges (%.2f) to amortize the loan",
                    emi, monthlyInterest));
        }
        double ratio = (principal * r) / emi;
        double months = -Math.log(1.0 - ratio) / Math.log(1.0 + r);
        return Math.max(1, (int) Math.ceil(months));
    }

    private FinancialTwinState state(FinancialTwin b) {
        var l = b.getLoan();
        double emi = l != null ? l.getEmi() : 0.0;
        double outstanding = l != null ? l.getOutstanding() : 0.0;
        double rate = l != null ? l.getInterestRate() : 0.0;
        int tenure = l != null ? l.getRemainingTenure() : 1;
        return new FinancialTwinState(
                b.getIncome(), b.getExpenses(), b.getOtherObligations(),
                b.getSavings(), b.getEmergencyReserve(), emi,
                outstanding, rate, tenure, b.getFinancialMetrics());
    }

    public double monthlyPayment(double principal, double annualRate, int months) {
        if (principal <= 0 || months <= 0)
            return 0;
        double r = annualRate / 1200.0;
        if (r == 0)
            return principal / months;
        return principal * r * Math.pow(1 + r, months) / (Math.pow(1 + r, months) - 1);
    }

    public List<Simulation> simulations(String customerId) {
        if (BankContext.getCurrentPrincipal() != null) {
            customers.findById(customerId).ifPresent(c -> BankContext.assertResourceBelongsToCurrentBank(c.getBankId(), "customer"));
        }
        return simulations.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .filter(s -> BankContext.matchesCurrentBank(s.getBankId()))
                .toList();
    }

    public void deleteSimulation(String customerId, String id) {
        var sim = simulations.findById(id).orElseThrow();
        BankContext.assertResourceBelongsToCurrentBank(sim.getBankId(), "simulation");
        if (!customerId.equals(sim.getCustomerId())) {
            throw new IllegalArgumentException("Simulation does not belong to this customer");
        }
        simulations.delete(sim);
    }
}
