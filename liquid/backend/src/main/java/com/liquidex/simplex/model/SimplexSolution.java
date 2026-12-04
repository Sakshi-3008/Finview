package com.liquidex.simplex.model;

import java.util.*;

public class SimplexSolution {
    private String status; // "OPTIMAL", "UNBOUNDED", "INFEASIBLE"
    private String objectiveType;
    private double objectiveValue;
    private Map<String, Double> variableAllocations = new LinkedHashMap<>();
    private List<ConstraintUtilization> constraintUtilizations = new ArrayList<>();
    private List<String> bindingConstraints = new ArrayList<>();
    private List<String> nonBindingConstraints = new ArrayList<>();
    private List<SimplexIteration> iterations = new ArrayList<>();
    private int totalIterations;
    private List<String> explanations = new ArrayList<>();
    private GraphData2D graphData2D;
    private GraphData3D graphData3D;
    private String solverLabel = "Custom Simplex Solver — Educational / Decision Support";

    public static class ConstraintUtilization {
        private String name;
        private double used;
        private double limit;
        private double slack;
        private boolean binding;

        public ConstraintUtilization() {}

        public ConstraintUtilization(String name, double used, double limit, double slack, boolean binding) {
            this.name = name;
            this.used = used;
            this.limit = limit;
            this.slack = slack;
            this.binding = binding;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public double getUsed() { return used; }
        public void setUsed(double used) { this.used = used; }

        public double getLimit() { return limit; }
        public void setLimit(double limit) { this.limit = limit; }

        public double getSlack() { return slack; }
        public void setSlack(double slack) { this.slack = slack; }

        public boolean isBinding() { return binding; }
        public void setBinding(boolean binding) { this.binding = binding; }
    }

    public SimplexSolution() {}

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getObjectiveType() { return objectiveType; }
    public void setObjectiveType(String objectiveType) { this.objectiveType = objectiveType; }

    public double getObjectiveValue() { return objectiveValue; }
    public void setObjectiveValue(double objectiveValue) { this.objectiveValue = objectiveValue; }

    public Map<String, Double> getVariableAllocations() { return variableAllocations; }
    public void setVariableAllocations(Map<String, Double> variableAllocations) { this.variableAllocations = variableAllocations; }

    public List<ConstraintUtilization> getConstraintUtilizations() { return constraintUtilizations; }
    public void setConstraintUtilizations(List<ConstraintUtilization> constraintUtilizations) { this.constraintUtilizations = constraintUtilizations; }

    public List<String> getBindingConstraints() { return bindingConstraints; }
    public void setBindingConstraints(List<String> bindingConstraints) { this.bindingConstraints = bindingConstraints; }

    public List<String> getNonBindingConstraints() { return nonBindingConstraints; }
    public void setNonBindingConstraints(List<String> nonBindingConstraints) { this.nonBindingConstraints = nonBindingConstraints; }

    public List<SimplexIteration> getIterations() { return iterations; }
    public void setIterations(List<SimplexIteration> iterations) { this.iterations = iterations; }

    public int getTotalIterations() { return totalIterations; }
    public void setTotalIterations(int totalIterations) { this.totalIterations = totalIterations; }

    public List<String> getExplanations() { return explanations; }
    public void setExplanations(List<String> explanations) { this.explanations = explanations; }

    public GraphData2D getGraphData2D() { return graphData2D; }
    public void setGraphData2D(GraphData2D graphData2D) { this.graphData2D = graphData2D; }

    public GraphData3D getGraphData3D() { return graphData3D; }
    public void setGraphData3D(GraphData3D graphData3D) { this.graphData3D = graphData3D; }

    public String getSolverLabel() { return solverLabel; }
    public void setSolverLabel(String solverLabel) { this.solverLabel = solverLabel; }
}
