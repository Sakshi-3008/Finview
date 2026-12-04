package bank_decision_engine_backend.model;

import java.math.BigDecimal;

public record SettlementOption(

        String settlement,

        String description,

        BigDecimal fee,

        String feeCurrency,

        int estimatedDays

) {
}