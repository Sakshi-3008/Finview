package com.liquidex.dto;

public class DecisionHistoryDto {
    private String id;
    private String timestamp;
    private String mode;
    private Integer transfersCount;
    private Double totalTransferCost;
    private String scenarioDescription;

    public DecisionHistoryDto() {}

    public DecisionHistoryDto(String id, String timestamp, String mode, Integer transfersCount, Double totalTransferCost, String scenarioDescription) {
        this.id = id;
        this.timestamp = timestamp;
        this.mode = mode;
        this.transfersCount = transfersCount;
        this.totalTransferCost = totalTransferCost;
        this.scenarioDescription = scenarioDescription;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public Integer getTransfersCount() { return transfersCount; }
    public void setTransfersCount(Integer transfersCount) { this.transfersCount = transfersCount; }

    public Double getTotalTransferCost() { return totalTransferCost; }
    public void setTotalTransferCost(Double totalTransferCost) { this.totalTransferCost = totalTransferCost; }

    public String getScenarioDescription() { return scenarioDescription; }
    public void setScenarioDescription(String scenarioDescription) { this.scenarioDescription = scenarioDescription; }
}
