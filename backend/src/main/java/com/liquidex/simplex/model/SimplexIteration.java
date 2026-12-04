package com.liquidex.simplex.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SimplexIteration {
    private int iteration;
    private String enteringVariable;
    private String leavingVariable;
    private int pivotRow;
    private int pivotColumn;
    private double pivotValue;
    private SimplexTableau tableau;
    private String description;

    // Calculation Lab attributes
    private List<RatioTestDetail> ratioTests = new ArrayList<>();
    private List<String> rowOperations = new ArrayList<>();
    private Map<String, Double> currentVariables = new LinkedHashMap<>();
    private double currentObjectiveValue;

    public SimplexIteration() {}

    public SimplexIteration(int iteration, String enteringVariable, String leavingVariable, int pivotRow, int pivotColumn, double pivotValue, SimplexTableau tableau, String description) {
        this.iteration = iteration;
        this.enteringVariable = enteringVariable;
        this.leavingVariable = leavingVariable;
        this.pivotRow = pivotRow;
        this.pivotColumn = pivotColumn;
        this.pivotValue = pivotValue;
        this.tableau = tableau;
        this.description = description;
    }

    public int getIteration() { return iteration; }
    public void setIteration(int iteration) { this.iteration = iteration; }

    public String getEnteringVariable() { return enteringVariable; }
    public void setEnteringVariable(String enteringVariable) { this.enteringVariable = enteringVariable; }

    public String getLeavingVariable() { return leavingVariable; }
    public void setLeavingVariable(String leavingVariable) { this.leavingVariable = leavingVariable; }

    public int getPivotRow() { return pivotRow; }
    public void setPivotRow(int pivotRow) { this.pivotRow = pivotRow; }

    public int getPivotColumn() { return pivotColumn; }
    public void setPivotColumn(int pivotColumn) { this.pivotColumn = pivotColumn; }

    public double getPivotValue() { return pivotValue; }
    public void setPivotValue(double pivotValue) { this.pivotValue = pivotValue; }

    public SimplexTableau getTableau() { return tableau; }
    public void setTableau(SimplexTableau tableau) { this.tableau = tableau; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<RatioTestDetail> getRatioTests() { return ratioTests; }
    public void setRatioTests(List<RatioTestDetail> ratioTests) { this.ratioTests = ratioTests; }

    public List<String> getRowOperations() { return rowOperations; }
    public void setRowOperations(List<String> rowOperations) { this.rowOperations = rowOperations; }

    public Map<String, Double> getCurrentVariables() { return currentVariables; }
    public void setCurrentVariables(Map<String, Double> currentVariables) { this.currentVariables = currentVariables; }

    public double getCurrentObjectiveValue() { return currentObjectiveValue; }
    public void setCurrentObjectiveValue(double currentObjectiveValue) { this.currentObjectiveValue = currentObjectiveValue; }
}
