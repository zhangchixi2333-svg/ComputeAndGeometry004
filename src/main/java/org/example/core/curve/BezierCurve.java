package org.example.core.curve;

import org.example.core.math.MathUtils;
import org.example.core.math.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * Bezier曲线
 * 基于课程文档2/3：Bernstein基性质、de Casteljau算法、端点性质
 */
public class BezierCurve {

    private final List<Point2D> controlPoints;
    private final int degree;  // 次数 = 控制点数 - 1

    /**
     * 构造Bezier曲线
     * 
     * @param controlPoints 控制顶点序列
     */
    public BezierCurve(List<Point2D> controlPoints) {
        if (controlPoints == null || controlPoints.size() < 2) {
            throw new IllegalArgumentException("至少需要2个控制点");
        }
        this.controlPoints = new ArrayList<>(controlPoints);
        this.degree = controlPoints.size() - 1;
    }

    /**
     * 方法1：使用Bernstein基函数计算曲线上参数 t 处的点
     * C(t) = Σ P_i * B_i^n(t), t ∈ [0, 1]
     * 
     * Bernstein基：B_i^n(t) = C(n,i) * t^i * (1-t)^(n-i)
     */
    public Point2D evaluateByBernstein(double t) {
        if (t < 0.0 || t > 1.0) {
            throw new IllegalArgumentException("参数 t 必须在 [0, 1] 范围内");
        }

        int n = degree;
        double x = 0.0;
        double y = 0.0;

        for (int i = 0; i <= n; i++) {
            double basis = bernsteinBasis(i, n, t);
            x += controlPoints.get(i).x * basis;
            y += controlPoints.get(i).y * basis;
        }

        return new Point2D(x, y);
    }

    /**
     * 计算Bernstein基函数值
     * B_i^n(t) = C(n,i) * t^i * (1-t)^(n-i)
     */
    private double bernsteinBasis(int i, int n, double t) {
        long comb = MathUtils.combination(n, i);
        double ti = Math.pow(t, i);
        double oneMinusTi = Math.pow(1.0 - t, n - i);
        return comb * ti * oneMinusTi;
    }

    /**
     * 方法2：de Casteljau算法（数值稳定，推荐使用）
     * 递推公式：P_i^k(t) = (1-t) * P_i^{k-1} + t * P_{i+1}^{k-1}
     * 
     * 优势：避免高次幂计算导致的数值下溢
     */
    public Point2D evaluateByDeCasteljau(double t) {
        if (t < 0.0 || t > 1.0) {
            throw new IllegalArgumentException("参数 t 必须在 [0, 1] 范围内");
        }

        int n = controlPoints.size();
        
        // 复制控制点（避免修改原始数据）
        double[][] px = new double[n][n];
        double[][] py = new double[n][n];

        // 第0层：原始控制点
        for (int i = 0; i < n; i++) {
            px[0][i] = controlPoints.get(i).x;
            py[0][i] = controlPoints.get(i).y;
        }

        // 递推计算
        for (int k = 1; k < n; k++) {
            for (int i = 0; i < n - k; i++) {
                px[k][i] = (1.0 - t) * px[k - 1][i] + t * px[k - 1][i + 1];
                py[k][i] = (1.0 - t) * py[k - 1][i] + t * py[k - 1][i + 1];
            }
        }

        // 最终结果
        return new Point2D(px[n - 1][0], py[n - 1][0]);
    }

    /**
     * 验证两种方法的一致性
     */
    public boolean verifyConsistency(double t, double tolerance) {
        Point2D p1 = evaluateByBernstein(t);
        Point2D p2 = evaluateByDeCasteljau(t);

        double dx = p1.x - p2.x;
        double dy = p1.y - p2.y;
        double distance = Math.sqrt(dx * dx + dy * dy);

        return distance < tolerance;
    }

    /**
     * 离散化曲线为点集（用于绘制）
     * 默认使用de Casteljau算法（数值稳定）
     */
    public List<Point2D> discretize(int numPoints) {
        List<Point2D> curve = new ArrayList<>();
        for (int i = 0; i < numPoints; i++) {
            double t = (double) i / (numPoints - 1);
            curve.add(evaluateByDeCasteljau(t));
        }
        return curve;
    }

    /**
     * 验证Bernstein基的性质（课程文档2）
     * 1. 正性：B_i^n(t) ≥ 0
     * 2. 权性：Σ B_i^n(t) = 1
     * 3. 凸包性：曲线位于控制多边形的凸包内
     */
    public void verifyBernsteinProperties(double t) {
        int n = degree;
        double sum = 0.0;
        boolean allPositive = true;

        System.out.println("\n=== Bernstein基性质验证 (t=" + t + ") ===");

        for (int i = 0; i <= n; i++) {
            double basis = bernsteinBasis(i, n, t);
            sum += basis;
            
            if (basis < -1e-10) {
                allPositive = false;
            }
            
            System.out.printf("B_%d^%d(%.2f) = %.6f\n", i, n, t, basis);
        }

        System.out.printf("求和: %.6f (应为1.0)\n", sum);
        System.out.println("正性: " + (allPositive ? "满足" : "不满足"));
        System.out.println("权性: " + (Math.abs(sum - 1.0) < 1e-6 ? "满足" : "不满足"));
    }

    /**
     * 验证端点性质
     * C(0) = P_0, C(1) = P_n
     */
    public void verifyEndpointProperty() {
        Point2D start = evaluateByDeCasteljau(0.0);
        Point2D end = evaluateByDeCasteljau(1.0);
        Point2D firstControl = controlPoints.get(0);
        Point2D lastControl = controlPoints.get(controlPoints.size() - 1);

        System.out.println("\n=== 端点性质验证 ===");
        System.out.printf("C(0) = %s, P_0 = %s, 误差 = %.6f\n", 
            start, firstControl, Point2D.distance(start, firstControl));
        System.out.printf("C(1) = %s, P_n = %s, 误差 = %.6f\n", 
            end, lastControl, Point2D.distance(end, lastControl));
    }

    /**
     * 获取控制点
     */
    public List<Point2D> getControlPoints() {
        return new ArrayList<>(controlPoints);
    }

    /**
     * 获取曲线次数
     */
    public int getDegree() {
        return degree;
    }
}
