package com.liquidex.dto;

public class ForecastDto {
    private String day;
    private Long projected;
    private Long minimum;

    public ForecastDto() {}

    public ForecastDto(String day, Long projected, Long minimum) {
        this.day = day;
        this.projected = projected;
        this.minimum = minimum;
    }

    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }

    public Long getProjected() { return projected; }
    public void setProjected(Long projected) { this.projected = projected; }

    public Long getMinimum() { return minimum; }
    public void setMinimum(Long minimum) { this.minimum = minimum; }
}
