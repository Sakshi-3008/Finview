package bank_decision_engine_backend;

import bank_decision_engine_backend.model.EvaluatedRoute;
import bank_decision_engine_backend.model.OptimizationResponse;
import bank_decision_engine_backend.model.PaymentRequest;
import bank_decision_engine_backend.model.PaymentRoute;
import bank_decision_engine_backend.service.CostCalculationService;
import bank_decision_engine_backend.service.CrossBorderPaymentService;
import bank_decision_engine_backend.service.GreedyOptimizationService;
import bank_decision_engine_backend.service.RouteFeasibilityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GreedyOptimizationServiceTest {

    private CrossBorderPaymentService paymentService;

    @BeforeEach
    void setUp() {
        RouteFeasibilityService feasibilityService = new RouteFeasibilityService();
        CostCalculationService costService = new CostCalculationService();
        GreedyOptimizationService greedyService = new GreedyOptimizationService(feasibilityService, costService);
        paymentService = new CrossBorderPaymentService(greedyService);
    }

    @Test
    void testStandardScenarioSelectsRouteB() {
        // Default scenario: $500,000, 24h deadline, High priority
        PaymentRequest request = new PaymentRequest(
                "Indian Bank",
                "US Bank",
                "India",
                "USA",
                "INR",
                "USD",
                new BigDecimal("500000"),
                24,
                "HIGH",
                null
        );

        OptimizationResponse response = paymentService.optimize(request);

        assertNotNull(response);
        assertEquals("GREEDY", response.algorithm());
        assertNotNull(response.selectedRoute(), "Route B should be selected");
        assertEquals("B", response.selectedRoute().route().routeId());
        assertEquals("Correspondent Bank B", response.selectedRoute().route().routeName());

        // Feasible should contain only B
        assertEquals(1, response.feasibleRoutes().size());
        assertEquals("B", response.feasibleRoutes().get(0).route().routeId());

        // Infeasible should contain A (36h > 24h) and C (capacity $400k < $500k)
        assertEquals(2, response.infeasibleRoutes().size());
        assertTrue(response.explanation().contains("Route B"));
        assertTrue(response.explanation().contains("Correspondent Bank B"));
    }

    @Test
    void testDynamicSelectionWhenRouteBFeeSpikes() {
        // If deadline is 48h (making Route A feasible), and Route B's fee is $4,000 instead of $1,500
        List<PaymentRoute> routes = new ArrayList<>(paymentService.getDefaultRoutes());
        // Modify Route B to have a higher transaction fee ($4,000)
        PaymentRoute originalB = routes.get(1);
        PaymentRoute expensiveB = new PaymentRoute(
                originalB.routeId(),
                originalB.routeName(),
                originalB.sourceBank(),
                originalB.destinationBank(),
                originalB.intermediaryBanks(),
                originalB.routePath(),
                originalB.sourceCurrency(),
                originalB.destinationCurrency(),
                originalB.fxRate(),
                new BigDecimal("4000"), // spiked fee
                originalB.intermediaryFee(),
                originalB.estimatedSettlementTime(),
                originalB.routeCapacity(),
                originalB.available(),
                originalB.operationalRisk(),
                originalB.operationalStatus()
        );
        routes.set(1, expensiveB);

        PaymentRequest request = new PaymentRequest(
                "Indian Bank",
                "US Bank",
                "India",
                "USA",
                "INR",
                "USD",
                new BigDecimal("500000"),
                48, // deadline allows Route A (36h)
                "HIGH",
                routes
        );

        OptimizationResponse response = paymentService.optimize(request);

        assertNotNull(response);
        assertNotNull(response.selectedRoute());
        // With Route B fee spiked to $4,000, Route A is now the cheaper feasible route!
        assertEquals("A", response.selectedRoute().route().routeId());
        assertEquals("Correspondent Bank A", response.selectedRoute().route().routeName());
    }

    @Test
    void testNoFeasibleRouteWhenConstraintsAreTooStrict() {
        // Amount $500,000, deadline 6 hours -> all routes infeasible
        PaymentRequest request = new PaymentRequest(
                "Indian Bank",
                "US Bank",
                "India",
                "USA",
                "INR",
                "USD",
                new BigDecimal("500000"),
                6,
                "HIGH",
                null
        );

        OptimizationResponse response = paymentService.optimize(request);

        assertNotNull(response);
        assertNull(response.selectedRoute(), "No route should be selected when all are infeasible");
        assertEquals(0, response.feasibleRoutes().size());
        assertEquals(3, response.infeasibleRoutes().size());
        assertTrue(response.explanation().contains("No feasible cross-border payment route"));
    }
}
