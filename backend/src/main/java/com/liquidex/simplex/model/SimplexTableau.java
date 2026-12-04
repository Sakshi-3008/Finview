package com.liquidex.simplex.model;

import java.util.List;

public class SimplexTableau {
    private List<String> columnHeaders;
    private List<String> basicVariables;
    private double[][] matrix;
    private double[] rhs;
    private double objectiveValue;

    public SimplexTableau() {}

    public SimplexTableau(List<String> columnHeaders, List<String> basicVariables, double[][] matrix, double[] rhs, double objectiveValue) {
        this.columnHeaders = columnHeaders;
        this.basicVariables = basicVariables;
        this.matrix = matrix;
        this.rhs = rhs;
        this.objectiveValue = objectiveValue;
    }

    public List<String> getColumnHeaders() { return columnHeaders; }
    public void setColumnHeaders(List<String> columnHeaders) { this.columnHeaders = columnHeaders; }

    public List<String> getBasicVariables() { return basicVariables; }
    public void setBasicVariables(List<String> basicVariables) { this.basicVariables = basicVariables; }

    public double[][] getMatrix() { return matrix; }
    public void setMatrix(double[][] matrix) { this.matrix = matrix; }

    public double[] getRhs() { return rhs; }
    public void setRhs(double[] rhs) { this.rhs = rhs; }

    public double getObjectiveValue() { return objectiveValue; }
    public void setObjectiveValue(double objectiveValue) { this.objectiveValue = objectiveValue; }
}
