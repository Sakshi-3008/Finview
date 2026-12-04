package com.liquidex.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ConstraintDto {
    private String id;

    @NotBlank(message = "code is required")
    private String code;

    @NotBlank(message = "name is required")
    private String name;

    private String type;

    @NotBlank(message = "variable is required")
    private String variable;

    @NotBlank(message = "operator is required")
    private String operator;

    @NotNull(message = "limit is required")
    private Double limit;

    private String unit;
    private String severity;
    private Boolean enabled = true;

    public ConstraintDto() {}

    public ConstraintDto(String id, String code, String name, String type, String variable, String operator, Double limit, String unit, String severity, Boolean enabled) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.type = type;
        this.variable = variable;
        this.operator = operator;
        this.limit = limit;
        this.unit = unit;
        this.severity = severity;
        this.enabled = enabled != null ? enabled : true;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getVariable() { return variable; }
    public void setVariable(String variable) { this.variable = variable; }

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }

    public Double getLimit() { return limit; }
    public void setLimit(Double limit) { this.limit = limit; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
}
