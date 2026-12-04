package com.liquidex.dto;

public class TransferRecommendationDto {
    private String from;
    private String to;
    private Double amount;
    private Double cost;
    private String reason;

    public TransferRecommendationDto() {}

    public TransferRecommendationDto(String from, String to, Double amount, Double cost, String reason) {
        this.from = from;
        this.to = to;
        this.amount = amount;
        this.cost = cost;
        this.reason = reason;
    }

    public String getFrom() { return from; }
    public void setFrom(String from) { this.from = from; }

    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Double getCost() { return cost; }
    public void setCost(Double cost) { this.cost = cost; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
