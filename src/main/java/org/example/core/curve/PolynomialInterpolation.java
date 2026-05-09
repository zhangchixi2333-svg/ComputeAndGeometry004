package org.example.core.curve;

import org.example.core.math.LinearSolver;
import org.example.core.math.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * 多项式插值曲线
 * 基于课程文档1/2：多项式插值唯一性定理、Vandermonde矩阵、拉格朗日基
 */
public class PolynomialInterpolation {

    private final double[] xCoefficients;  // x(t) = a0 + a1*t + a2*t^2 + ...
    private final double[] yCoefficients;  // y(t) = b0 + b1*t + b2*t^2 + ...
    private final int degree;              // 多项式次数

    /**
     * 构造多项式插值曲线（幂基方法）
     * 
     * @param points 型值点序列
     * @param parameters 对应的参数值 t_i
     * @throws RuntimeException 当Vandermonde矩阵病态时
     */
    public PolynomialInterpolation(List<Point2D> points, double[] parameters) {
        if (points.size() != parameters.length) {
            throw new IllegalArgumentException("点数和参数数量不匹配");
        }

        int n = points.size();
        this.degree = n - 1;

        // 高次警告
        if (degree >= 10) {
            System.err.println("警告：多项式次数为 " + degree + "，Vandermonde矩阵可能病态！");
            System.err.println("建议改用拉格朗日插值或Bezier曲线。");
        }

        // 构造Vandermonde矩阵
        double[][] V = LinearSolver.createVandermondeMatrix(parameters);

        // 提取x和y坐标作为右端向量
        double[] xValues = new double[n];
        double[] yValues = new double[n];
        for (int i = 0; i < n; i++) {
            xValues[i] = points.get(i).x;
            yValues[i] = points.get(i).y;
        }

        // 求解系数
        try {
            this.xCoefficients = LinearSolver.gaussianElimination(V, xValues);
            // 注意：V被修改了，需要重新构造
            V = LinearSolver.createVandermondeMatrix(parameters);
            this.yCoefficients = LinearSolver.gaussianElimination(V, yValues);
        } catch (RuntimeException e) {
            throw new RuntimeException("Vandermonde矩阵求解失败（可能病态）: " + e.getMessage());
        }
    }

    /**
     * 计算曲线上参数 t 处的点
     * 使用Horner方法高效计算多项式值
     */
    public Point2D evaluate(double t) {
        double x = evaluatePolynomial(xCoefficients, t);
        double y = evaluatePolynomial(yCoefficients, t);
        return new Point2D(x, y);
    }

    /**
     * Horner方法计算多项式值
     * P(t) = a0 + a1*t + a2*t^2 + ... + an*t^n
     *      = a0 + t*(a1 + t*(a2 + ... + t*an))
     */
    private double evaluatePolynomial(double[] coeffs, double t) {
        double result = 0.0;
        for (int i = coeffs.length - 1; i >= 0; i--) {
            result = result * t + coeffs[i];
        }
        return result;
    }

    /**
     * 离散化曲线为点集（用于绘制）
     * 
     * @param numPoints 采样点数量
     * @return 曲线上的点序列
     */
    public List<Point2D> discretize(int numPoints) {
        List<Point2D> curve = new ArrayList<>();
        for (int i = 0; i < numPoints; i++) {
            double t = (double) i / (numPoints - 1);
            curve.add(evaluate(t));
        }
        return curve;
    }

    /**
     * 获取多项式次数
     */
    public int getDegree() {
        return degree;
    }

    /**
     * 获取x方向系数
     */
    public double[] getCoefficientsX() {
        return xCoefficients.clone();
    }

    /**
     * 获取y方向系数
     */
    public double[] getCoefficientsY() {
        return yCoefficients.clone();
    }
}
