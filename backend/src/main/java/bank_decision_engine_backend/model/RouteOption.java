package bank_decision_engine_backend.model;

import java.math.BigDecimal;

public record RouteOption(

        String route,

        String bank,

        String correspondent,

        BigDecimal fxRate,

        BigDecimal fee,

        String feeCurrency,

        String settlement,

        String risk,

        BigDecimal score,

        boolean recommended

) {
}