package com.liquidex.simplex;

import com.liquidex.simplex.model.*;
import com.liquidex.simplex.solver.SimplexSolverEngine;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SimplexSolverEngineTest {

    private final SimplexSolverEngine engine = new SimplexSolverEngine();

    @Test
    public void testTwoVariableMaximization() {
        // Maximize: 6x1 + 6.85x2
        // Subject to:
        // x1 + x2 <= 1000
        // x2 <= 400
        List<LpVariable> vars = Arrays.asList(
                new LpVariable("x1", 6.00),
                new LpVariable("x2", 6.85)
        );

        List<LpConstraint> constraints = Arrays.asList(
                new LpConstraint("Total Limit", Arrays.asList(1.0, 1.0), "<=", 1000.0),
                new LpConstraint("TBill Limit", Arrays.asList(0.0, 1.0), "<=", 400.0)
        );

        LpModel model = new LpModel("MAXIMIZE", vars, constraints);
        SimplexSolution sol = engine.solve(model);

        assertEquals("OPTIMAL", sol.getStatus());
        assertTrue(sol.getTotalIterations() > 0);
        assertEquals(6340.0, sol.getObjectiveValue(), 1.0); // 6*600 + 6.85*400 = 3600 + 2740 = 6340
        assertEquals(600.0, sol.getVariableAllocations().get("x1"), 1.0);
        assertEquals(400.0, sol.getVariableAllocations().get("x2"), 1.0);
    }

    @Test
    public void testThreeVariableTreasuryAllocation() {
        // Maximize: 6 Cash + 6.85 TBill + 6.52 Repo
        // Subject to:
        // Cash + TBill + Repo <= 1000
        // Cash <= 500
        // TBill <= 400
        // Repo <= 400
        List<LpVariable> vars = Arrays.asList(
                new LpVariable("Cash", 6.00),
                new LpVariable("TBill", 6.85),
                new LpVariable("Repo", 6.52)
        );

        List<LpConstraint> constraints = Arrays.asList(
                new LpConstraint("Total Liquidity", Arrays.asList(1.0, 1.0, 1.0), "<=", 1000.0),
                new LpConstraint("Cash Limit", Arrays.asList(1.0, 0.0, 0.0), "<=", 500.0),
                new LpConstraint("TBill Limit", Arrays.asList(0.0, 1.0, 0.0), "<=", 400.0),
                new LpConstraint("Repo Limit", Arrays.asList(0.0, 0.0, 1.0), "<=", 400.0)
        );

        LpModel model = new LpModel("MAXIMIZE", vars, constraints);
        SimplexSolution sol = engine.solve(model);

        assertEquals("OPTIMAL", sol.getStatus());
        assertTrue(sol.getObjectiveValue() > 0);
        assertEquals(400.0, sol.getVariableAllocations().get("TBill"), 1.0);
        assertEquals(400.0, sol.getVariableAllocations().get("Repo"), 1.0);
        assertEquals(200.0, sol.getVariableAllocations().get("Cash"), 1.0);
    }
}
