package com.fdi.banking.service;

import com.fdi.banking.dto.Requests;
import com.fdi.banking.dto.Responses;
import com.fdi.banking.model.*;
import com.fdi.banking.model.Enums.ScenarioType;
import com.fdi.banking.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class DigitalTwinServiceTest {

    private FinancialTwinRepository twins;
    private CustomerRepository customers;
    private LoanRepository loans;
    private FinancialProfileRepository profiles;
    private SimulationRepository simulations;
    private FinancialGoalRepository goals;

    private FinancialAnalysisService analysis;
    private DigitalTwinService service;

    private final String testCustomerId = "TEST-CUST-999";
    private Customer mockCustomer;
    private FinancialProfile mockProfile;
    private Loan mockLoan;
    private FinancialTwin mockTwin;

    // In-memory test stores
    private final Map<String, Customer> customerStore = new HashMap<>();
    private final Map<String, FinancialProfile> profileStore = new HashMap<>();
    private final Map<String, Loan> loanStore = new HashMap<>();
    private final List<FinancialTwin> twinStore = new ArrayList<>();
    private final List<Simulation> simulationStore = new ArrayList<>();
    private final List<FinancialGoal> goalStore = new ArrayList<>();

    // Save-call invocation counters
    private final AtomicInteger profileSaveCount = new AtomicInteger(0);
    private final AtomicInteger loanSaveCount = new AtomicInteger(0);
    private final AtomicInteger twinSaveCount = new AtomicInteger(0);
    private final AtomicInteger simulationSaveCount = new AtomicInteger(0);

    @BeforeEach
    void setUp() {
        customerStore.clear();
        profileStore.clear();
        loanStore.clear();
        twinStore.clear();
        simulationStore.clear();
        goalStore.clear();

        profileSaveCount.set(0);
        loanSaveCount.set(0);
        twinSaveCount.set(0);
        simulationSaveCount.set(0);

        analysis = new FinancialAnalysisService();

        // Lightweight in-memory dynamic proxies - avoids dynamic Java agent / ByteBuddy self-attachment
        customers = createProxy(CustomerRepository.class, (method, args) -> {
            if ("findById".equals(method.getName())) {
                return Optional.ofNullable(customerStore.get((String) args[0]));
            }
            if ("save".equals(method.getName())) {
                Customer c = (Customer) args[0];
                customerStore.put(c.getId(), c);
                return c;
            }
            return null;
        });

        profiles = createProxy(FinancialProfileRepository.class, (method, args) -> {
            if ("findByCustomerId".equals(method.getName())) {
                return Optional.ofNullable(profileStore.get((String) args[0]));
            }
            if ("save".equals(method.getName())) {
                profileSaveCount.incrementAndGet();
                FinancialProfile p = (FinancialProfile) args[0];
                profileStore.put(p.getCustomerId(), p);
                return p;
            }
            return null;
        });

        loans = createProxy(LoanRepository.class, (method, args) -> {
            if ("findByCustomerId".equals(method.getName())) {
                return Optional.ofNullable(loanStore.get((String) args[0]));
            }
            if ("save".equals(method.getName())) {
                loanSaveCount.incrementAndGet();
                Loan l = (Loan) args[0];
                loanStore.put(l.getCustomerId(), l);
                return l;
            }
            return null;
        });

        twins = createProxy(FinancialTwinRepository.class, (method, args) -> {
            if ("findTopByCustomerIdOrderByVersionDesc".equals(method.getName())) {
                String cId = (String) args[0];
                return twinStore.stream()
                    .filter(t -> cId.equals(t.getCustomerId()))
                    .max(Comparator.comparingInt(FinancialTwin::getVersion));
            }
            if ("findByCustomerIdOrderByVersionDesc".equals(method.getName())) {
                String cId = (String) args[0];
                return twinStore.stream()
                    .filter(t -> cId.equals(t.getCustomerId()))
                    .sorted(Comparator.comparingInt(FinancialTwin::getVersion).reversed())
                    .toList();
            }
            if ("save".equals(method.getName())) {
                twinSaveCount.incrementAndGet();
                FinancialTwin t = (FinancialTwin) args[0];
                twinStore.add(t);
                return t;
            }
            return null;
        });

        simulations = createProxy(SimulationRepository.class, (method, args) -> {
            if ("save".equals(method.getName())) {
                simulationSaveCount.incrementAndGet();
                Simulation s = (Simulation) args[0];
                simulationStore.add(s);
                return s;
            }
            if ("findByCustomerIdOrderByCreatedAtDesc".equals(method.getName())) {
                String cId = (String) args[0];
                return simulationStore.stream()
                    .filter(s -> cId.equals(s.getCustomerId()))
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .toList();
            }
            if ("findById".equals(method.getName())) {
                String sId = (String) args[0];
                return simulationStore.stream().filter(s -> sId.equals(s.getId())).findFirst();
            }
            if ("delete".equals(method.getName())) {
                Simulation s = (Simulation) args[0];
                simulationStore.removeIf(x -> x.getId().equals(s.getId()));
                return null;
            }
            return null;
        });

        goals = createProxy(FinancialGoalRepository.class, (method, args) -> {
            if ("findByCustomerId".equals(method.getName())) {
                String cId = (String) args[0];
                return goalStore.stream().filter(g -> cId.equals(g.getCustomerId())).toList();
            }
            if ("deleteByCustomerId".equals(method.getName())) {
                String cId = (String) args[0];
                goalStore.removeIf(g -> cId.equals(g.getCustomerId()));
                return null;
            }
            if ("save".equals(method.getName())) {
                FinancialGoal g = (FinancialGoal) args[0];
                goalStore.add(g);
                return g;
            }
            return null;
        });

        service = new DigitalTwinService(twins, customers, loans, profiles, simulations, goals, analysis);

        // Populate test fixture
        mockCustomer = Customer.builder()
            .id(testCustomerId)
            .name("Test User")
            .email("test@example.com")
            .onboardingCompleted(true)
            .build();
        customerStore.put(testCustomerId, mockCustomer);

        mockProfile = FinancialProfile.builder()
            .id("PROFILE-" + testCustomerId)
            .customerId(testCustomerId)
            .monthlyIncome(75000)
            .otherIncome(0)
            .monthlyExpenses(32000)
            .otherObligations(8000)
            .savings(100000)
            .emergencyReserve(50000)
            .availableBalance(45000)
            .build();
        profileStore.put(testCustomerId, mockProfile);

        mockLoan = Loan.builder()
            .id("LOAN-" + testCustomerId)
            .customerId(testCustomerId)
            .loanAccount("LN-999")
            .outstanding(380000)
            .emi(22000)
            .interestRate(11.5)
            .remainingTenure(20)
            .status("ACTIVE")
            .build();
        loanStore.put(testCustomerId, mockLoan);

        var metrics = analysis.analyze(75000, 32000, 8000, 22000);
        metrics.setAvailableBalance(45000);

        mockTwin = FinancialTwin.builder()
            .id("TWIN-INITIAL-1")
            .customerId(testCustomerId)
            .income(75000)
            .expenses(32000)
            .otherObligations(8000)
            .savings(100000)
            .emergencyReserve(50000)
            .loan(FinancialTwin.LoanSnapshot.builder()
                .loanAccount("LN-999")
                .outstanding(380000)
                .emi(22000)
                .interestRate(11.5)
                .remainingTenure(20)
                .build())
            .financialMetrics(metrics)
            .version(1)
            .state("ACTIVE")
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
        twinStore.add(mockTwin);
    }

    @FunctionalInterface
    interface InvocationHandlerLogic {
        Object handle(java.lang.reflect.Method method, Object[] args) throws Throwable;
    }

    @SuppressWarnings("unchecked")
    private <T> T createProxy(Class<T> iface, InvocationHandlerLogic logic) {
        return (T) Proxy.newProxyInstance(
            iface.getClassLoader(),
            new Class<?>[]{iface},
            (proxy, method, args) -> logic.handle(method, args)
        );
    }

    // -------------------------------------------------------------
    // 1. BK-01: Correct EMI and Tenure Simulation
    // -------------------------------------------------------------

    @Test
    @DisplayName("BK-01: Test EMI recalculation when tenure changes")
    void testEmiRecalculationWhenTenureChanges() {
        var req = new Requests.SimulationRequest(
            ScenarioType.EMI_TENURE_CHANGE,
            null, null, null, null, 32, null, "Tenure Extension", "Extending tenure to 32 months"
        );

        Responses.SimulationResponse resp = service.simulate(testCustomerId, req);

        assertNotNull(resp);
        assertEquals(32, resp.simulated().remainingTenureMonths());
        // Amortized payment for 380k at 11.5% for 32 months is approx 13,845.12
        assertTrue(resp.simulated().currentEmi() < 22000, "EMI must decrease with extended tenure");
        assertEquals(13845.12, resp.simulated().currentEmi(), 1.0);
        // Disposable income should increase due to lower EMI
        assertTrue(resp.simulated().metrics().getDisposableIncome() > resp.current().metrics().getDisposableIncome());
    }

    @Test
    @DisplayName("BK-01: Test tenure calculation when EMI changes")
    void testTenureCalculationWhenEmiChanges() {
        var req = new Requests.SimulationRequest(
            ScenarioType.EMI_TENURE_CHANGE,
            null, null, null, 15000.0, null, null, "Lower EMI", "Reducing EMI to 15000"
        );

        Responses.SimulationResponse resp = service.simulate(testCustomerId, req);

        assertNotNull(resp);
        assertEquals(15000.0, resp.simulated().currentEmi());
        // Required tenure for 380k at 11.5% with 15000 EMI is ceil(29.16) = 30 months
        assertEquals(30, resp.simulated().remainingTenureMonths());
    }

    @Test
    @DisplayName("BK-01: Test zero-interest loan tenure and EMI calculation")
    void testZeroInterestLoanCalculation() {
        // Principal 120,000, Rate 0.0, EMI 10,000 -> tenure should be 12 months
        int tenure = service.calculateTenure(120000, 0.0, 10000);
        assertEquals(12, tenure);

        // Principal 120,000, Rate 0.0, Tenure 24 -> EMI should be 5,000
        double emi = service.monthlyPayment(120000, 0.0, 24);
        assertEquals(5000.0, emi, 0.001);
    }

    @Test
    @DisplayName("BK-01: Test EMI below monthly interest rejection")
    void testEmiBelowMonthlyInterestRejection() {
        // 380,000 at 11.5% has monthly interest of approx 3,641.67. EMI of 3,000 cannot pay interest.
        var req = new Requests.SimulationRequest(
            ScenarioType.EMI_TENURE_CHANGE,
            null, null, null, 3000.0, null, null, "Too Low EMI", null
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            service.simulate(testCustomerId, req)
        );
        assertTrue(ex.getMessage().contains("must exceed monthly interest charges"));
    }

    @Test
    @DisplayName("BK-01: Test invalid EMI and tenure combination rejection")
    void testInvalidEmiAndTenureCombination() {
        // 380,000 at 11.5% with EMI 15000 requires at least 30 months. Supplying tenure of 20 months is insufficient.
        var req = new Requests.SimulationRequest(
            ScenarioType.EMI_TENURE_CHANGE,
            null, null, null, 15000.0, 20, null, "Inconsistent Plan", null
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            service.simulate(testCustomerId, req)
        );
        assertTrue(ex.getMessage().contains("cannot amortize outstanding loan"));
    }

    @Test
    @DisplayName("BK-01: Test zero EMI rejection in EMI_TENURE_CHANGE")
    void testZeroEmiRejected() {
        var req = new Requests.SimulationRequest(
            ScenarioType.EMI_TENURE_CHANGE,
            null, null, null, 0.0, null, null, "Zero EMI", null
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            service.simulate(testCustomerId, req)
        );
        assertTrue(ex.getMessage().contains("EMI must be greater than zero"));
    }

    @Test
    @DisplayName("BK-01: Test invalid tenure rejection in EMI_TENURE_CHANGE")
    void testInvalidTenureRejected() {
        var reqZero = new Requests.SimulationRequest(
            ScenarioType.EMI_TENURE_CHANGE,
            null, null, null, null, 0, null, "Zero Tenure", null
        );
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () ->
            service.simulate(testCustomerId, reqZero)
        );
        assertTrue(ex1.getMessage().contains("Tenure must be greater than zero"));

        var reqNeg = new Requests.SimulationRequest(
            ScenarioType.EMI_TENURE_CHANGE,
            null, null, null, null, -10, null, "Neg Tenure", null
        );
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () ->
            service.simulate(testCustomerId, reqNeg)
        );
        assertTrue(ex2.getMessage().contains("Tenure must be greater than zero"));
    }

    @Test
    @DisplayName("BK-01: Test no-active-loan behavior throws clear validation error")
    void testNoActiveLoanBehavior() {
        loanStore.remove(testCustomerId);

        var noLoanTwin = FinancialTwin.builder()
            .id("TWIN-NOLOAN")
            .customerId(testCustomerId)
            .income(75000)
            .expenses(32000)
            .loan(FinancialTwin.LoanSnapshot.builder().outstanding(0).emi(0).interestRate(0).remainingTenure(1).build())
            .financialMetrics(analysis.analyze(75000, 32000, 0, 0))
            .build();
        twinStore.clear();
        twinStore.add(noLoanTwin);

        var req = new Requests.SimulationRequest(
            ScenarioType.EMI_TENURE_CHANGE,
            null, null, null, null, 24, null, "Extend", null
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            service.simulate(testCustomerId, req)
        );
        assertTrue(ex.getMessage().contains("customer has no active loan outstanding"));
    }

    // -------------------------------------------------------------
    // 2. BK-02: Available Balance Consistency
    // -------------------------------------------------------------

    @Test
    @DisplayName("BK-02: Available balance remains consistent between baseline and simulation")
    void testAvailableBalanceConsistency() {
        var req = new Requests.SimulationRequest(
            ScenarioType.EXPENSE_CHANGE,
            null, 5000.0, null, null, null, null, "Higher Food Expense", null
        );

        Responses.SimulationResponse resp = service.simulate(testCustomerId, req);

        // Baseline available balance was 45,000 (stock metric from profile)
        assertEquals(45000.0, resp.current().metrics().getAvailableBalance());
        assertEquals(45000.0, resp.simulated().metrics().getAvailableBalance(),
            "Simulated available balance must preserve baseline deposit liquidity");

        // Disposable income should drop by 5,000 (from 13,000 to 8,000)
        assertEquals(13000.0, resp.current().metrics().getDisposableIncome());
        assertEquals(8000.0, resp.simulated().metrics().getDisposableIncome());
        assertEquals(-5000.0, resp.impact().disposableIncomeChange());
    }

    // -------------------------------------------------------------
    // 3. BK-03: Financial Twin Version Detection & sameSource Null Tests
    // -------------------------------------------------------------

    @Test
    @DisplayName("BK-03: Emergency reserve changes detected by sameSource and increments version")
    void testEmergencyReserveChangeDetected() {
        // Profile has updated emergency reserve: 75,000 instead of 50,000
        mockProfile.setEmergencyReserve(75000);

        FinancialTwin updated = service.get(testCustomerId);

        assertNotNull(updated);
        assertEquals(2, updated.getVersion(), "Twin version must increment when emergency reserve changes");
        assertEquals(75000, updated.getEmergencyReserve());
        assertEquals(2, twinStore.size());
    }

    @Test
    @DisplayName("BK-03: Both loan snapshots genuinely null evaluate to sameSource true")
    void testBothLoanSnapshotsGenuinelyNull() {
        FinancialTwin twinA = FinancialTwin.builder()
            .income(50000).expenses(20000).otherObligations(5000).savings(30000).emergencyReserve(10000)
            .loan(null)
            .build();

        FinancialTwin twinB = FinancialTwin.builder()
            .income(50000).expenses(20000).otherObligations(5000).savings(30000).emergencyReserve(10000)
            .loan(null)
            .build();

        assertTrue(service.sameSource(twinA, twinB),
            "When both loan snapshots are genuinely null and profile matches, sameSource must be true");
    }

    @Test
    @DisplayName("BK-03: One loan snapshot null and the other non-null evaluate to sameSource false")
    void testOneLoanSnapshotNullAndOtherNonNull() {
        FinancialTwin twinWithNullLoan = FinancialTwin.builder()
            .income(50000).expenses(20000).otherObligations(5000).savings(30000).emergencyReserve(10000)
            .loan(null)
            .build();

        FinancialTwin twinWithLoan = FinancialTwin.builder()
            .income(50000).expenses(20000).otherObligations(5000).savings(30000).emergencyReserve(10000)
            .loan(FinancialTwin.LoanSnapshot.builder().outstanding(100000).emi(5000).interestRate(10).remainingTenure(24).build())
            .build();

        assertFalse(service.sameSource(twinWithNullLoan, twinWithLoan),
            "When one loan snapshot is null and the other is non-null, sameSource must be false");
        assertFalse(service.sameSource(twinWithLoan, twinWithNullLoan),
            "Symmetric check: when one loan snapshot is null and the other is non-null, sameSource must be false");
    }

    @Test
    @DisplayName("BK-03: Unchanged source does not create unnecessary versions")
    void testUnchangedSourceDoesNotCreateNewVersions() {
        int initialCount = twinStore.size();

        FinancialTwin result = service.get(testCustomerId);

        assertEquals(mockTwin.getId(), result.getId());
        assertEquals(mockTwin.getVersion(), result.getVersion());
        assertEquals(initialCount, twinStore.size(), "No new twin version should be saved for identical source");
        assertEquals(0, twinSaveCount.get());
    }

    // -------------------------------------------------------------
    // 4. BK-04: Scenario-Specific Validations
    // -------------------------------------------------------------

    @Test
    @DisplayName("BK-04: Null simulation request rejected")
    void testNullSimulationRequestRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            service.simulate(testCustomerId, null)
        );
        assertEquals("Simulation request cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("BK-04: Null scenarioType rejected")
    void testNullScenarioTypeRejected() {
        var req = new Requests.SimulationRequest(null, null, null, null, null, null, null, null, null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            service.simulate(testCustomerId, req)
        );
        assertEquals("Scenario type is required for simulation", ex.getMessage());
    }

    @Test
    @DisplayName("BK-04: Income reduction beyond 100% rejected")
    void testIncomeReductionBeyond100PercentRejected() {
        var req = new Requests.SimulationRequest(
            ScenarioType.INCOME_CHANGE, -120.0, null, null, null, null, null, "Drop", null
        );
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            service.simulate(testCustomerId, req)
        );
        assertTrue(ex.getMessage().contains("Income reduction cannot exceed 100%"));
    }

    @Test
    @DisplayName("BK-04: Negative calculated expenses rejected")
    void testNegativeCalculatedExpensesRejected() {
        // Baseline expenses are 32000. Delta of -40000 produces negative expenses (-8000).
        var req = new Requests.SimulationRequest(
            ScenarioType.EXPENSE_CHANGE, null, -40000.0, null, null, null, null, "Negative Expenses", null
        );
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            service.simulate(testCustomerId, req)
        );
        assertTrue(ex.getMessage().contains("Expense change cannot reduce monthly expenses below zero"));
    }

    @Test
    @DisplayName("BK-04: Missing NEW_OBLIGATION amount rejected")
    void testMissingNewObligationAmountRejected() {
        var req = new Requests.SimulationRequest(
            ScenarioType.NEW_OBLIGATION, null, null, null, null, null, null, "Missing Obligation", null
        );
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            service.simulate(testCustomerId, req)
        );
        assertTrue(ex.getMessage().contains("New obligation amount is required for NEW_OBLIGATION scenario"));
    }

    @Test
    @DisplayName("BK-04: Negative new obligation rejected")
    void testNegativeNewObligationRejected() {
        var req = new Requests.SimulationRequest(
            ScenarioType.NEW_OBLIGATION, null, null, null, null, null, -2000.0, "Negative Obligation", null
        );
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            service.simulate(testCustomerId, req)
        );
        assertTrue(ex.getMessage().contains("New obligation amount cannot be negative"));
    }

    @Test
    @DisplayName("BK-04: Invalid interest rate rejected")
    void testInvalidInterestRateRejected() {
        var reqHigh = new Requests.SimulationRequest(
            ScenarioType.INTEREST_RATE_CHANGE, null, null, 150.0, null, null, null, "Rate", null
        );
        assertThrows(IllegalArgumentException.class, () -> service.simulate(testCustomerId, reqHigh));

        var reqNeg = new Requests.SimulationRequest(
            ScenarioType.INTEREST_RATE_CHANGE, null, null, -2.0, null, null, null, "Rate", null
        );
        assertThrows(IllegalArgumentException.class, () -> service.simulate(testCustomerId, reqNeg));
    }

    // -------------------------------------------------------------
    // 5. BK-05: Simulation Null Safety & All 5 Scenarios Regression
    // -------------------------------------------------------------

    @Test
    @DisplayName("BK-05: Null-safe SimulationImpact comparisons with missing optional metrics")
    void testNullSafeSimulationImpactComparisons() {
        // Twin baseline with null stress and risk
        FinancialMetrics nullMetrics = FinancialMetrics.builder()
            .disposableIncome(13000)
            .availableBalance(45000)
            .repaymentCapacity(null)
            .financialStress(null)
            .repaymentRisk(null)
            .build();

        mockTwin.setFinancialMetrics(nullMetrics);

        var req = new Requests.SimulationRequest(
            ScenarioType.INCOME_CHANGE, 10.0, null, null, null, null, null, "Inc", null
        );

        Responses.SimulationResponse resp = assertDoesNotThrow(() ->
            service.simulate(testCustomerId, req)
        );

        assertNotNull(resp);
        assertNotNull(resp.impact());
        // Since baseline stress/risk was null and new simulated stress/risk is non-null, impact reflects new values without NPE
        assertNotNull(resp.impact().stressChange());
        assertNotNull(resp.impact().riskChange());
    }

    @Test
    @DisplayName("BK-05: All five scenarios still work with valid inputs")
    void testAllFiveScenariosWorkValidly() {
        // 1. Income change (+10%)
        var r1 = service.simulate(testCustomerId, new Requests.SimulationRequest(ScenarioType.INCOME_CHANGE, 10.0, null, null, null, null, null, "Inc", null));
        assertEquals(82500.0, r1.simulated().monthlyIncome());

        // 2. Expense change (+5000)
        var r2 = service.simulate(testCustomerId, new Requests.SimulationRequest(ScenarioType.EXPENSE_CHANGE, null, 5000.0, null, null, null, null, "Exp", null));
        assertEquals(37000.0, r2.simulated().monthlyExpenses());

        // 3. Interest rate change (8.5%)
        var r3 = service.simulate(testCustomerId, new Requests.SimulationRequest(ScenarioType.INTEREST_RATE_CHANGE, null, null, 8.5, null, null, null, "Rate", null));
        assertEquals(8.5, r3.simulated().interestRate());
        assertTrue(r3.simulated().currentEmi() < 22000);

        // 4. EMI tenure change (32 mo)
        var r4 = service.simulate(testCustomerId, new Requests.SimulationRequest(ScenarioType.EMI_TENURE_CHANGE, null, null, null, null, 32, null, "Tenure", null));
        assertEquals(32, r4.simulated().remainingTenureMonths());

        // 5. New obligation (5000)
        var r5 = service.simulate(testCustomerId, new Requests.SimulationRequest(ScenarioType.NEW_OBLIGATION, null, null, null, null, null, 5000.0, "Obl", null));
        assertEquals(13000.0, r5.simulated().otherObligations());
    }

    // -------------------------------------------------------------
    // 6. Data Safety: Verify Immutability via Counters & State Inspection
    // -------------------------------------------------------------

    @Test
    @DisplayName("Data Safety: Repository save-call counters prove simulation does NOT save FinancialProfile or Loan")
    void testRepositorySaveCountersProvingSimulationDoesNotSaveProfileOrLoan() {
        assertEquals(0, profileSaveCount.get(), "Initial profile save count must be 0");
        assertEquals(0, loanSaveCount.get(), "Initial loan save count must be 0");
        assertEquals(0, twinSaveCount.get(), "Initial twin save count must be 0");
        assertEquals(0, simulationSaveCount.get(), "Initial simulation save count must be 0");

        var req = new Requests.SimulationRequest(
            ScenarioType.INCOME_CHANGE, -20.0, null, null, null, null, null, "Sim1", null
        );
        service.simulate(testCustomerId, req);

        // Assert strictly that neither profile nor loan repositories had save() invoked
        assertEquals(0, profileSaveCount.get(), "FinancialProfileRepository.save must NEVER be called by simulate()");
        assertEquals(0, loanSaveCount.get(), "LoanRepository.save must NEVER be called by simulate()");
        assertEquals(0, twinSaveCount.get(), "FinancialTwinRepository.save must NEVER be called by simulate()");
        assertEquals(1, simulationSaveCount.get(), "SimulationRepository.save must be called exactly once by simulate()");

        // Verify underlying records in stores are unmodified
        assertEquals(75000.0, profileStore.get(testCustomerId).getMonthlyIncome());
        assertEquals(32000.0, profileStore.get(testCustomerId).getMonthlyExpenses());
        assertEquals(22000.0, loanStore.get(testCustomerId).getEmi());
        assertEquals(20, loanStore.get(testCustomerId).getRemainingTenure());

        // Verify that saved simulation matches customer and baseline lineage
        Simulation saved = simulationStore.get(0);
        assertEquals(testCustomerId, saved.getCustomerId());
        assertEquals("TWIN-INITIAL-1", saved.getBaseTwinId());
        assertEquals(1, saved.getBaseTwinVersion());
    }
}
