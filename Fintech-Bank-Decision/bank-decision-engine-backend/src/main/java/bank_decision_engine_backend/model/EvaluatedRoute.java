package bank_decision_engine_backend.model;

public record EvaluatedRoute(
        PaymentRoute route,
        FeasibilityResult feasibility,
        CostBreakdown costBreakdown,
        boolean selected,
        int greedyRank
) {
}
