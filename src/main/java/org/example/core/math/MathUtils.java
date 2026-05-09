package org.example.core.math;

/**
 * 数学工具类
 * 提供组合数计算、阶乘等基础数学函数
 */
public class MathUtils {

    private static final double EPSILON = 1e-6;

    /**
     * 计算组合数 C(n, k)
     * 使用递推公式避免溢出：C(n,k) = C(n,k-1) * (n-k+1) / k
     */
    public static long combination(int n, int k) {
        if (k < 0 || k > n) {
            throw new IllegalArgumentException("Invalid combination: n=" + n + ", k=" + k);
        }
        if (k == 0 || k == n) {
            return 1;
        }
        
        // 利用对称性 C(n,k) = C(n,n-k)
        if (k > n - k) {
            k = n - k;
        }

        long result = 1;
        for (int i = 0; i < k; i++) {
            result = result * (n - i) / (i + 1);
        }
        return result;
    }

    /**
     * 计算阶乘 n!
     */
    public static long factorial(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Factorial not defined for negative numbers");
        }
        if (n <= 1) {
            return 1;
        }
        
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    /**
     * 浮点数相等判断（考虑精度误差）
     */
    public static boolean isEqual(double a, double b) {
        return Math.abs(a - b) < EPSILON;
    }

    /**
     * 浮点数是否接近零
     */
    public static boolean isZero(double value) {
        return Math.abs(value) < EPSILON;
    }
}
