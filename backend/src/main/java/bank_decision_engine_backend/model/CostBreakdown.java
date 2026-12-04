package bank_decision_engine_backend.model;

import java.math.BigDecimal;

public record CostBreakdown(
        BigDecimal transactionFee,
        BigDecimal intermediaryFee,
        BigDecimal referenceFxRate,
        BigDecimal routeFxRate,
        BigDecimal fxDifference,
        BigDecimal fxConversionCost,
        BigDecimal operationalRiskPenalty,
        BigDecimal settlementDelayPenalty,
        BigDecimal effectiveCost
) {
}
