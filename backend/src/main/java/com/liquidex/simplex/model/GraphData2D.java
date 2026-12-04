package com.liquidex.simplex.model;

import java.util.ArrayList;
import java.util.List;

public class GraphData2D {
    private String xAxisLabel;
    private String yAxisLabel;
    private List<Point2D> vertices = new ArrayList<>();
    private List<Point2D> feasiblePolygon = new ArrayList<>();
    private Point2D optimalPoint;
    private List<ConstraintLine2D> constraintLines = new ArrayList<>();
    private List<CornerPointEvaluation> cornerPointEvaluations = new ArrayList<>();
    private ObjectiveLine2D objectiveLine;

    public static class ConstraintLine2D {
        private String name;
        private double a; // a * x + b * y <= c
        private double b;
        private double c;
        private String operator;

        public ConstraintLine2D() {}

        public ConstraintLine2D(String name, double a, double b, double c, String operator) {
            this.name = name;
            this.a = a;
            this.b = b;
            this.c = c;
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

        public String getOperator() { return operator; }
        public void setOperator(String operator) { this.operator = operator; }
    }

    public static class CornerPointEvaluation {
        private String label;
        private double x;
        private double y;
        private double objectiveValue;
        private String calculationFormula;
        private boolean optimal;

        public CornerPointEvaluation() {}

        public CornerPointEvaluation(String label, double x, double y, double objectiveValue, String calculationFormula, boolean optimal) {
            this.label = label;
            this.x = x;
            this.y = y;
            this.objectiveValue = objectiveValue;
            this.calculationFormula = calculationFormula;
            this.optimal = optimal;
        }

        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }

        public double getX() { return x; }
        public void setX(double x) { this.x = x; }

        public double getY() { return y; }
        public void setY(double y) { this.y = y; }

        public double getObjectiveValue() { return objectiveValue; }
        public void setObjectiveValue(double objectiveValue) { this.objectiveValue = objectiveValue; }

        public String getCalculationFormula() { return calculationFormula; }
        public void setCalculationFormula(String calculationFormula) { this.calculationFormula = calculationFormula; }

        public boolean isOptimal() { return optimal; }
        public void setOptimal(boolean optimal) { this.optimal = optimal; }
    }

    public static class ObjectiveLine2D {
        private double coefX;
        private double coefY;
        private double optimalZ;
        private String formula;

        public ObjectiveLine2D() {}

        public ObjectiveLine2D(double coefX, double coefY, double optimalZ, String formula) {
            this.coefX = coefX;
            this.coefY = coefY;
            this.optimalZ = optimalZ;
            this.formula = formula;
        }

        public double getCoefX() { return coefX; }
        public void setCoefX(double coefX) { this.coefX = coefX; }

        public double getCoefY() { return coefY; }
        public void setCoefY(double coefY) { this.coefY = coefY; }

        public double getOptimalZ() { return optimalZ; }
        public void setOptimalZ(double optimalZ) { this.optimalZ = optimalZ; }

        public String getFormula() { return formula; }
        public void setFormula(String formula) { this.formula = formula; }
    }

    public GraphData2D() {}

    public String getXAxisLabel() { return xAxisLabel; }
    public void setXAxisLabel(String xAxisLabel) { this.xAxisLabel = xAxisLabel; }

    public String getYAxisLabel() { return yAxisLabel; }
    public void setYAxisLabel(String yAxisLabel) { this.yAxisLabel = yAxisLabel; }

    public List<Point2D> getVertices() { return vertices; }
    public void setVertices(List<Point2D> vertices) { this.vertices = vertices; }

    public List<Point2D> getFeasiblePolygon() { return feasiblePolygon; }
    public void setFeasiblePolygon(List<Point2D> feasiblePolygon) { this.feasiblePolygon = feasiblePolygon; }

    public Point2D getOptimalPoint() { return optimalPoint; }
    public void setOptimalPoint(Point2D optimalPoint) { this.optimalPoint = optimalPoint; }

    public List<ConstraintLine2D> getConstraintLines() { return constraintLines; }
    public void setConstraintLines(List<ConstraintLine2D> constraintLines) { this.constraintLines = constraintLines; }

    public List<CornerPointEvaluation> getCornerPointEvaluations() { return cornerPointEvaluations; }
    public void setCornerPointEvaluations(List<CornerPointEvaluation> cornerPointEvaluations) { this.cornerPointEvaluations = cornerPointEvaluations; }

    public ObjectiveLine2D getObjectiveLine() { return objectiveLine; }
    public void setObjectiveLine(ObjectiveLine2D objectiveLine) { this.objectiveLine = objectiveLine; }
}
