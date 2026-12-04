package com.fdi.banking.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class LoanCalculationService {

    public static final MathContext MC = MathContext.DECIMAL128;
    public static final int STANDARD_SCALE = 2;
    public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_EVEN;
    public static final BigDecimal DIVISOR_1200 = new BigDecimal("1200");
    public static final int DEFAULT_OPERATIONAL_SEARCH_BOUND = 84;

    public record Installment(
            int month,
            BigDecimal openingBalance,
            BigDecimal interest,
            BigDecimal principalRepaid,
            BigDecimal payment,
            BigDecimal closingBalance
    ) {}

    public record AmortizationResult(
            BigDecimal principal,
            BigDecimal annualRate,
            int tenure,
            BigDecimal regularEmi,
            BigDecimal finalPayment,
            BigDecimal totalRepayment,
            BigDecimal totalInterest,
            BigDecimal finalBalance,
            List<Installment> schedule,
            String mathematicalStatus
    ) {}

    public record TenureSolverResult(
            int solvedTenure,
            BigDecimal emi,
            AmortizationResult schedule,
            String status
    ) {}

    public static BigDecimal toSafeBigDecimal(Double val, String fieldName) {
        if (val == null) {
            throw new IllegalArgumentException(fieldName + " cannot be null");
        }
        if (Double.isNaN(val) || Double.isInfinite(val)) {
            throw new IllegalArgumentException(fieldName + " must be a finite numeric value");
        }
        return BigDecimal.valueOf(val);
    }

    public AmortizationResult calculateSchedule(double principal, double annualRate, int tenure) {
        return calculateSchedule(
                toSafeBigDecimal(principal, "Principal"),
                toSafeBigDecimal(annualRate, "Annual interest rate"),
                tenure
        );
    }

    public AmortizationResult calculateSchedule(BigDecimal principal, BigDecimal annualRate, int tenure) {
        validateInputs(principal, annualRate, tenure);

        BigDecimal r = annualRate.divide(DIVISOR_1200, MC);

        BigDecimal regularEmi;
        if (annualRate.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal unroundedEmi = principal.divide(BigDecimal.valueOf(tenure), MC);
            regularEmi = unroundedEmi.setScale(STANDARD_SCALE, ROUNDING_MODE);
        } else {
            BigDecimal onePlusR = BigDecimal.ONE.add(r, MC);
            BigDecimal pow = onePlusR.pow(tenure, MC);
            BigDecimal numerator = r.multiply(pow, MC);
            BigDecimal denominator = pow.subtract(BigDecimal.ONE, MC);
            BigDecimal unroundedEmi = principal.multiply(numerator, MC).divide(denominator, MC);
            regularEmi = unroundedEmi.setScale(STANDARD_SCALE, ROUNDING_MODE);
        }

        BigDecimal balance = principal.setScale(STANDARD_SCALE, ROUNDING_MODE);
        BigDecimal totalInterest = BigDecimal.ZERO.setScale(STANDARD_SCALE, ROUNDING_MODE);
        BigDecimal totalRepayment = BigDecimal.ZERO.setScale(STANDARD_SCALE, ROUNDING_MODE);
        BigDecimal totalPrincipalRepaid = BigDecimal.ZERO.setScale(STANDARD_SCALE, ROUNDING_MODE);

        List<Installment> schedule = new ArrayList<>(tenure);

        for (int k = 1; k <= tenure; k++) {
            BigDecimal opening = balance;
            BigDecimal interest = opening.multiply(r, MC).setScale(STANDARD_SCALE, ROUNDING_MODE);
            BigDecimal payment;
            BigDecimal principalRepaid;

            if (k == tenure) {
                // Final installment adjustment to clear the remaining balance exactly
                principalRepaid = opening;
                payment = opening.add(interest).setScale(STANDARD_SCALE, ROUNDING_MODE);
                balance = BigDecimal.ZERO.setScale(STANDARD_SCALE, ROUNDING_MODE);
            } else {
                payment = regularEmi;
                principalRepaid = payment.subtract(interest);
                balance = opening.subtract(principalRepaid).setScale(STANDARD_SCALE, ROUNDING_MODE);
            }

            totalInterest = totalInterest.add(interest);
            totalRepayment = totalRepayment.add(payment);
            totalPrincipalRepaid = totalPrincipalRepaid.add(principalRepaid);

            schedule.add(new Installment(k, opening, interest, principalRepaid, payment, balance));
        }

        BigDecimal finalPayment = schedule.get(tenure - 1).payment();

        return new AmortizationResult(
                principal.setScale(STANDARD_SCALE, ROUNDING_MODE),
                annualRate,
                tenure,
                regularEmi,
                finalPayment,
                totalRepayment,
                totalInterest,
                balance,
                Collections.unmodifiableList(schedule),
                "VALID_AMORTIZING"
        );
    }

    public TenureSolverResult solveTenureForTargetEmi(double principal, double annualRate, double targetEmi, int maxSearchBound) {
        return solveTenureForTargetEmi(
                toSafeBigDecimal(principal, "Principal"),
                toSafeBigDecimal(annualRate, "Annual interest rate"),
                toSafeBigDecimal(targetEmi, "Target EMI"),
                maxSearchBound
        );
    }

    public TenureSolverResult solveTenureForTargetEmi(BigDecimal principal, BigDecimal annualRate, BigDecimal targetEmi, int maxSearchBound) {
        if (principal == null || principal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Principal must be greater than zero");
        }
        if (annualRate == null || annualRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative");
        }
        if (targetEmi == null || targetEmi.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Target EMI must be greater than zero");
        }
        if (maxSearchBound < 1) {
            maxSearchBound = DEFAULT_OPERATIONAL_SEARCH_BOUND;
        }

        BigDecimal r = annualRate.divide(DIVISOR_1200, MC);
        BigDecimal firstMonthInterest = principal.multiply(r, MC).setScale(STANDARD_SCALE, ROUNDING_MODE);

        // If target EMI is less than or equal to first month interest, the loan never amortizes
        if (targetEmi.compareTo(firstMonthInterest) <= 0) {
            return new TenureSolverResult(
                    0,
                    BigDecimal.ZERO.setScale(STANDARD_SCALE, ROUNDING_MODE),
                    null,
                    "NON_AMORTIZING_LOAN"
            );
        }

        for (int n = 1; n <= maxSearchBound; n++) {
            AmortizationResult trial = calculateSchedule(principal, annualRate, n);
            if (trial.regularEmi().compareTo(targetEmi) <= 0) {
                return new TenureSolverResult(
                        n,
                        trial.regularEmi(),
                        trial,
                        "SOLVED_TARGET_EMI"
                );
            }
        }

        return new TenureSolverResult(
                maxSearchBound,
                BigDecimal.ZERO.setScale(STANDARD_SCALE, ROUNDING_MODE),
                null,
                "TENURE_EXCEEDS_SEARCH_BOUND"
        );
    }

    private void validateInputs(BigDecimal principal, BigDecimal annualRate, int tenure) {
        if (principal == null || principal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Principal must be greater than zero");
        }
        if (tenure < 1) {
            throw new IllegalArgumentException("Tenure must be at least 1 month");
        }
        if (annualRate == null || annualRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative");
        }
    }
}

