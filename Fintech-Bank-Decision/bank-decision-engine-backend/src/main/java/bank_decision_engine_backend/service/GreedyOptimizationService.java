package bank_decision_engine_backend.service;

import org.springframework.stereotype.Service;

import bank_decision_engine_backend.model.CostBreakdown;
import bank_decision_engine_backend.model.EvaluatedRoute;
import bank_decision_engine_backend.model.FeasibilityResult;
import bank_decision_engine_backend.model.OptimizationResponse;
import bank_decision_engine_backend.model.PaymentRequest;
import bank_decision_engine_backend.model.PaymentRoute;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class GreedyOptimizationService implements OptimizationService {

    private final RouteFeasibilityService feasibilityService;
    private final CostCalculationService costService;

    public GreedyOptimizationService(
            RouteFeasibilityService feasibilityService,
            CostCalculationService costService
    ) {
        this.feasibilityService = feasibilityService;
        this.costService = costService;
    }

    /**
     * Executes pure Greedy Route Optimization:
     * 1. Evaluates mandatory constraints for all candidate routes.
     * 2. Eliminates infeasible routes.
     * 3. Calculates detailed effective cost for all routes.
     * 4. Sorts feasible routes by effective cost ascending.
     * 5. Greedily selects the lowest-cost feasible candidate.
     * 6. Produces explainable recommendation and simulation steps.
     */
    public OptimizationResponse optimize(PaymentRequest request, List<PaymentRoute> candidateRoutes) {
        List<EvaluatedRoute> evaluatedRoutes = new ArrayList<>();
        List<EvaluatedRoute> feasibleRoutes = new ArrayList<>();
        List<EvaluatedRoute> infeasibleRoutes = new ArrayList<>();

        for (PaymentRoute route : candidateRoutes) {
            FeasibilityResult feasibility = feasibilityService.evaluateFeasibility(route, request);
            CostBreakdown costBreakdown = costService.calculateCost(route, request);

            EvaluatedRoute evaluated = new EvaluatedRoute(
                    route,
                    feasibility,
                    costBreakdown,
                    false,
                    -1
            );

            evaluatedRoutes.add(evaluated);
            if (feasibility.feasible()) {
                feasibleRoutes.add(evaluated);
            } else {
                infeasibleRoutes.add(evaluated);
            }
        }

        // Sort feasible routes by effective cost ascending (Greedy strategy)
        feasibleRoutes.sort(Comparator.comparing(r -> r.costBreakdown().effectiveCost()));

        EvaluatedRoute selectedRoute = null;
        List<EvaluatedRoute> finalAllRoutes = new ArrayList<>();

        if (!feasibleRoutes.isEmpty()) {
            // Assign greedy ranks
            for (int i = 0; i < feasibleRoutes.size(); i++) {
                EvaluatedRoute r = feasibleRoutes.get(i);
                boolean isSelected = (i == 0); // Best greedy choice
                EvaluatedRoute updated = new EvaluatedRoute(
                        r.route(),
                        r.feasibility(),
                        r.costBreakdown(),
                        isSelected,
                        i + 1
                );
                feasibleRoutes.set(i, updated);
                if (isSelected) {
                    selectedRoute = updated;
                }
            }
        }

        // Reconstruct unified allRoutes list preserving original order with updated selection
        for (EvaluatedRoute original : evaluatedRoutes) {
            if (selectedRoute != null && original.route().routeId().equals(selectedRoute.route().routeId())) {
                finalAllRoutes.add(selectedRoute);
            } else {
                // Find if it was in feasible
                EvaluatedRoute matched = feasibleRoutes.stream()
                        .filter(f -> f.route().routeId().equals(original.route().routeId()))
                        .findFirst()
                        .orElse(original);
                finalAllRoutes.add(matched);
            }
        }

        // Generate explainability narrative
        String explanation = generateExplanation(selectedRoute, feasibleRoutes, infeasibleRoutes, request);

        // Simulation pipeline steps
        List<String> simulationSteps = List.of(
                "Source Bank (" + request.sourceBank() + ") initialized transfer of $" + formatNumber(request.amount()),
                "Loaded " + candidateRoutes.size() + " cross-border correspondent settlement routes",
                "Evaluated operational status and network availability constraints",
                "Verified route capacities against requested payment volume",
                "Evaluated settlement deadlines (limit: " + request.settlementDeadlineHours() + "h)",
                "Eliminated " + infeasibleRoutes.size() + " infeasible route(s) failing mandatory constraints",
                "Calculated dynamic FX impact relative to reference rate " + CostCalculationService.REFERENCE_FX_RATE + " INR/USD",
                "Computed total effective cost including risk and delay penalties",
                "Sorted feasible route candidates by effective cost ascending",
                selectedRoute != null
                        ? "Greedy selection identified optimal route: " + selectedRoute.route().routeName() + " at $" + selectedRoute.costBreakdown().effectiveCost()
                        : "Greedy algorithm determined no candidates satisfy all constraints",
                "Simulated bank-to-bank settlement to " + request.destinationBank()
        );

        BigDecimal effectiveCost = selectedRoute != null ? selectedRoute.costBreakdown().effectiveCost() : BigDecimal.ZERO;
        BigDecimal fxCost = selectedRoute != null ? selectedRoute.costBreakdown().fxConversionCost() : BigDecimal.ZERO;
        Integer settlementTime = selectedRoute != null ? selectedRoute.route().estimatedSettlementTime() : 0;

        return new OptimizationResponse(
                "GREEDY",
                selectedRoute,
                finalAllRoutes,
                feasibleRoutes,
                infeasibleRoutes,
                effectiveCost,
                fxCost,
                settlementTime,
                explanation,
                CostCalculationService.REFERENCE_FX_RATE,
                request,
                simulationSteps
        );
    }

    private String generateExplanation(
            EvaluatedRoute selected,
            List<EvaluatedRoute> feasible,
            List<EvaluatedRoute> infeasible,
            PaymentRequest request
    ) {
        if (selected == null) {
            return "No feasible cross-border payment route satisfies the current criteria.";
        }

        if (feasible.size() > 1) {
            return String.format("Recommended route: %s. Lowest estimated cost ($%,.2f) among the %d feasible routes.",
                    selected.route().routeName(),
                    selected.costBreakdown().effectiveCost(),
                    feasible.size());
        } else if (feasible.size() == 1) {
            return String.format("Recommended route: %s. Sole feasible candidate satisfying all corridor constraints.",
                    selected.route().routeName());
        } else {
            return String.format("Recommended route: %s.", selected.route().routeName());
        }
    }

    private String formatNumber(BigDecimal amount) {
        return amount != null ? String.format("%,d", amount.longValue()) : "0";
    }
}
