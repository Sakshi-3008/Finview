package bank_decision_engine_backend.service;

import org.springframework.stereotype.Service;

import bank_decision_engine_backend.model.FeasibilityResult;
import bank_decision_engine_backend.model.PaymentRequest;
import bank_decision_engine_backend.model.PaymentRoute;

import java.util.ArrayList;
import java.util.List;

@Service
public class RouteFeasibilityService {

    /**
     * Evaluates whether a route satisfies all mandatory constraints:
     * 1. Availability (route is active and online)
     * 2. Capacity (Payment Amount <= Route Capacity)
     * 3. Settlement Deadline (Settlement Time <= Required Deadline)
     * 4. Operational Status (Operational Status == OPERATIONAL)
     */
    public FeasibilityResult evaluateFeasibility(PaymentRoute route, PaymentRequest request) {
        boolean availabilityCheck = route.available();

        boolean capacityCheck = request.amount() != null 
                && route.routeCapacity() != null 
                && request.amount().compareTo(route.routeCapacity()) <= 0;

        boolean deadlineCheck = request.settlementDeadlineHours() != null 
                && route.estimatedSettlementTime() <= request.settlementDeadlineHours();

        boolean operationalStatusCheck = route.operationalStatus() != null 
                && "OPERATIONAL".equalsIgnoreCase(route.operationalStatus().trim());

        boolean feasible = availabilityCheck && capacityCheck && deadlineCheck && operationalStatusCheck;

        List<String> failureReasons = new ArrayList<>();
        if (!availabilityCheck) {
            failureReasons.add("Route is currently marked as unavailable.");
        }
        if (!capacityCheck) {
            failureReasons.add(String.format("Route capacity ($%,d) is below requested payment amount ($%,d).",
                    route.routeCapacity() != null ? route.routeCapacity().longValue() : 0L,
                    request.amount() != null ? request.amount().longValue() : 0L));
        }
        if (!deadlineCheck) {
            failureReasons.add(String.format("Settlement time (%d hours) exceeds required deadline (%d hours).",
                    route.estimatedSettlementTime(),
                    request.settlementDeadlineHours()));
        }
        if (!operationalStatusCheck) {
            failureReasons.add(String.format("Operational status is '%s' (required: OPERATIONAL).",
                    route.operationalStatus()));
        }

        String reason = feasible
                ? "All mandatory operational and settlement constraints satisfied."
                : String.join(" ", failureReasons);

        return new FeasibilityResult(
                feasible,
                reason,
                availabilityCheck,
                capacityCheck,
                deadlineCheck,
                operationalStatusCheck
        );
    }
}
