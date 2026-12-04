package com.liquidex.simplex.service;

import com.liquidex.simplex.model.LpConstraint;
import com.liquidex.simplex.model.LpModel;
import com.liquidex.simplex.model.LpVariable;
import com.liquidex.simplex.model.SimplexSolution;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ExplanationBuilder {

    public List<String> buildExplanations(LpModel model, SimplexSolution solution) {
        List<String> explanations = new ArrayList<>();

        if (!"OPTIMAL".equalsIgnoreCase(solution.getStatus())) {
            explanations.add("Optimization terminated with status: " + solution.getStatus() + ". No optimal solution could be established.");
            return explanations;
        }

        Map<String, Double> allocations = solution.getVariableAllocations();

        // 1. Variable allocation explanations
        for (LpVariable var : model.getVariables()) {
            double alloc = allocations.getOrDefault(var.getName(), 0.0);
            if (alloc > 0) {
                explanations.add(String.format("₹%.2f Cr allocated to %s (Expected Return Coefficient: %.2f%%).",
                        alloc, var.getName(), var.getObjectiveCoefficient()));
            } else {
                explanations.add(String.format("%s received ₹0.00 Cr as higher-yielding feasible assets were prioritized by the objective function.",
                        var.getName()));
            }
        }

        // 2. Binding constraint explanations
        for (SimplexSolution.ConstraintUtilization cu : solution.getConstraintUtilizations()) {
            if (cu.isBinding()) {
                explanations.add(String.format("'%s' is a BINDING constraint (100%% utilized at ₹%.2f Cr). It directly limits further objective expansion.",
                        cu.getName(), cu.getLimit()));
            } else {
                explanations.add(String.format("'%s' is NON-BINDING with ₹%.2f Cr of unused capacity (Slack).",
                        cu.getName(), cu.getSlack()));
            }
        }

        // 3. Iteration summary explanation
        explanations.add(String.format("The Simplex solver reached optimality in %d iterations, achieving an optimal return of ₹%.2f Cr.",
                solution.getTotalIterations(), solution.getObjectiveValue()));

        return explanations;
    }
}
