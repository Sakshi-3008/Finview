package com.liquidex.dto;

public class BranchLiquidityDto {
    private String name;
    private Double cash;
    private Double minimum;
    private Double surplus;

    public BranchLiquidityDto() {}

    public BranchLiquidityDto(String name, Double cash, Double minimum) {
        this.name = name;
        this.cash = cash;
        this.minimum = minimum;
        this.surplus = cash != null && minimum != null ? cash - minimum : 0.0;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getCash() { return cash; }
    public void setCash(Double cash) { this.cash = cash; }

    public Double getMinimum() { return minimum; }
    public void setMinimum(Double minimum) { this.minimum = minimum; }

    public Double getSurplus() { return surplus; }
    public void setSurplus(Double surplus) { this.surplus = surplus; }
}
