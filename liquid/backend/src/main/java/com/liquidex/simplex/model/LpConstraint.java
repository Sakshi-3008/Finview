package com.liquidex.simplex.model;

import java.util.List;

public class LpConstraint {
    private String name;
    private List<Double> coefficients; // Coefficients corresponding to each decision variable
    private String operator;           // "<=", ">=", "="
    private double rhs;                // Right Hand Side limit

    public LpConstraint() {}

    public LpConstraint(String name, List<Double> coefficients, String operator, double rhs) {
        this.name = name;
        this.coefficients = coefficients;
        this.operator = operator;
        this.rhs = rhs;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<Double> getCoefficients() { return coefficients; }
    public void setCoefficients(List<Double> coefficients) { this.coefficients = coefficients; }

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }

    public double getRhs() { return rhs; }
    public void setRhs(double rhs) { this.rhs = rhs; }
}
