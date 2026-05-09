package org.example.core.curve;

import org.example.core.math.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * 拉格朗日插值曲线
 * 基于课程文档1/2：拉格朗日基函数，无需解方程组
 * 验证多项式插值唯一性定理：与幂基插值结果应一致
 */
public class LagrangeInterpolation {

    private final List<Point2D> controlPoints;
    private final double[] parameters;

    /**
     * 构造拉格朗日插值曲线
     * 
     * @param points 型值点序列
     * @param parameters 对应的参数值 t_i
     */
    public LagrangeInterpolation(List<Point2D> points, double[] parameters) {
        if (points.size() != parameters.length) {
            throw new IllegalArgumentException("点数和参数数量不匹配");
        }
        if (points.size() < 2) {
            throw new IllegalArgumentException("至少需要2个点");
        }

        this.controlPoints = new ArrayList<>(points);
        this.parameters = parameters.clone();
    }

    /**
     * 计算曲线上参数 t 处的点
     * C(t) = Σ P_i * L_i(t)
     * 其中 L_i(t) 是拉格朗日基函数
     */
    public Point2D evaluate(double t) {
        int n = controlPoints.size();
        double x = 0.0;
        double y = 0.0;

        for (int i = 0; i < n; i++) {
            double basis = lagrangeBasis(i, t);
            x += controlPoints.get(i).x * basis;
            y += controlPoints.get(i).y * basis;
        }

        return new Point2D(x, y);
    }

    /**
     * 计算第 i 个拉格朗日基函数在 t 处的值
     * L_i(t) = Π_{j≠i} (t - t_j) / (t_i - t_j)
     */
    private double lagrangeBasis(int i, double t) {
        int n = controlPoints.size();
        double numerator = 1.0;   // 分子
        double denominator = 1.0; // 分母

        for (int j = 0; j < n; j++) {
            if (j == i) continue;

            numerator *= (t - parameters[j]);
            denominator *= (parameters[i] - parameters[j]);
        }

        // 防止除以零
        if (Math.abs(denominator) < 1e-10) {
            return (i == 0 || i == n - 1) ? 1.0 : 0.0;
        }

        return numerator / denominator;
    }

    /**
     * 离散化曲线为点集（用于绘制）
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
     * 验证插值性质：曲线是否通过所有型值点
     * 
     * @param tolerance 容差
     * @return 是否满足插值条件
     */
    public boolean verifyInterpolation(double tolerance) {
        for (int i = 0; i < controlPoints.size(); i++) {
            Point2D evaluated = evaluate(parameters[i]);
            Point2D expected = controlPoints.get(i);

            double dx = evaluated.x - expected.x;
            double dy = evaluated.y - expected.y;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance > tolerance) {
                System.err.println("验证失败：点 " + i + " 处误差 = " + distance);
                return false;
            }
        }
        return true;
    }

    /**
     * 获取控制点数量
     */
    public int getNumPoints() {
        return controlPoints.size();
    }
}
