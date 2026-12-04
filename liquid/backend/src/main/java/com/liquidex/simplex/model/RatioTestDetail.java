package com.liquidex.simplex.model;

public class RatioTestDetail {
    private String rowName;
    private double rhs;
    private double coefficient;
    private double ratio;
    private boolean valid;
    private boolean selected;
    private String ratioExpression;

    public RatioTestDetail() {}

    public RatioTestDetail(String rowName, double rhs, double coefficient, double ratio, boolean valid, boolean selected, String ratioExpression) {
        this.rowName = rowName;
        this.rhs = rhs;
        this.coefficient = coefficient;
        this.ratio = ratio;
        this.valid = valid;
        this.selected = selected;
        this.ratioExpression = ratioExpression;
    }

    public String getRowName() { return rowName; }
    public void setRowName(String rowName) { this.rowName = rowName; }

    public double getRhs() { return rhs; }
    public void setRhs(double rhs) { this.rhs = rhs; }

    public double getCoefficient() { return coefficient; }
    public void setCoefficient(double coefficient) { this.coefficient = coefficient; }

    public double getRatio() { return ratio; }
    public void setRatio(double ratio) { this.ratio = ratio; }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }

    public String getRatioExpression() { return ratioExpression; }
    public void setRatioExpression(String ratioExpression) { this.ratioExpression = ratioExpression; }
}
