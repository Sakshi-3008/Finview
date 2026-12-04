package bank_decision_engine_backend.model;

public record FeasibilityResult(
        boolean feasible,
        String reason,
        boolean availabilityCheck,
        boolean capacityCheck,
        boolean deadlineCheck,
        boolean operationalStatusCheck
) {
}
