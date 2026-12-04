package com.liquidex.dto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HighsOptimizationResultDto {
    private String status;
    private Double objective_value;
    private Map<String, Double> variables = new HashMap<>();
    private Double solver_time_seconds;
    private List<Double> constraint_slacks;

    public HighsOptimizationResultDto() {}

    public HighsOptimizationResultDto(String status, Double objective_value, Map<String, Double> variables, Double solver_time_seconds, List<Double> constraint_slacks) {
        this.status = status;
        this.objective_value = objective_value;
        this.variables = variables;
        this.solver_time_seconds = solver_time_seconds;
        this.constraint_slacks = constraint_slacks;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getObjective_value() { return objective_value; }
    public void setObjective_value(Double objective_value) { this.objective_value = objective_value; }

    public Map<String, Double> getVariables() { return variables; }
    public void setVariables(Map<String, Double> variables) { this.variables = variables; }

    public Double getSolver_time_seconds() { return solver_time_seconds; }
    public void setSolver_time_seconds(Double solver_time_seconds) { this.solver_time_seconds = solver_time_seconds; }

    public List<Double> getConstraint_slacks() { return constraint_slacks; }
    public void setConstraint_slacks(List<Double> constraint_slacks) { this.constraint_slacks = constraint_slacks; }
}
