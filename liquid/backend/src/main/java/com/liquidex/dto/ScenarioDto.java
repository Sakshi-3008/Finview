package com.liquidex.dto;

public class ScenarioDto {
    private Double withdrawalShock = 0.0;
    private Double fundingCostChange = 0.0;
    private Double fxShock = 0.0;

    public ScenarioDto() {}

    public ScenarioDto(Double withdrawalShock, Double fundingCostChange, Double fxShock) {
        this.withdrawalShock = withdrawalShock != null ? withdrawalShock : 0.0;
        this.fundingCostChange = fundingCostChange != null ? fundingCostChange : 0.0;
        this.fxShock = fxShock != null ? fxShock : 0.0;
    }

    public Double getWithdrawalShock() { return withdrawalShock; }
    public void setWithdrawalShock(Double withdrawalShock) { this.withdrawalShock = withdrawalShock != null ? withdrawalShock : 0.0; }

    public Double getFundingCostChange() { return fundingCostChange; }
    public void setFundingCostChange(Double fundingCostChange) { this.fundingCostChange = fundingCostChange != null ? fundingCostChange : 0.0; }

    public Double getFxShock() { return fxShock; }
    public void setFxShock(Double fxShock) { this.fxShock = fxShock != null ? fxShock : 0.0; }
}
