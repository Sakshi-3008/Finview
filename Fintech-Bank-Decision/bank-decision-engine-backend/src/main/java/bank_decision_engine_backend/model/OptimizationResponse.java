package bank_decision_engine_backend.model;

import java.math.BigDecimal;
import java.util.List;

public record OptimizationResponse(
        String algorithm,
        EvaluatedRoute selectedRoute,
        List<EvaluatedRoute> routes,
        List<EvaluatedRoute> feasibleRoutes,
        List<EvaluatedRoute> infeasibleRoutes,
        BigDecimal effectiveCost,
        BigDecimal fxCost,
        Integer settlementTime,
        String explanation,
        BigDecimal referenceFxRate,
        PaymentRequest requestContext,
        List<String> simulationSteps
) {
    public List<EvaluatedRoute> routeAnalysis() {
        return routes;
    }

    // Compatibility helpers for legacy frontend components
    public String route() {
        return selectedRoute != null ? selectedRoute.route().routeName() : "No Feasible Route";
    }

    public String bank() {
        return selectedRoute != null ? selectedRoute.route().destinationBank() : "—";
    }

    public String correspondent() {
        if (selectedRoute != null && selectedRoute.route().intermediaryBanks() != null && !selectedRoute.route().intermediaryBanks().isEmpty()) {
            return String.join(" → ", selectedRoute.route().intermediaryBanks());
        }
        return "—";
    }

    public BigDecimal exchangeRate() {
        return selectedRoute != null ? selectedRoute.route().fxRate() : referenceFxRate;
    }

    public BigDecimal fee() {
        return selectedRoute != null ? selectedRoute.costBreakdown().effectiveCost() : BigDecimal.ZERO;
    }

    public String feeCurrency() {
        return "USD";
    }

    public BigDecimal recipientAmount() {
        if (selectedRoute != null && requestContext != null && requestContext.amount() != null) {
            return requestContext.amount();
        }
        return BigDecimal.ZERO;
    }

    public String recipientCurrency() {
        return requestContext != null ? requestContext.destinationCurrency() : "USD";
    }

    public String settlement() {
        return selectedRoute != null ? selectedRoute.route().estimatedSettlementTime() + " Hours" : "—";
    }

    public String risk() {
        return selectedRoute != null ? selectedRoute.route().operationalRisk() : "—";
    }

    public BigDecimal score() {
        // Descriptive quality score out of 100 for display if needed
        return selectedRoute != null ? BigDecimal.valueOf(95.0) : BigDecimal.ZERO;
    }
}