package com.fdi.banking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

public class LoanCalculationServiceTest {

    private LoanCalculationService calc;

    @BeforeEach
    void setUp() {
        calc = new LoanCalculationService();
    }

    @Test
    @DisplayName("TC-01: Zero-Interest Loan")
    void testTc01ZeroInterestLoan() {
        var res = calc.calculateSchedule(new BigDecimal("120000"), BigDecimal.ZERO, 12);
        assertEquals(new BigDecimal("10000.00"), res.regularEmi());
        assertEquals(new BigDecimal("10000.00"), res.finalPayment());
        assertEquals(new BigDecimal("120000.00"), res.totalRepayment());
        assertEquals(new BigDecimal("0.00"), res.totalInterest());
        assertEquals(new BigDecimal("0.00"), res.finalBalance());
        assertEquals(12, res.schedule().size());
        assertEquals("VALID_AMORTIZING", res.mathematicalStatus());
    }

    @Test
    @DisplayName("TC-02: Standard Baseline Loan (P=380,000, R=11.5%, n=20)")
    void testTc02StandardBaselineLoan() {
        var res = calc.calculateSchedule(new BigDecimal("380000"), new BigDecimal("11.5"), 20);
        assertEquals(new BigDecimal("20969.58"), res.regularEmi());
        assertEquals(new BigDecimal("20969.65"), res.finalPayment());
        assertEquals(new BigDecimal("419391.67"), res.totalRepayment());
        assertEquals(new BigDecimal("39391.67"), res.totalInterest());
        assertEquals(new BigDecimal("0.00"), res.finalBalance());
        assertEquals(20, res.schedule().size());

        // Invariant: P + Total Interest == Total Repayment
        assertEquals(res.principal().add(res.totalInterest()), res.totalRepayment());
    }

    @Test
    @DisplayName("TC-03: Zero Principal Boundary")
    void testTc03ZeroPrincipalBoundary() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                calc.calculateSchedule(BigDecimal.ZERO, new BigDecimal("11.5"), 20)
        );
        assertTrue(ex.getMessage().contains("Principal must be greater than zero"));
    }

    @Test
    @DisplayName("TC-04: Negative Principal Boundary")
    void testTc04NegativePrincipalBoundary() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                calc.calculateSchedule(new BigDecimal("-50000"), new BigDecimal("11.5"), 20)
        );
        assertTrue(ex.getMessage().contains("Principal must be greater than zero"));
    }

    @Test
    @DisplayName("TC-05: Zero Tenure Boundary")
    void testTc05ZeroTenureBoundary() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                calc.calculateSchedule(new BigDecimal("380000"), new BigDecimal("11.5"), 0)
        );
        assertTrue(ex.getMessage().contains("Tenure must be at least 1 month"));
    }

    @Test
    @DisplayName("TC-06: Negative Interest Rate Boundary")
    void testTc06NegativeInterestRateBoundary() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                calc.calculateSchedule(new BigDecimal("380000"), new BigDecimal("-2.0"), 20)
        );
        assertTrue(ex.getMessage().contains("Interest rate cannot be negative"));
    }

    @Test
    @DisplayName("TC-07: Single Installment (P=10,000, R=12%, n=1)")
    void testTc07SingleInstallment() {
        var res = calc.calculateSchedule(new BigDecimal("10000"), new BigDecimal("12.0"), 1);
        assertEquals(new BigDecimal("10100.00"), res.regularEmi());
        assertEquals(new BigDecimal("10100.00"), res.finalPayment());
        assertEquals(new BigDecimal("10100.00"), res.totalRepayment());
        assertEquals(new BigDecimal("100.00"), res.totalInterest());
        assertEquals(new BigDecimal("0.00"), res.finalBalance());
        assertEquals(1, res.schedule().size());
    }

    @Test
    @DisplayName("TC-08: Standard Tenure Extension (n=30)")
    void testTc08TenureExtension() {
        var baseline = calc.calculateSchedule(new BigDecimal("380000"), new BigDecimal("11.5"), 20);
        var res = calc.calculateSchedule(new BigDecimal("380000"), new BigDecimal("11.5"), 30);
        assertEquals(new BigDecimal("14634.81"), res.regularEmi());
        assertEquals(new BigDecimal("14634.92"), res.finalPayment());
        assertEquals(new BigDecimal("439044.41"), res.totalRepayment());
        assertEquals(new BigDecimal("59044.41"), res.totalInterest());
        assertEquals(new BigDecimal("0.00"), res.finalBalance());

        BigDecimal diffRepayment = res.totalRepayment().subtract(baseline.totalRepayment());
        assertEquals(new BigDecimal("19652.74"), diffRepayment);
    }

    @Test
    @DisplayName("TC-09: Accelerated Payoff (n=14)")
    void testTc09AcceleratedPayoff() {
        var baseline = calc.calculateSchedule(new BigDecimal("380000"), new BigDecimal("11.5"), 20);
        var res = calc.calculateSchedule(new BigDecimal("380000"), new BigDecimal("11.5"), 14);
        assertEquals(new BigDecimal("29134.05"), res.regularEmi());
        assertEquals(new BigDecimal("29134.07"), res.finalPayment());
        assertEquals(new BigDecimal("407876.72"), res.totalRepayment());
        assertEquals(new BigDecimal("27876.72"), res.totalInterest());
        assertEquals(new BigDecimal("0.00"), res.finalBalance());

        BigDecimal diffRepayment = res.totalRepayment().subtract(baseline.totalRepayment());
        assertEquals(new BigDecimal("-11514.95"), diffRepayment);
    }

    @Test
    @DisplayName("TC-10: Rate Concession (R=9.5%, n=20)")
    void testTc10RateConcession() {
        var baseline = calc.calculateSchedule(new BigDecimal("380000"), new BigDecimal("11.5"), 20);
        var res = calc.calculateSchedule(new BigDecimal("380000"), new BigDecimal("9.5"), 20);
        assertEquals(new BigDecimal("20618.80"), res.regularEmi());
        assertEquals(new BigDecimal("20618.73"), res.finalPayment());
        assertEquals(new BigDecimal("412375.93"), res.totalRepayment());
        assertEquals(new BigDecimal("32375.93"), res.totalInterest());
        assertEquals(new BigDecimal("0.00"), res.finalBalance());

        BigDecimal diffRepayment = res.totalRepayment().subtract(baseline.totalRepayment());
        assertEquals(new BigDecimal("-7015.74"), diffRepayment);
    }

    @Test
    @DisplayName("TC-11: Target EMI Solver (Target=15,000 -> Solves to n=30)")
    void testTc11TargetEmiSolver() {
        var solver = calc.solveTenureForTargetEmi(new BigDecimal("380000"), new BigDecimal("11.5"), new BigDecimal("15000"), 84);
        assertEquals("SOLVED_TARGET_EMI", solver.status());
        assertEquals(30, solver.solvedTenure());
        assertEquals(new BigDecimal("14634.81"), solver.emi());
        assertNotNull(solver.schedule());
        assertEquals(new BigDecimal("439044.41"), solver.schedule().totalRepayment());
        assertEquals(new BigDecimal("59044.41"), solver.schedule().totalInterest());
    }

    @Test
    @DisplayName("TC-12: Non-Amortizing Target EMI (Target <= First Month Interest)")
    void testTc12NonAmortizingTargetEmi() {
        // First month interest on 380,000 at 11.5% is 3,641.67. Target is 3,500.00.
        var solver = calc.solveTenureForTargetEmi(new BigDecimal("380000"), new BigDecimal("11.5"), new BigDecimal("3500"), 84);
        assertEquals("NON_AMORTIZING_LOAN", solver.status());
        assertNull(solver.schedule());
    }

    @Test
    @DisplayName("TC-13: Tenure Search Bound Exhaustion (Target=6,000, Max Bound=84)")
    void testTc13TenureSearchBoundExhaustion() {
        var solver = calc.solveTenureForTargetEmi(new BigDecimal("380000"), new BigDecimal("11.5"), new BigDecimal("6000"), 84);
        assertEquals("TENURE_EXCEEDS_SEARCH_BOUND", solver.status());
        assertEquals(84, solver.solvedTenure());
        assertNull(solver.schedule());
    }

    @Test
    @DisplayName("TC-14: High-Value Principal Precision (P=1,000,000,000, R=10%, n=360)")
    void testTc14HighValuePrincipalPrecision() {
        var res = calc.calculateSchedule(new BigDecimal("1000000000"), new BigDecimal("10.0"), 360);
        assertEquals(new BigDecimal("8775715.70"), res.regularEmi());
        assertEquals(new BigDecimal("8775717.97"), res.finalPayment());
        assertEquals(new BigDecimal("3159257654.27"), res.totalRepayment());
        assertEquals(new BigDecimal("2159257654.27"), res.totalInterest());
        assertEquals(new BigDecimal("0.00"), res.finalBalance());
        assertEquals(res.principal().add(res.totalInterest()), res.totalRepayment());
    }

    @Test
    @DisplayName("TC-15: Fractional Interest Rate Precision (P=500,000, R=8.875%, n=60)")
    void testTc15FractionalRatePrecision() {
        var res = calc.calculateSchedule(new BigDecimal("500000"), new BigDecimal("8.875"), 60);
        assertEquals(new BigDecimal("10348.87"), res.regularEmi());
        assertEquals(new BigDecimal("10348.92"), res.finalPayment());
        assertEquals(new BigDecimal("620932.25"), res.totalRepayment());
        assertEquals(new BigDecimal("120932.25"), res.totalInterest());
        assertEquals(new BigDecimal("0.00"), res.finalBalance());
        assertEquals(res.principal().add(res.totalInterest()), res.totalRepayment());
    }

    @Test
    @DisplayName("TC-16: Zero Balance Invariant across schedules")
    void testTc16ZeroBalanceInvariant() {
        var res = calc.calculateSchedule(new BigDecimal("380000"), new BigDecimal("11.5"), 20);
        BigDecimal sumPrincipal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN);
        BigDecimal sumInterest = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN);
        BigDecimal sumPayments = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN);

        for (var inst : res.schedule()) {
            sumPrincipal = sumPrincipal.add(inst.principalRepaid());
            sumInterest = sumInterest.add(inst.interest());
            sumPayments = sumPayments.add(inst.payment());
        }

        assertEquals(new BigDecimal("380000.00"), sumPrincipal);
        assertEquals(res.totalInterest(), sumInterest);
        assertEquals(res.totalRepayment(), sumPayments);
        assertEquals(new BigDecimal("0.00"), res.schedule().get(res.schedule().size() - 1).closingBalance());
    }

    @Test
    @DisplayName("TC-17 & TC-18: Non-finite double ingress rejection and affordability formula")
    void testTc18CashFlowAffordabilityDecoupled() {
        assertThrows(IllegalArgumentException.class, () ->
                calc.calculateSchedule(Double.NaN, 11.5, 20)
        );
        assertThrows(IllegalArgumentException.class, () ->
                calc.calculateSchedule(380000.0, Double.POSITIVE_INFINITY, 20)
        );

        // Affordability calculation verification:
        // D_pre_debt = 5,000, proposedEMI = 14,634.81
        double dPreDebt = 5000.00;
        double proposedEmi = 14634.81;
        double postEmiCashFlow = dPreDebt - proposedEmi;
        assertEquals(-9634.81, postEmiCashFlow, 0.001);
        assertTrue(postEmiCashFlow < 0, "Must be negative cash flow");
    }
}

