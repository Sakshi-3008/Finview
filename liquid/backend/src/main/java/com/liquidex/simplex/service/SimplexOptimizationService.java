package com.liquidex.simplex.service;

import com.liquidex.dto.OptimizationResultDto;
import com.liquidex.dto.ScenarioDto;
import com.liquidex.model.ConstraintDocument;
import com.liquidex.repository.DecisionHistoryRepository;
import com.liquidex.service.ConstraintService;
import com.liquidex.service.DecisionHistoryService;
import com.liquidex.simplex.model.*;
import com.liquidex.simplex.solver.SimplexSolverEngine;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SimplexOptimizationService {

    private final SimplexSolverEngine solverEngine;
    private final FeasibleRegionGeometry geometry;
    private final ExplanationBuilder explanationBuilder;
    private final ConstraintService constraintService;
    private final DecisionHistoryService decisionHistoryService;

    public SimplexOptimizationService(SimplexSolverEngine solverEngine,
                                      FeasibleRegionGeometry geometry,
                                      ExplanationBuilder explanationBuilder,
                                      ConstraintService constraintService,
                                      DecisionHistoryService decisionHistoryService) {
        this.solverEngine = solverEngine;
        this.geometry = geometry;
        this.explanationBuilder = explanationBuilder;
        this.constraintService = constraintService;
        this.decisionHistoryService = decisionHistoryService;
    }

    public SimplexSolution solve(LpModel model) {
        if (model == null || model.getVariables().isEmpty()) {
            model = buildDefaultLpModel();
        }

        SimplexSolution solution = solverEngine.solve(model);

        // Compute Feasible Region Graph Geometry based on variable count (2D or 3D)
        if (model.getVariables().size() == 2) {
            GraphData2D graph2D = geometry.computeGraphData2D(model, solution);
            solution.setGraphData2D(graph2D);
        } else if (model.getVariables().size() == 3) {
            GraphData3D graph3D = geometry.computeGraphData3D(model, solution);
            solution.setGraphData3D(graph3D);
        }

        // Build deterministic mathematical explanations
        List<String> explanations = explanationBuilder.buildExplanations(model, solution);
        solution.setExplanations(explanations);

        // Record execution in decision history
        try {
            OptimizationResultDto optRecord = new OptimizationResultDto();
            optRecord.setMode("SIMPLEX_LP");
            optRecord.setTotalTransferCost(solution.getObjectiveValue());
            optRecord.setScenario(new ScenarioDto());
            decisionHistoryService.recordDecision(optRecord);
        } catch (Exception ignored) {}

        return solution;
    }

    public LpModel buildDefaultLpModel() {
        List<LpVariable> vars = Arrays.asList(
                new LpVariable("Cash", 6.00),
                new LpVariable("T-Bill", 6.85),
                new LpVariable("Repo", 6.52)
        );

        List<ConstraintDocument> crudDocs = constraintService.getAllConstraintDocuments();
        List<LpConstraint> constraints = new ArrayList<>();

        // Map live CRUD constraints where possible
        double totalLiquidityLimit = 1000.0;
        double minCashLimit = 200.0;
        double maxTBillLimit = 400.0;
        double maxRepoLimit = 400.0;

        for (ConstraintDocument doc : crudDocs) {
            if ("internalTransfer".equals(doc.getVariable())) {
                totalLiquidityLimit = doc.getLimit();
            } else if ("mumbaiLiquidity".equals(doc.getVariable())) {
                minCashLimit = doc.getLimit() / 10.0; // Scaled for demo model
            } else if ("tbillAllocation".equals(doc.getVariable())) {
                maxTBillLimit = doc.getLimit();
            }
        }

        // 1. Total Liquidity Limit: Cash + T-Bill + Repo <= 1000
        constraints.add(new LpConstraint("Total Liquidity Limit", Arrays.asList(1.0, 1.0, 1.0), "<=", totalLiquidityLimit));
        // 2. Minimum Cash Holding: Cash >= 200 (represented as -Cash <= -200)
        constraints.add(new LpConstraint("Minimum Cash Buffer", Arrays.asList(1.0, 0.0, 0.0), ">=", minCashLimit));
        // 3. Maximum T-Bill Limit: T-Bill <= 400
        constraints.add(new LpConstraint("Maximum T-Bill Limit", Arrays.asList(0.0, 1.0, 0.0), "<=", maxTBillLimit));
        // 4. Maximum Repo Limit: Repo <= 400
        constraints.add(new LpConstraint("Maximum Repo Limit", Arrays.asList(0.0, 0.0, 1.0), "<=", maxRepoLimit));

        return new LpModel("MAXIMIZE", vars, constraints);
    }
}
