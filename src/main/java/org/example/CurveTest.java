package org.example;

import org.example.core.curve.*;
import org.example.core.math.MathUtils;
import org.example.core.math.Point2D;
import org.example.core.parameter.ParameterizationMethod;
import org.example.core.parameter.Parameterizer;

import java.util.ArrayList;
import java.util.List;

/**
 * 曲线拟合算法测试程序
 * 验证各种曲线的正确性和性质
 */
public class CurveTest {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  GAMES102 曲线拟合算法测试");
        System.out.println("========================================\n");

        // 创建测试点集
        List<Point2D> testPoints = createTestPoints();
        
        // 测试1：参数化方法对比
        testParameterization(testPoints);
        
        // 测试2：多项式插值
        testPolynomialInterpolation(testPoints);
        
        // 测试3：拉格朗日插值
        testLagrangeInterpolation(testPoints);
        
        // 测试4：Bezier曲线
        testBezierCurve(testPoints);
        
        // 测试5：三次样条
        testCubicSpline(testPoints);
        
        // 测试6：数学工具验证
        testMathUtils();

        System.out.println("\n========================================");
        System.out.println("  所有测试完成！");
        System.out.println("========================================");
    }

    /**
     * 创建测试点集（波浪形）
     */
    private static List<Point2D> createTestPoints() {
        List<Point2D> points = new ArrayList<>();
        points.add(new Point2D(0.0, 0.0));
        points.add(new Point2D(1.0, 2.0));
        points.add(new Point2D(2.0, 1.5));
        points.add(new Point2D(3.0, 3.0));
        points.add(new Point2D(4.0, 2.5));
        points.add(new Point2D(5.0, 4.0));
        return points;
    }

    /**
     * 测试1：参数化方法对比
     */
    private static void testParameterization(List<Point2D> points) {
        System.out.println("【测试1】参数化方法对比");
        System.out.println("----------------------------------------");

        for (ParameterizationMethod method : ParameterizationMethod.values()) {
            double[] params = Parameterizer.parameterize(points, method);
            
            System.out.printf("%-12s: ", method.getDisplayName());
            for (double t : params) {
                System.out.printf("%.4f ", t);
            }
            System.out.println();
        }
        System.out.println();
    }

    /**
     * 测试2：多项式插值
     */
    private static void testPolynomialInterpolation(List<Point2D> points) {
        System.out.println("【测试2】多项式插值（幂基方法）");
        System.out.println("----------------------------------------");

        try {
            double[] params = Parameterizer.parameterize(points, ParameterizationMethod.CHORD_LENGTH);
            PolynomialInterpolation poly = new PolynomialInterpolation(points, params);

            System.out.println("多项式次数: " + poly.getDegree());
            System.out.println("X系数: ");
            printArray(poly.getCoefficientsX());
            System.out.println("Y系数: ");
            printArray(poly.getCoefficientsY());

            // 验证插值性质
            System.out.println("\n验证插值点:");
            for (int i = 0; i < points.size(); i++) {
                Point2D evaluated = poly.evaluate(params[i]);
                Point2D expected = points.get(i);
                double error = Point2D.distance(evaluated, expected);
                System.out.printf("  点%d: 计算=%s, 期望=%s, 误差=%.6f %s\n",
                    i, evaluated, expected, error, 
                    error < 1e-6 ? "✓" : "✗");
            }
        } catch (Exception e) {
            System.err.println("错误: " + e.getMessage());
        }
        System.out.println();
    }

    /**
     * 测试3：拉格朗日插值
     */
    private static void testLagrangeInterpolation(List<Point2D> points) {
        System.out.println("【测试3】拉格朗日插值");
        System.out.println("----------------------------------------");

        double[] params = Parameterizer.parameterize(points, ParameterizationMethod.CHORD_LENGTH);
        LagrangeInterpolation lagrange = new LagrangeInterpolation(points, params);

        // 验证插值性质
        boolean passed = lagrange.verifyInterpolation(1e-6);
        System.out.println("插值验证: " + (passed ? "通过 ✓" : "失败 ✗"));

        // 离散化
        List<Point2D> curve = lagrange.discretize(10);
        System.out.println("离散化点数: " + curve.size());
        System.out.println();
    }

    /**
     * 测试4：Bezier曲线
     */
    private static void testBezierCurve(List<Point2D> points) {
        System.out.println("【测试4】Bezier曲线");
        System.out.println("----------------------------------------");

        BezierCurve bezier = new BezierCurve(points);
        System.out.println("控制点数: " + points.size());
        System.out.println("曲线次数: " + bezier.getDegree());

        // 验证Bernstein基性质
        bezier.verifyBernsteinProperties(0.5);

        // 验证端点性质
        bezier.verifyEndpointProperty();

        // 验证两种方法的一致性
        boolean consistent = bezier.verifyConsistency(0.3, 1e-6);
        System.out.println("\nBernstein vs de Casteljau一致性: " + (consistent ? "通过 ✓" : "失败 ✗"));

        // 离散化
        List<Point2D> curve = bezier.discretize(10);
        System.out.println("离散化点数: " + curve.size());
        System.out.println();
    }

    /**
     * 测试5：三次样条
     */
    private static void testCubicSpline(List<Point2D> points) {
        System.out.println("【测试5】三次样条曲线");
        System.out.println("----------------------------------------");

        double[] params = Parameterizer.parameterize(points, ParameterizationMethod.CHORD_LENGTH);
        
        for (SplineBoundaryCondition condition : SplineBoundaryCondition.values()) {
            System.out.println("\n边界条件: " + condition.getDescription());
            
            try {
                CubicSpline spline = new CubicSpline(points, params, condition);
                
                // 验证C²连续性
                boolean c2Continuous = spline.verifyC2Continuity(1e-6);
                System.out.println("C²连续性验证: " + (c2Continuous ? "通过 ✓" : "失败 ✗"));

                // 验证插值性质
                System.out.println("验证插值点:");
                boolean interpolationPassed = true;
                for (int i = 0; i < points.size(); i++) {
                    Point2D evaluated = spline.evaluate(params[i]);
                    Point2D expected = points.get(i);
                    double error = Point2D.distance(evaluated, expected);
                    
                    if (error > 1e-6) {
                        interpolationPassed = false;
                        System.out.printf("  点%d: 误差=%.6f ✗\n", i, error);
                    }
                }
                if (interpolationPassed) {
                    System.out.println("  所有插值点通过 ✓");
                }

                // 离散化
                List<Point2D> curve = spline.discretize(10);
                System.out.println("离散化点数: " + curve.size());
                
            } catch (Exception e) {
                System.err.println("  错误: " + e.getMessage());
            }
        }
        System.out.println();
    }

    /**
     * 测试6：数学工具验证
     */
    private static void testMathUtils() {
        System.out.println("【测试6】数学工具验证");
        System.out.println("----------------------------------------");

        // 组合数测试
        System.out.println("组合数 C(5,2) = " + MathUtils.combination(5, 2) + " (应为10)");
        System.out.println("组合数 C(10,3) = " + MathUtils.combination(10, 3) + " (应为120)");

        // 阶乘测试
        System.out.println("阶乘 5! = " + MathUtils.factorial(5) + " (应为120)");
        System.out.println("阶乘 10! = " + MathUtils.factorial(10) + " (应为3628800)");

        // 浮点数比较
        System.out.println("isEqual(1.0, 1.0+1e-7) = " + MathUtils.isEqual(1.0, 1.0 + 1e-7));
        System.out.println("isZero(1e-7) = " + MathUtils.isZero(1e-7));

        System.out.println();
    }

    /**
     * 打印数组
     */
    private static void printArray(double[] arr) {
        System.out.print("  [");
        for (int i = 0; i < arr.length; i++) {
            System.out.printf("%.6f", arr[i]);
            if (i < arr.length - 1) {
                System.out.print(", ");
            }
        }
        System.out.println("]");
    }
}
