package com.liquidex.model;

import com.liquidex.simplex.model.LpConstraint;
import com.liquidex.simplex.model.LpVariable;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "simplex_demo_models")
public class SimplexDemoModelDocument {

    @Id
    private String id;
    private String bankId;
    private String name;
    private String objectiveType = "MAXIMIZE";
    private List<LpVariable> variables = new ArrayList<>();
    private List<LpConstraint> constraints = new ArrayList<>();
    private String createdAt = Instant.now().toString();
    private boolean isDemo = true;

    public SimplexDemoModelDocument() {}

    public SimplexDemoModelDocument(String name, String objectiveType, List<LpVariable> variables, List<LpConstraint> constraints, boolean isDemo) {
        this.name = name;
        this.objectiveType = objectiveType != null ? objectiveType : "MAXIMIZE";
        this.variables = variables != null ? variables : new ArrayList<>();
        this.constraints = constraints != null ? constraints : new ArrayList<>();
        this.createdAt = Instant.now().toString();
        this.isDemo = isDemo;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBankId() { return bankId; }
    public void setBankId(String bankId) { this.bankId = bankId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getObjectiveType() { return objectiveType; }
    public void setObjectiveType(String objectiveType) { this.objectiveType = objectiveType; }

    public List<LpVariable> getVariables() { return variables; }
    public void setVariables(List<LpVariable> variables) { this.variables = variables; }

    public List<LpConstraint> getConstraints() { return constraints; }
    public void setConstraints(List<LpConstraint> constraints) { this.constraints = constraints; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isDemo() { return isDemo; }
    public void setDemo(boolean demo) { isDemo = demo; }
}
