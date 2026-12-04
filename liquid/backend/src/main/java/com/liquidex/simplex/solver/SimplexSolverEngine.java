package com.liquidex.simplex.solver;

import com.liquidex.simplex.model.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Component
public class SimplexSolverEngine {

    private static final double EPSILON = 1e-7;
    private static final int MAX_ITERATIONS = 100;

    public SimplexSolution solve(LpModel model) {
        if (model == null || model.getVariables().isEmpty() || model.getConstraints().isEmpty()) {
            SimplexSolution emptySol = new SimplexSolution();
            emptySol.setStatus("INVALID_MODEL");
            emptySol.setExplanations(Collections.singletonList("Model requires at least 1 decision variable and 1 constraint."));
            return emptySol;
        }

        boolean isMinimize = "MINIMIZE".equalsIgnoreCase(model.getObjectiveType());
        List<LpVariable> originalVars = model.getVariables();
        List<LpConstraint> originalConstraints = model.getConstraints();

        int numVars = originalVars.size();
        int numConstraints = originalConstraints.size();

        // 1. Column headers
        List<String> headers = new ArrayList<>();
        for (LpVariable v : originalVars) {
            headers.add(v.getName());
        }
        for (int i = 0; i < numConstraints; i++) {
            headers.add("Slack_" + (i + 1));
        }
        headers.add("RHS");

        int totalColumns = numVars + numConstraints + 1;
        int totalRows = numConstraints + 1;

        double[][] tableau = new double[totalRows][totalColumns];
        List<String> basicVars = new ArrayList<>();

        // 2. Populate constraint rows
        for (int i = 0; i < numConstraints; i++) {
            LpConstraint c = originalConstraints.get(i);
            double rhsVal = c.getRhs();
            String op = c.getOperator() != null ? c.getOperator() : "<=";

            double multiplier = 1.0;
            if (">= ".equals(op.trim()) || ">=".equals(op.trim())) {
                multiplier = -1.0;
            }

            for (int j = 0; j < numVars; j++) {
                double coef = j < c.getCoefficients().size() ? c.getCoefficients().get(j) : 0.0;
                tableau[i][j] = coef * multiplier;
            }

            tableau[i][numVars + i] = 1.0;
            tableau[i][totalColumns - 1] = rhsVal * multiplier;
            basicVars.add("Slack_" + (i + 1));
        }

        // 3. Populate Objective Row
        for (int j = 0; j < numVars; j++) {
            double c = originalVars.get(j).getObjectiveCoefficient();
            if (isMinimize) {
                c = -c;
            }
            tableau[numConstraints][j] = -c;
        }

        List<SimplexIteration> iterationsList = new ArrayList<>();
        int iterCount = 0;
        String status = "OPTIMAL";

        // Initial Tableau Snapshot (Iteration 0)
        SimplexIteration initIter = captureIteration(iterCount, "None", "None", -1, -1, 0.0, headers, basicVars, tableau, "Initial Tableau (Basis: Slacks)");
        initIter.setRatioTests(Collections.emptyList());
        initIter.setRowOperations(Collections.singletonList("Initial tableau setup with slack variables in the basis."));
        initIter.setCurrentVariables(extractCurrentVariables(originalVars, basicVars, tableau, totalColumns));
        initIter.setCurrentObjectiveValue(round(isMinimize ? -tableau[numConstraints][totalColumns - 1] : tableau[numConstraints][totalColumns - 1]));
        iterationsList.add(initIter);

        // 4. Main Simplex Iteration Loop
        while (iterCount < MAX_ITERATIONS) {
            // Find entering variable
            int enteringCol = -1;
            double minObjCoeff = -EPSILON;

            for (int j = 0; j < totalColumns - 1; j++) {
                if (tableau[numConstraints][j] < minObjCoeff) {
                    minObjCoeff = tableau[numConstraints][j];
                    enteringCol = j;
                }
            }

            if (enteringCol == -1) {
                break; // Optimality reached!
            }

            // Minimum Ratio Test
            List<RatioTestDetail> ratioTests = new ArrayList<>();
            int leavingRow = -1;
            double minRatio = Double.MAX_VALUE;

            for (int i = 0; i < numConstraints; i++) {
                double coef = tableau[i][enteringCol];
                double rhsVal = tableau[i][totalColumns - 1];
                String cName = originalConstraints.get(i).getName();

                if (coef > EPSILON) {
                    double ratio = rhsVal / coef;
                    boolean isMin = false;
                    if (ratio >= 0 && ratio < minRatio) {
                        minRatio = ratio;
                        leavingRow = i;
                        isMin = true;
                    }
                    String expr = String.format("%.2f / %.2f = %.2f", rhsVal, coef, ratio);
                    ratioTests.add(new RatioTestDetail(cName, round(rhsVal), round(coef), round(ratio), true, isMin, expr));
                } else {
                    String expr = String.format("%.2f / %.2f = Invalid (coef <= 0)", rhsVal, coef);
                    ratioTests.add(new RatioTestDetail(cName, round(rhsVal), round(coef), Double.NaN, false, false, expr));
                }
            }

            // Update selected flag on selected ratio test
            if (leavingRow != -1) {
                final int selectedRowIndex = leavingRow;
                for (int i = 0; i < ratioTests.size(); i++) {
                    if (i == selectedRowIndex) {
                        ratioTests.get(i).setSelected(true);
                    } else {
                        ratioTests.get(i).setSelected(false);
                    }
                }
            } else {
                status = "UNBOUNDED";
                break;
            }

            iterCount++;
            String enteringName = headers.get(enteringCol);
            String leavingName = basicVars.get(leavingRow);
            double pivotVal = tableau[leavingRow][enteringCol];

            // Perform Pivot Operation & record row operation steps
            List<String> rowOps = pivot(tableau, totalRows, totalColumns, leavingRow, enteringCol, headers);
            basicVars.set(leavingRow, enteringName);

            String desc = String.format("Iteration %d: Entering %s, Leaving %s (Pivot element = %.2f)",
                    iterCount, enteringName, leavingName, pivotVal);

            SimplexIteration iterSnapshot = captureIteration(iterCount, enteringName, leavingName, leavingRow, enteringCol, pivotVal, headers, basicVars, tableau, desc);
            iterSnapshot.setRatioTests(ratioTests);
            iterSnapshot.setRowOperations(rowOps);
            iterSnapshot.setCurrentVariables(extractCurrentVariables(originalVars, basicVars, tableau, totalColumns));
            iterSnapshot.setCurrentObjectiveValue(round(isMinimize ? -tableau[numConstraints][totalColumns - 1] : tableau[numConstraints][totalColumns - 1]));
            iterationsList.add(iterSnapshot);
        }

        // 5. Extract Final Solution
        SimplexSolution sol = new SimplexSolution();
        sol.setStatus(status);
        sol.setObjectiveType(model.getObjectiveType());
        sol.setTotalIterations(iterCount);
        sol.setIterations(iterationsList);

        double rawObjVal = tableau[numConstraints][totalColumns - 1];
        double finalObjVal = isMinimize ? -rawObjVal : rawObjVal;
        sol.setObjectiveValue(round(finalObjVal));

        Map<String, Double> allocations = extractCurrentVariables(originalVars, basicVars, tableau, totalColumns);
        sol.setVariableAllocations(allocations);

        // 6. Compute Constraint Utilizations & Binding Status
        List<SimplexSolution.ConstraintUtilization> utilizations = new ArrayList<>();
        List<String> bindingList = new ArrayList<>();
        List<String> nonBindingList = new ArrayList<>();

        for (int i = 0; i < numConstraints; i++) {
            LpConstraint c = originalConstraints.get(i);
            double used = 0.0;
            for (int j = 0; j < numVars; j++) {
                double coef = j < c.getCoefficients().size() ? c.getCoefficients().get(j) : 0.0;
                double varVal = allocations.getOrDefault(originalVars.get(j).getName(), 0.0);
                used += coef * varVal;
            }
            used = round(used);
            double rhsLimit = c.getRhs();
            double slack = round(Math.abs(rhsLimit - used));
            boolean isBinding = Math.abs(slack) < 0.05;

            if (isBinding) {
                bindingList.add(c.getName());
            } else {
                nonBindingList.add(c.getName());
            }

            utilizations.add(new SimplexSolution.ConstraintUtilization(
                    c.getName(),
                    used,
                    rhsLimit,
                    slack,
                    isBinding
            ));
        }

        sol.setConstraintUtilizations(utilizations);
        sol.setBindingConstraints(bindingList);
        sol.setNonBindingConstraints(nonBindingList);

        return sol;
    }

    private List<String> pivot(double[][] tableau, int totalRows, int totalColumns, int pivotRow, int pivotCol, List<String> headers) {
        List<String> ops = new ArrayList<>();
        double pivotElement = tableau[pivotRow][pivotCol];

        ops.add(String.format("Row %d -> Row %d / %.2f (normalize pivot row)", pivotRow + 1, pivotRow + 1, pivotElement));
        for (int j = 0; j < totalColumns; j++) {
            tableau[pivotRow][j] /= pivotElement;
        }

        for (int i = 0; i < totalRows; i++) {
            if (i != pivotRow) {
                double factor = tableau[i][pivotCol];
                if (Math.abs(factor) > EPSILON) {
                    String rowLabel = (i == totalRows - 1) ? "Z Row" : ("Row " + (i + 1));
                    ops.add(String.format("%s -> %s - (%.2f * Row %d)", rowLabel, rowLabel, factor, pivotRow + 1));
                    for (int j = 0; j < totalColumns; j++) {
                        tableau[i][j] -= factor * tableau[pivotRow][j];
                    }
                }
            }
        }
        return ops;
    }

    private Map<String, Double> extractCurrentVariables(List<LpVariable> vars, List<String> basicVars, double[][] tableau, int totalColumns) {
        Map<String, Double> map = new LinkedHashMap<>();
        for (LpVariable v : vars) {
            map.put(v.getName(), 0.0);
        }
        for (int i = 0; i < basicVars.size(); i++) {
            String bName = basicVars.get(i);
            if (map.containsKey(bName)) {
                double val = Math.max(0.0, tableau[i][totalColumns - 1]);
                map.put(bName, round(val));
            }
        }
        return map;
    }

    private SimplexIteration captureIteration(int iterNum, String entering, String leaving, int pRow, int pCol, double pVal,
                                              List<String> headers, List<String> basicVars, double[][] tableau, String desc) {
        int rows = tableau.length;
        int cols = tableau[0].length;
        double[][] matrixCopy = new double[rows][cols];
        double[] rhsCopy = new double[rows - 1];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                matrixCopy[i][j] = round(tableau[i][j]);
            }
            if (i < rows - 1) {
                rhsCopy[i] = round(tableau[i][cols - 1]);
            }
        }

        double currentObjVal = round(tableau[rows - 1][cols - 1]);

        SimplexTableau tSnapshot = new SimplexTableau(
                new ArrayList<>(headers),
                new ArrayList<>(basicVars),
                matrixCopy,
                rhsCopy,
                currentObjVal
        );

        return new SimplexIteration(iterNum, entering, leaving, pRow, pCol, pVal, tSnapshot, desc);
    }

    private double round(double val) {
        if (Double.isNaN(val) || Double.isInfinite(val)) return 0.0;
        return BigDecimal.valueOf(val).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
