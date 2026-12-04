package com.liquidex.simplex.model;

public class Point3D {
    private double x;
    private double y;
    private double z;
    private String label;
    private boolean feasible;

    public Point3D() {}

    public Point3D(double x, double y, double z, String label, boolean feasible) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.label = label;
        this.feasible = feasible;
    }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getZ() { return z; }
    public void setZ(double z) { this.z = z; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public boolean isFeasible() { return feasible; }
    public void setFeasible(boolean feasible) { this.feasible = feasible; }
}
