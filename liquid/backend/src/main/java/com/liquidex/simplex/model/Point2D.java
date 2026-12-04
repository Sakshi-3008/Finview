package com.liquidex.simplex.model;

public class Point2D {
    private double x;
    private double y;
    private String label;
    private boolean feasible;

    public Point2D() {}

    public Point2D(double x, double y, String label, boolean feasible) {
        this.x = x;
        this.y = y;
        this.label = label;
        this.feasible = feasible;
    }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public boolean isFeasible() { return feasible; }
    public void setFeasible(boolean feasible) { this.feasible = feasible; }
}
