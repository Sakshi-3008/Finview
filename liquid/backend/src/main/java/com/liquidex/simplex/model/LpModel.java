package com.liquidex.simplex.model;

import java.util.ArrayList;
import java.util.List;

public class LpModel {
    private String objectiveType = "MAXIMIZE"; // "MAXIMIZE" or "MINIMIZE"
    private List<LpVariable> variables = new ArrayList<>();
    private List<LpConstraint> constraints = new ArrayList<>();

    public LpModel() {}

    public LpModel(String objectiveType, List<LpVariable> variables, List<LpConstraint> constraints) {
        this.objectiveType = objectiveType != null ? objectiveType : "MAXIMIZE";
        this.variables = variables != null ? variables : new ArrayList<>();
        this.constraints = constraints != null ? constraints : new ArrayList<>();
    }

    public String getObjectiveType() { return objectiveType; }
    public void setObjectiveType(String objectiveType) { this.objectiveType = objectiveType; }

    public List<LpVariable> getVariables() { return variables; }
    public void setVariables(List<LpVariable> variables) { this.variables = variables; }

    public List<LpConstraint> getConstraints() { return constraints; }
    public void setConstraints(List<LpConstraint> constraints) { this.constraints = constraints; }
}
