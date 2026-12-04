package com.liquidex.dto;

public class OptimizationRequestDto {
    private ScenarioDto scenario;

    public OptimizationRequestDto() {}

    public OptimizationRequestDto(ScenarioDto scenario) {
        this.scenario = scenario;
    }

    public ScenarioDto getScenario() { return scenario; }
    public void setScenario(ScenarioDto scenario) { this.scenario = scenario; }
}
