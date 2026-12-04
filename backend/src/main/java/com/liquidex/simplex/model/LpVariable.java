package com.liquidex.simplex.model;

public class LpVariable {
    private String name;
    private String description;
    private double objectiveCoefficient;
    private double minValue = 0.0;
    private Double maxValue;

    public LpVariable() {}

    public LpVariable(String name, double objectiveCoefficient) {
        this.name = name;
        this.objectiveCoefficient = objectiveCoefficient;
    }

    public LpVariable(String name, double objectiveCoefficient, String description, double minValue, Double maxValue) {
        this.name = name;
        this.objectiveCoefficient = objectiveCoefficient;
        this.description = description;
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getObjectiveCoefficient() { return objectiveCoefficient; }
    public void setObjectiveCoefficient(double objectiveCoefficient) { this.objectiveCoefficient = objectiveCoefficient; }

    public double getMinValue() { return minValue; }
    public void setMinValue(double minValue) { this.minValue = minValue; }

    public Double getMaxValue() { return maxValue; }
    public void setMaxValue(Double maxValue) { this.maxValue = maxValue; }
}
