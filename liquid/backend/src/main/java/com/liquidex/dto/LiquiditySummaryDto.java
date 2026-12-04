package com.liquidex.dto;

public class LiquiditySummaryDto {
    private boolean success = true;
    private Double totalCash;
    private Double totalMinimumLiquidity;
    private Double projectedSurplus;
    private Integer activeConstraints;
    private Integer breaches;
    private Integer alerts;

    public LiquiditySummaryDto() {}

    public LiquiditySummaryDto(Double totalCash, Double totalMinimumLiquidity, Double projectedSurplus, Integer activeConstraints, Integer breaches, Integer alerts) {
        this.success = true;
        this.totalCash = totalCash;
        this.totalMinimumLiquidity = totalMinimumLiquidity;
        this.projectedSurplus = projectedSurplus;
        this.activeConstraints = activeConstraints;
        this.breaches = breaches;
        this.alerts = alerts;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public Double getTotalCash() { return totalCash; }
    public void setTotalCash(Double totalCash) { this.totalCash = totalCash; }

    public Double getTotalMinimumLiquidity() { return totalMinimumLiquidity; }
    public void setTotalMinimumLiquidity(Double totalMinimumLiquidity) { this.totalMinimumLiquidity = totalMinimumLiquidity; }

    public Double getProjectedSurplus() { return projectedSurplus; }
    public void setProjectedSurplus(Double projectedSurplus) { this.projectedSurplus = projectedSurplus; }

    public Integer getActiveConstraints() { return activeConstraints; }
    public void setActiveConstraints(Integer activeConstraints) { this.activeConstraints = activeConstraints; }

    public Integer getBreaches() { return breaches; }
    public void setBreaches(Integer breaches) { this.breaches = breaches; }

    public Integer getAlerts() { return alerts; }
    public void setAlerts(Integer alerts) { this.alerts = alerts; }
}
