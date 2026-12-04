package bank_decision_engine_backend.model;

import java.math.BigDecimal;

public record MarketResponse(

        BigDecimal exchangeRate,

        BigDecimal changePercent,

        String networkStatus,

        int availableRoutes,

        BigDecimal averageFee,

        String averageFeeCurrency

) {
}