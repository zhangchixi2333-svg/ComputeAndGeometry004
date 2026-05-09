package org.example.core.curve;

import org.example.core.math.LinearSolver;
import org.example.core.math.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * 三次样条曲线
 * 基于课程文档4：三次样条力学推导、C²连续条件、边界条件
 * 
 * 每段曲线形式：S_i(t) = a_i + b_i*(t-t_i) + c_i*(t-t_i)² + d_i*(t-t_i)³
 */
public class CubicSpline {

    // 每段样条的系数 [a_i, b_i, c_i, d_i]
    private final double[][] xCoefficients;
    private final double[][] yCoefficients;
    
    // 节点参数
    private final double[] knots;
    
    // 边界条件
    private final SplineBoundaryCondition boundaryCondition;

    /**
     * 构造三次样条曲线（自然边界）
     */
    public CubicSpline(List<Point2D> points, double[] parameters) {
        this(points, parameters, SplineBoundaryCondition.NATURAL);
    }

    /**
     * 构造三次样条曲线（指定边界条件）
     */
    public CubicSpline(List<Point2D> points, double[] parameters, 
                      SplineBoundaryCondition boundaryCondition) {
        if (points.size() != parameters.length) {
            throw new IllegalArgumentException("点数和参数数量不匹配");
        }
        if (points.size() < 3) {
            throw new IllegalArgumentException("至少需要3个点构造三次样条");
        }

        this.knots = parameters.clone();
        this.boundaryCondition = boundaryCondition;

        int n = points.size();
        int numSegments = n - 1;

        // 分别计算x和y方向的样条系数
        double[] xValues = extractCoordinates(points, true);
        double[] yValues = extractCoordinates(points, false);

        this.xCoefficients = computeSplineCoefficients(xValues, parameters);
        this.yCoefficients = computeSplineCoefficients(yValues, parameters);
    }

    /**
     * 提取坐标值
     */
    private double[] extractCoordinates(List<Point2D> points, boolean isX) {
        double[] values = new double[points.size()];
        for (int i = 0; i < points.size(); i++) {
            values[i] = isX ? points.get(i).x : points.get(i).y;
        }
        return values;
    }

    /**
     * 计算样条系数（核心算法）
     * 使用三弯矩方程求解二阶导数 M_i
     */
    private double[][] computeSplineCoefficients(double[] values, double[] t) {
        int n = values.length;
        int numSegments = n - 1;

        // 计算步长 h_i = t_{i+1} - t_i
        double[] h = new double[numSegments];
        for (int i = 0; i < numSegments; i++) {
            h[i] = t[i + 1] - t[i];
        }

        // 构造三对角方程组求解二阶导数 M
        // 对于内部节点：λ_i * M_{i-1} + 2*M_i + μ_i * M_{i+1} = g_i
        double[] lower = new double[n - 2];  // 下对角线
        double[] main = new double[n - 2];   // 主对角线
        double[] upper = new double[n - 2];  // 上对角线
        double[] rhs = new double[n - 2];    // 右端项

        for (int i = 1; i <= n - 2; i++) {
            double lambda = h[i - 1] / (h[i - 1] + h[i]);
            double mu = h[i] / (h[i - 1] + h[i]);
            
            double dividedDiff1 = (values[i] - values[i - 1]) / h[i - 1];
            double dividedDiff2 = (values[i + 1] - values[i]) / h[i];
            double g = 6.0 * (dividedDiff2 - dividedDiff1) / (h[i - 1] + h[i]);

            if (i > 1) {
                lower[i - 2] = lambda;
            }
            main[i - 1] = 2.0;
            if (i < n - 2) {
                upper[i - 1] = mu;
            }
            rhs[i - 1] = g;
        }

        // 处理边界条件
        applyBoundaryConditions(lower, main, upper, rhs, h, values, t);

        // 求解三对角方程组得到 M_1, M_2, ..., M_{n-2}
        double[] M_interior = LinearSolver.thomasAlgorithm(lower, main, upper, rhs);

        // 完整的二阶导数序列
        double[] M = new double[n];
        System.arraycopy(M_interior, 0, M, 1, n - 2);

        // 根据边界条件设置 M_0 和 M_{n-1}
        setBoundarySecondDerivatives(M, h, values, t);

        // 计算每段样条的系数
        double[][] coefficients = new double[numSegments][4];
        for (int i = 0; i < numSegments; i++) {
            coefficients[i][0] = values[i];  // a_i
            coefficients[i][1] = (values[i + 1] - values[i]) / h[i] 
                               - h[i] * (2 * M[i] + M[i + 1]) / 6;  // b_i
            coefficients[i][2] = M[i] / 2;  // c_i
            coefficients[i][3] = (M[i + 1] - M[i]) / (6 * h[i]);  // d_i
        }

        return coefficients;
    }

    /**
     * 应用边界条件到方程组
     */
    private void applyBoundaryConditions(double[] lower, double[] main, double[] upper,
                                        double[] rhs, double[] h, double[] values, double[] t) {
        int n = values.length;

        switch (boundaryCondition) {
            case NATURAL:
                // 自然边界：M_0 = M_{n-1} = 0，无需修改方程组
                break;

            case CLAMPED:
                // 夹持边界：需要指定首尾一阶导数（这里假设为0，可根据需求修改）
                // 实际应用中应该通过构造函数传入
                double fPrimeStart = 0.0;
                double fPrimeEnd = 0.0;
                
                rhs[0] -= (h[0] / (h[0] + h[1])) * 
                         (6.0 * ((values[1] - values[0]) / h[0] - fPrimeStart) / h[0]);
                rhs[rhs.length - 1] -= (h[n - 2] / (h[n - 3] + h[n - 2])) *
                                      (6.0 * (fPrimeEnd - (values[n - 1] - values[n - 2]) / h[n - 2]) / h[n - 2]);
                break;

            case PARABOLIC:
                // 抛物端：M_0 = M_1, M_{n-1} = M_{n-2}
                rhs[0] -= lower[0];  // 简化处理
                rhs[rhs.length - 1] -= upper[upper.length - 1];
                break;
        }
    }

    /**
     * 设置边界的二阶导数
     */
    private void setBoundarySecondDerivatives(double[] M, double[] h, double[] values, double[] t) {
        int n = values.length;

        switch (boundaryCondition) {
            case NATURAL:
                M[0] = 0.0;
                M[n - 1] = 0.0;
                break;

            case CLAMPED:
                // 简化处理：假设边界一阶导数为0
                M[0] = 0.0;
                M[n - 1] = 0.0;
                break;

            case PARABOLIC:
                M[0] = M[1];
                M[n - 1] = M[n - 2];
                break;
        }
    }

    /**
     * 计算曲线上参数 t 处的点
     */
    public Point2D evaluate(double t) {
        if (t < knots[0] || t > knots[knots.length - 1]) {
            throw new IllegalArgumentException("参数 t 超出范围 [" + knots[0] + ", " + knots[knots.length - 1] + "]");
        }

        // 找到 t 所在的区间
        int segment = findSegment(t);
        
        double dt = t - knots[segment];
        
        // 使用Horner方法计算多项式值
        double x = evaluatePolynomial(xCoefficients[segment], dt);
        double y = evaluatePolynomial(yCoefficients[segment], dt);

        return new Point2D(x, y);
    }

    /**
     * 查找参数 t 所在的区间
     */
    private int findSegment(double t) {
        int n = knots.length;
        
        // 处理边界情况
        if (Math.abs(t - knots[n - 1]) < 1e-10) {
            return n - 2;
        }

        // 二分查找
        int left = 0, right = n - 2;
        while (left <= right) {
            int mid = (left + right) / 2;
            if (t >= knots[mid] && t < knots[mid + 1]) {
                return mid;
            } else if (t < knots[mid]) {
                right = mid - 1;
            } else {
                left = mid + 1;
            }
        }
        
        return n - 2;  // 默认返回最后一段
    }

    /**
     * Horner方法计算多项式值
     * P(dt) = a + b*dt + c*dt² + d*dt³
     */
    private double evaluatePolynomial(double[] coeffs, double dt) {
        // 从最高次项开始
        return coeffs[0] + dt * (coeffs[1] + dt * (coeffs[2] + dt * coeffs[3]));
    }

    /**
     * 离散化曲线为点集（用于绘制）
     */
    public List<Point2D> discretize(int numPoints) {
        List<Point2D> curve = new ArrayList<>();
        double tMin = knots[0];
        double tMax = knots[knots.length - 1];
        
        for (int i = 0; i < numPoints; i++) {
            double t = tMin + (tMax - tMin) * i / (numPoints - 1);
            curve.add(evaluate(t));
        }
        return curve;
    }

    /**
     * 验证C²连续性
     * 检查拼接点处的一阶和二阶导数是否连续
     */
    public boolean verifyC2Continuity(double tolerance) {
        int n = knots.length;
        
        for (int i = 1; i < n - 1; i++) {
            double t = knots[i];
            
            // 左段的导数
            double[] leftCoeffsX = xCoefficients[i - 1];
            double[] leftCoeffsY = yCoefficients[i - 1];
            double dtLeft = t - knots[i - 1];
            
            // 右段的导数
            double[] rightCoeffsX = xCoefficients[i];
            double[] rightCoeffsY = yCoefficients[i];
            double dtRight = 0.0;  // t = knots[i] 对应右段的起点
            
            // 一阶导数
            double dxLeft = leftCoeffsX[1] + dtLeft * (2 * leftCoeffsX[2] + 3 * leftCoeffsX[3] * dtLeft);
            double dyLeft = leftCoeffsY[1] + dtLeft * (2 * leftCoeffsY[2] + 3 * leftCoeffsY[3] * dtLeft);
            
            double dxRight = rightCoeffsX[1];
            double dyRight = rightCoeffsY[1];
            
            double firstDerivError = Math.sqrt(Math.pow(dxLeft - dxRight, 2) + 
                                              Math.pow(dyLeft - dyRight, 2));
            
            // 二阶导数
            double ddxLeft = 2 * leftCoeffsX[2] + 6 * leftCoeffsX[3] * dtLeft;
            double ddyLeft = 2 * leftCoeffsY[2] + 6 * leftCoeffsY[3] * dtLeft;
            
            double ddxRight = 2 * rightCoeffsX[2];
            double ddyRight = 2 * rightCoeffsY[2];
            
            double secondDerivError = Math.sqrt(Math.pow(ddxLeft - ddxRight, 2) + 
                                               Math.pow(ddyLeft - ddyRight, 2));
            
            if (firstDerivError > tolerance || secondDerivError > tolerance) {
                System.err.printf("节点 %d (t=%.4f) 处C²连续性验证失败:\n", i, t);
                System.err.printf("  一阶导数误差: %.6f\n", firstDerivError);
                System.err.printf("  二阶导数误差: %.6f\n", secondDerivError);
                return false;
            }
        }
        
        return true;
    }

    /**
     * 获取边界条件类型
     */
    public SplineBoundaryCondition getBoundaryCondition() {
        return boundaryCondition;
    }

    /**
     * 获取节点参数
     */
    public double[] getKnots() {
        return knots.clone();
    }
}
