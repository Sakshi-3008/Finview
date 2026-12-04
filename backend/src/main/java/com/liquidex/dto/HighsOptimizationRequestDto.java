package com.liquidex.dto;

import java.util.ArrayList;
import java.util.List;

public class HighsOptimizationRequestDto {
    private String objective = "MAX"; // MAX, MAXIMIZE, MIN, MINIMIZE
    private List<String> variables = new ArrayList<>();
    private List<Double> coefficients = new ArrayList<>();
    private List<HighsConstraintDto> constraints = new ArrayList<>();
    private List<Double> lower_bounds = new ArrayList<>();
    private List<Double> upper_bounds = new ArrayList<>();

    public static class HighsConstraintDto {
        private List<Double> coefficients = new ArrayList<>();
        private String operator = "<="; // <=, >=, =
        private Double rhs = 0.0;

        public HighsConstraintDto() {}

        public HighsConstraintDto(List<Double> coefficients, String operator, Double rhs) {
            this.coefficients = coefficients;
            this.operator = operator;
            this.rhs = rhs;
        }

        public List<Double> getCoefficients() { return coefficients; }
        public void setCoefficients(List<Double> coefficients) { this.coefficients = coefficients; }

        public String getOperator() { return operator; }
        public void setOperator(String operator) { this.operator = operator; }

        public Double getRhs() { return rhs; }
        public void setRhs(Double rhs) { this.rhs = rhs; }
    }

    public HighsOptimizationRequestDto() {}

    public HighsOptimizationRequestDto(String objective, List<String> variables, List<Double> coefficients, List<HighsConstraintDto> constraints, List<Double> lower_bounds, List<Double> upper_bounds) {
        this.objective = objective;
        this.variables = variables;
        this.coefficients = coefficients;
        this.constraints = constraints;
        this.lower_bounds = lower_bounds;
        this.upper_bounds = upper_bounds;
    }

    public String getObjective() { return objective; }
    public void setObjective(String objective) { this.objective = objective; }

    public List<String> getVariables() { return variables; }
    public void setVariables(List<String> variables) { this.variables = variables; }

    public List<Double> getCoefficients() { return coefficients; }
    public void setCoefficients(List<Double> coefficients) { this.coefficients = coefficients; }

    public List<HighsConstraintDto> getConstraints() { return constraints; }
    public void setConstraints(List<HighsConstraintDto> constraints) { this.constraints = constraints; }

    public List<Double> getLower_bounds() { return lower_bounds; }
    public void setLower_bounds(List<Double> lower_bounds) { this.lower_bounds = lower_bounds; }

    public List<Double> getUpper_bounds() { return upper_bounds; }
    public void setUpper_bounds(List<Double> upper_bounds) { this.upper_bounds = upper_bounds; }
}
