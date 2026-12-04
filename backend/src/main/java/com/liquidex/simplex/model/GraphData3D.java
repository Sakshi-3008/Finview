package com.liquidex.simplex.model;

import java.util.ArrayList;
import java.util.List;

public class GraphData3D {
    private String xAxisLabel;
    private String yAxisLabel;
    private String zAxisLabel;
    private List<Point3D> vertices = new ArrayList<>();
    private List<Point3D> feasibleVertices = new ArrayList<>();
    private Point3D optimalPoint;
    private List<ConstraintPlane3D> constraintPlanes = new ArrayList<>();

    public static class ConstraintPlane3D {
        private String name;
        private double a; // a*x + b*y + c*z <= d
        private double b;
        private double c;
        private double d;
        private String operator;

        public ConstraintPlane3D() {}

        public ConstraintPlane3D(String name, double a, double b, double c, double d, String operator) {
            this.name = name;
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.operator = operator;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public double getA() { return a; }
        public void setA(double a) { this.a = a; }

        public double getB() { return b; }
        public void setB(double b) { this.b = b; }

        public double getC() { return c; }
        public void setC(double c) { this.c = c; }

        public double getD() { return d; }
        public void setD(double d) { this.d = d; }

        public String getOperator() { return operator; }
        public void setOperator(String operator) { this.operator = operator; }
    }

    public GraphData3D() {}

    public String getXAxisLabel() { return xAxisLabel; }
    public void setXAxisLabel(String xAxisLabel) { this.xAxisLabel = xAxisLabel; }

    public String getYAxisLabel() { return yAxisLabel; }
    public void setYAxisLabel(String yAxisLabel) { this.yAxisLabel = yAxisLabel; }

    public String getZAxisLabel() { return zAxisLabel; }
    public void setZAxisLabel(String zAxisLabel) { this.zAxisLabel = zAxisLabel; }

    public List<Point3D> getVertices() { return vertices; }
    public void setVertices(List<Point3D> vertices) { this.vertices = vertices; }

    public List<Point3D> getFeasibleVertices() { return feasibleVertices; }
    public void setFeasibleVertices(List<Point3D> feasibleVertices) { this.feasibleVertices = feasibleVertices; }

    public Point3D getOptimalPoint() { return optimalPoint; }
    public void setOptimalPoint(Point3D optimalPoint) { this.optimalPoint = optimalPoint; }

    public List<ConstraintPlane3D> getConstraintPlanes() { return constraintPlanes; }
    public void setConstraintPlanes(List<ConstraintPlane3D> constraintPlanes) { this.constraintPlanes = constraintPlanes; }
}
