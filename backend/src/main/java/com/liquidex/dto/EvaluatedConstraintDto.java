package com.liquidex.dto;

public class EvaluatedConstraintDto {
    private String id;
    private String code;
    private String name;
    private String type;
    private String variable;
    private String operator;
    private Double limit;
    private String unit;
    private String severity;
    private boolean enabled;
    private Double sampleValue;
    private String status; // "PASS" or "BREACH"

    public EvaluatedConstraintDto() {}

    public EvaluatedConstraintDto(String id, String code, String name, String type, String variable, String operator, Double limit, String unit, String severity, boolean enabled, Double sampleValue, String status) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.type = type;
        this.variable = variable;
        this.operator = operator;
        this.limit = limit;
        this.unit = unit;
        this.severity = severity;
        this.enabled = enabled;
        this.sampleValue = sampleValue;
        this.status = status;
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

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public Double getSampleValue() { return sampleValue; }
    public void setSampleValue(Double sampleValue) { this.sampleValue = sampleValue; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
