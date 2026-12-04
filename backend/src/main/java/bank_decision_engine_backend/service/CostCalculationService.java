package bank_decision_engine_backend.service;

import org.springframework.stereotype.Service;

import bank_decision_engine_backend.model.CostBreakdown;
import bank_decision_engine_backend.model.PaymentRequest;
import bank_decision_engine_backend.model.PaymentRoute;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CostCalculationService {

    public static final BigDecimal REFERENCE_FX_RATE = new BigDecimal("83.00");

    /**
     * Calculates the transparent effective cost breakdown for a route:
     * Effective Cost = Transaction Fee + Intermediary Fee + FX Conversion Cost + Risk Penalty + Delay Penalty
     */
    public CostBreakdown calculateCost(PaymentRoute route, PaymentRequest request) {
        BigDecimal transactionFee = route.transactionFee() != null ? route.transactionFee() : BigDecimal.ZERO;
        BigDecimal intermediaryFee = route.intermediaryFee() != null ? route.intermediaryFee() : BigDecimal.ZERO;

        BigDecimal routeFxRate = route.fxRate() != null ? route.fxRate() : REFERENCE_FX_RATE;
        BigDecimal fxDifference = routeFxRate.subtract(REFERENCE_FX_RATE);

        BigDecimal fxConversionCost = BigDecimal.ZERO;
        if (fxDifference.compareTo(BigDecimal.ZERO) > 0 && request.amount() != null) {
            // Dynamic FX impact: (RouteRate - RefRate) / RefRate * Amount
            fxConversionCost = request.amount()
                    .multiply(fxDifference)
                    .divide(REFERENCE_FX_RATE, 2, RoundingMode.HALF_UP);
        }

        // Operational Risk Penalty
        BigDecimal operationalRiskPenalty = calculateRiskPenalty(route.operationalRisk());

        // Settlement Delay Penalty based on priority and settlement hours
        BigDecimal settlementDelayPenalty = calculateDelayPenalty(
                route.estimatedSettlementTime(),
                request.priority()
        );

        BigDecimal effectiveCost = transactionFee
                .add(intermediaryFee)
                .add(fxConversionCost)
                .add(operationalRiskPenalty)
                .add(settlementDelayPenalty)
                .setScale(2, RoundingMode.HALF_UP);

        return new CostBreakdown(
                transactionFee.setScale(2, RoundingMode.HALF_UP),
                intermediaryFee.setScale(2, RoundingMode.HALF_UP),
                REFERENCE_FX_RATE.setScale(2, RoundingMode.HALF_UP),
                routeFxRate.setScale(2, RoundingMode.HALF_UP),
                fxDifference.setScale(2, RoundingMode.HALF_UP),
                fxConversionCost.setScale(2, RoundingMode.HALF_UP),
                operationalRiskPenalty.setScale(2, RoundingMode.HALF_UP),
                settlementDelayPenalty.setScale(2, RoundingMode.HALF_UP),
                effectiveCost
        );
    }

    private BigDecimal calculateRiskPenalty(String riskLevel) {
        if (riskLevel == null) {
            return new BigDecimal("250.00");
        }
        return switch (riskLevel.trim().toUpperCase()) {
            case "LOW" -> new BigDecimal("150.00");
            case "MEDIUM" -> new BigDecimal("450.00");
            case "HIGH" -> new BigDecimal("900.00");
            default -> new BigDecimal("250.00");
        };
    }

    private BigDecimal calculateDelayPenalty(int settlementHours, String priority) {
        BigDecimal baseHourlyCost = new BigDecimal("25.00");
        BigDecimal multiplier = new BigDecimal("1.0");

        if (priority != null) {
            switch (priority.trim().toUpperCase()) {
                case "HIGH" -> multiplier = new BigDecimal("1.5"); // $37.50/hr
                case "LOW" -> multiplier = new BigDecimal("0.5");  // $12.50/hr
                default -> multiplier = new BigDecimal("1.0");     // $25.00/hr
            }
        }

        return BigDecimal.valueOf(settlementHours)
                .multiply(baseHourlyCost)
                .multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
