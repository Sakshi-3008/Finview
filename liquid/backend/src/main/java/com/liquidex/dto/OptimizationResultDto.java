package com.liquidex.dto;

import java.util.List;
import java.util.Map;

public class OptimizationResultDto {
    private boolean success = true;
    private String mode;
    private String generatedAt;
    private ScenarioDto scenario;
    private List<TransferRecommendationDto> recommendations;
    private Double totalTransferCost;
    private List<EvaluatedConstraintDto> evaluatedConstraints;
    private Map<String, Double> sampleValues;

    public OptimizationResultDto() {}

    public OptimizationResultDto(boolean success, String mode, String generatedAt, ScenarioDto scenario, List<TransferRecommendationDto> recommendations, Double totalTransferCost, List<EvaluatedConstraintDto> evaluatedConstraints, Map<String, Double> sampleValues) {
        this.success = success;
        this.mode = mode;
        this.generatedAt = generatedAt;
        this.scenario = scenario;
        this.recommendations = recommendations;
        this.totalTransferCost = totalTransferCost;
        this.evaluatedConstraints = evaluatedConstraints;
        this.sampleValues = sampleValues;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public String getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(String generatedAt) { this.generatedAt = generatedAt; }

    public ScenarioDto getScenario() { return scenario; }
    public void setScenario(ScenarioDto scenario) { this.scenario = scenario; }

    public List<TransferRecommendationDto> getRecommendations() { return recommendations; }
    public void setRecommendations(List<TransferRecommendationDto> recommendations) { this.recommendations = recommendations; }

    public Double getTotalTransferCost() { return totalTransferCost; }
    public void setTotalTransferCost(Double totalTransferCost) { this.totalTransferCost = totalTransferCost; }

    public List<EvaluatedConstraintDto> getEvaluatedConstraints() { return evaluatedConstraints; }
    public void setEvaluatedConstraints(List<EvaluatedConstraintDto> evaluatedConstraints) { this.evaluatedConstraints = evaluatedConstraints; }

    public Map<String, Double> getSampleValues() { return sampleValues; }
    public void setSampleValues(Map<String, Double> sampleValues) { this.sampleValues = sampleValues; }
}
