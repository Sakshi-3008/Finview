package com.liquidex.simplex.service;

import com.liquidex.simplex.model.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Component
public class FeasibleRegionGeometry {

    private static final double EPS = 1e-5;

    public GraphData2D computeGraphData2D(LpModel model, SimplexSolution solution) {
        if (model == null || model.getVariables().size() != 2) {
            return null; // 2D graph applies to exactly 2 decision variables
        }

        LpVariable varX = model.getVariables().get(0);
        LpVariable varY = model.getVariables().get(1);

        double coefX = varX.getObjectiveCoefficient();
        double coefY = varY.getObjectiveCoefficient();

        GraphData2D graph = new GraphData2D();
        graph.setXAxisLabel(varX.getName());
        graph.setYAxisLabel(varY.getName());

        List<GraphData2D.ConstraintLine2D> lines = new ArrayList<>();
        List<double[]> lineEqs = new ArrayList<>(); // [a, b, c] for a*x + b*y <= c

        // Non-negativity constraints: x >= 0 (-x <= 0), y >= 0 (-y <= 0)
        lineEqs.add(new double[]{-1.0, 0.0, 0.0});
        lineEqs.add(new double[]{0.0, -1.0, 0.0});

        for (LpConstraint c : model.getConstraints()) {
            double a = c.getCoefficients().size() > 0 ? c.getCoefficients().get(0) : 0.0;
            double b = c.getCoefficients().size() > 1 ? c.getCoefficients().get(1) : 0.0;
            double limit = c.getRhs();
            String op = c.getOperator() != null ? c.getOperator() : "<=";

            lines.add(new GraphData2D.ConstraintLine2D(c.getName(), a, b, limit, op));

            if (">= ".equals(op.trim()) || ">=".equals(op.trim())) {
                lineEqs.add(new double[]{-a, -b, -limit});
            } else {
                lineEqs.add(new double[]{a, b, limit});
            }
        }
        graph.setConstraintLines(lines);

        // Find all line-line intersection points
        List<Point2D> candidatePoints = new ArrayList<>();
        int n = lineEqs.size();

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double[] l1 = lineEqs.get(i);
                double[] l2 = lineEqs.get(j);

                double det = l1[0] * l2[1] - l1[1] * l2[0];
                if (Math.abs(det) > EPS) {
                    double x = (l1[2] * l2[1] - l1[1] * l2[2]) / det;
                    double y = (l1[0] * l2[2] - l1[2] * l2[0]) / det;

                    if (x >= -EPS && y >= -EPS) {
                        x = Math.max(0.0, x);
                        y = Math.max(0.0, y);
                        boolean isFeasible = checkFeasibility(x, y, lineEqs);
                        candidatePoints.add(new Point2D(round(x), round(y), String.format("(%.1f, %.1f)", x, y), isFeasible));
                    }
                }
            }
        }

        graph.setVertices(candidatePoints);

        // Filter unique feasible vertices & compute corner point Z evaluations
        List<Point2D> feasibleVertices = new ArrayList<>();
        List<GraphData2D.CornerPointEvaluation> evaluations = new ArrayList<>();
        int pCounter = 1;

        Double optX = solution.getVariableAllocations().get(varX.getName());
        Double optY = solution.getVariableAllocations().get(varY.getName());

        for (Point2D p : candidatePoints) {
            if (p.isFeasible()) {
                boolean duplicate = false;
                for (Point2D existing : feasibleVertices) {
                    if (Math.abs(existing.getX() - p.getX()) < 0.1 && Math.abs(existing.getY() - p.getY()) < 0.1) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) {
                    feasibleVertices.add(p);
                    double zVal = round(coefX * p.getX() + coefY * p.getY());
                    boolean isOpt = (optX != null && optY != null &&
                            Math.abs(p.getX() - optX) < 0.1 && Math.abs(p.getY() - optY) < 0.1);

                    String label = "P" + pCounter++;
                    String formula = String.format("Z(%s) = %.2f(%.1f) + %.2f(%.1f) = ₹%.2f Cr",
                            label, coefX, p.getX(), coefY, p.getY(), zVal);

                    evaluations.add(new GraphData2D.CornerPointEvaluation(
                            label, p.getX(), p.getY(), zVal, formula, isOpt
                    ));
                }
            }
        }

        // Sort feasible vertices clockwise around centroid
        if (feasibleVertices.size() >= 3) {
            double cx = 0, cy = 0;
            for (Point2D p : feasibleVertices) {
                cx += p.getX();
                cy += p.getY();
            }
            cx /= feasibleVertices.size();
            cy /= feasibleVertices.size();

            final double finalCx = cx;
            final double finalCy = cy;
            feasibleVertices.sort((p1, p2) -> {
                double angle1 = Math.atan2(p1.getY() - finalCy, p1.getX() - finalCx);
                double angle2 = Math.atan2(p2.getY() - finalCy, p2.getX() - finalCx);
                return Double.compare(angle1, angle2);
            });
        }
        graph.setFeasiblePolygon(feasibleVertices);
        graph.setCornerPointEvaluations(evaluations);

        // Identify optimal point & objective contour line
        if (optX != null && optY != null) {
            graph.setOptimalPoint(new Point2D(optX, optY, String.format("Optimal (%.1f, %.1f)", optX, optY), true));
            double optZ = solution.getObjectiveValue();
            String objFormula = String.format("%.2f(%s) + %.2f(%s) = ₹%.2f Cr",
                    coefX, varX.getName(), coefY, varY.getName(), optZ);
            graph.setObjectiveLine(new GraphData2D.ObjectiveLine2D(coefX, coefY, optZ, objFormula));
        }

        return graph;
    }

    public GraphData3D computeGraphData3D(LpModel model, SimplexSolution solution) {
        if (model == null || model.getVariables().size() != 3) {
            return null;
        }

        LpVariable varX = model.getVariables().get(0);
        LpVariable varY = model.getVariables().get(1);
        LpVariable varZ = model.getVariables().get(2);

        GraphData3D graph = new GraphData3D();
        graph.setXAxisLabel(varX.getName());
        graph.setYAxisLabel(varY.getName());
        graph.setZAxisLabel(varZ.getName());

        List<double[]> planes = new ArrayList<>();
        // non-negativity: -x <= 0, -y <= 0, -z <= 0
        planes.add(new double[]{-1.0, 0.0, 0.0, 0.0});
        planes.add(new double[]{0.0, -1.0, 0.0, 0.0});
        planes.add(new double[]{0.0, 0.0, -1.0, 0.0});

        List<GraphData3D.ConstraintPlane3D> planeDtos = new ArrayList<>();
        for (LpConstraint c : model.getConstraints()) {
            double a = c.getCoefficients().size() > 0 ? c.getCoefficients().get(0) : 0.0;
            double b = c.getCoefficients().size() > 1 ? c.getCoefficients().get(1) : 0.0;
            double z = c.getCoefficients().size() > 2 ? c.getCoefficients().get(2) : 0.0;
            double limit = c.getRhs();
            String op = c.getOperator() != null ? c.getOperator() : "<=";

            planeDtos.add(new GraphData3D.ConstraintPlane3D(c.getName(), a, b, z, limit, op));

            if (">= ".equals(op.trim()) || ">=".equals(op.trim())) {
                planes.add(new double[]{-a, -b, -z, -limit});
            } else {
                planes.add(new double[]{a, b, z, limit});
            }
        }
        graph.setConstraintPlanes(planeDtos);

        // Solve all 3x3 combinations to find 3D candidate intersection points
        List<Point3D> candidatePoints = new ArrayList<>();
        int m = planes.size();
        for (int i = 0; i < m; i++) {
            for (int j = i + 1; j < m; j++) {
                for (int k = j + 1; k < m; k++) {
                    double[] p1 = planes.get(i);
                    double[] p2 = planes.get(j);
                    double[] p3 = planes.get(k);

                    double[] point = solve3x3(p1, p2, p3);
                    if (point != null) {
                        double x = point[0];
                        double y = point[1];
                        double zVal = point[2];
                        if (x >= -EPS && y >= -EPS && zVal >= -EPS) {
                            x = Math.max(0.0, x);
                            y = Math.max(0.0, y);
                            zVal = Math.max(0.0, zVal);

                            boolean isFeasible = checkFeasibility3D(x, y, zVal, planes);
                            candidatePoints.add(new Point3D(round(x), round(y), round(zVal),
                                    String.format("(%.1f, %.1f, %.1f)", x, y, zVal), isFeasible));
                        }
                    }
                }
            }
        }
        graph.setVertices(candidatePoints);

        // Deduplicate feasible 3D vertices
        List<Point3D> feasibleVertices = new ArrayList<>();
        for (Point3D p : candidatePoints) {
            if (p.isFeasible()) {
                boolean dup = false;
                for (Point3D ex : feasibleVertices) {
                    if (Math.abs(ex.getX() - p.getX()) < 0.1 &&
                        Math.abs(ex.getY() - p.getY()) < 0.1 &&
                        Math.abs(ex.getZ() - p.getZ()) < 0.1) {
                        dup = true;
                        break;
                    }
                }
                if (!dup) {
                    feasibleVertices.add(p);
                }
            }
        }
        graph.setFeasibleVertices(feasibleVertices);

        // Optimal point in 3D
        Double optX = solution.getVariableAllocations().get(varX.getName());
        Double optY = solution.getVariableAllocations().get(varY.getName());
        Double optZ = solution.getVariableAllocations().get(varZ.getName());

        if (optX != null && optY != null && optZ != null) {
            graph.setOptimalPoint(new Point3D(optX, optY, optZ,
                    String.format("Optimal (%.1f, %.1f, %.1f)", optX, optY, optZ), true));
        }

        return graph;
    }

    private double[] solve3x3(double[] eq1, double[] eq2, double[] eq3) {
        // eq: a*x + b*y + c*z = d
        double a1 = eq1[0], b1 = eq1[1], c1 = eq1[2], d1 = eq1[3];
        double a2 = eq2[0], b2 = eq2[1], c2 = eq2[2], d2 = eq2[3];
        double a3 = eq3[0], b3 = eq3[1], c3 = eq3[2], d3 = eq3[3];

        double det = a1 * (b2 * c3 - b3 * c2) - b1 * (a2 * c3 - a3 * c2) + c1 * (a2 * b3 - a3 * b2);
        if (Math.abs(det) < EPS) return null;

        double detX = d1 * (b2 * c3 - b3 * c2) - b1 * (d2 * c3 - d3 * c2) + c1 * (d2 * b3 - d3 * b2);
        double detY = a1 * (d2 * c3 - d3 * c2) - d1 * (a2 * c3 - a3 * c2) + c1 * (a2 * d3 - a3 * d2);
        double detZ = a1 * (b2 * d3 - b3 * d2) - b1 * (a2 * d3 - a3 * d2) + d1 * (a2 * b3 - a3 * b2);

        return new double[]{detX / det, detY / det, detZ / det};
    }

    private boolean checkFeasibility(double x, double y, List<double[]> lineEqs) {
        for (double[] l : lineEqs) {
            double val = l[0] * x + l[1] * y;
            if (val > l[2] + EPS) {
                return false;
            }
        }
        return true;
    }

    private boolean checkFeasibility3D(double x, double y, double z, List<double[]> planes) {
        for (double[] p : planes) {
            double val = p[0] * x + p[1] * y + p[2] * z;
            if (val > p[3] + EPS) {
                return false;
            }
        }
        return true;
    }

    private double round(double val) {
        return BigDecimal.valueOf(val).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
