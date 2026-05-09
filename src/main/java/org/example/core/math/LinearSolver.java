package org.example.core.math;

/**
 * 线性代数求解器
 * 实现高斯消元法（带选主元）求解线性方程组 Ax = b
 */
public class LinearSolver {

    private static final double EPSILON = 1e-10;

    /**
     * 高斯消元法求解线性方程组 Ax = b（列主元消去法）
     * 
     * @param A 系数矩阵（n×n），会被修改
     * @param b 右端向量（n维），会被修改
     * @return 解向量 x
     * @throws RuntimeException 当矩阵奇异时
     */
    public static double[] gaussianElimination(double[][] A, double[] b) {
        int n = b.length;
        
        // 增广矩阵 [A|b]
        double[][] augmented = new double[n][n + 1];
        for (int i = 0; i < n; i++) {
            System.arraycopy(A[i], 0, augmented[i], 0, n);
            augmented[i][n] = b[i];
        }

        // 前向消元（列主元）
        for (int col = 0; col < n; col++) {
            // 选主元：找到当前列绝对值最大的行
            int maxRow = col;
            double maxValue = Math.abs(augmented[col][col]);
            for (int row = col + 1; row < n; row++) {
                if (Math.abs(augmented[row][col]) > maxValue) {
                    maxValue = Math.abs(augmented[row][col]);
                    maxRow = row;
                }
            }

            // 检查矩阵是否奇异
            if (maxValue < EPSILON) {
                throw new RuntimeException("Matrix is singular or nearly singular at column " + col);
            }

            // 交换行
            if (maxRow != col) {
                double[] temp = augmented[col];
                augmented[col] = augmented[maxRow];
                augmented[maxRow] = temp;
            }

            // 消元
            for (int row = col + 1; row < n; row++) {
                double factor = augmented[row][col] / augmented[col][col];
                for (int j = col; j <= n; j++) {
                    augmented[row][j] -= factor * augmented[col][j];
                }
            }
        }

        // 回代求解
        double[] x = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double sum = augmented[i][n];
            for (int j = i + 1; j < n; j++) {
                sum -= augmented[i][j] * x[j];
            }
            x[i] = sum / augmented[i][i];
        }

        return x;
    }

    /**
     * 追赶法求解三对角方程组（Thomas Algorithm）
     * 适用于三次样条等需要求解三对角矩阵的场景
     * 
     * @param lower 下对角线元素（长度为n-1）
     * @param main  主对角线元素（长度为n）
     * @param upper 上对角线元素（长度为n-1）
     * @param rhs   右端向量（长度为n）
     * @return 解向量 x
     */
    public static double[] thomasAlgorithm(double[] lower, double[] main, double[] upper, double[] rhs) {
        int n = rhs.length;
        double[] cPrime = new double[n];
        double[] dPrime = new double[n];
        double[] x = new double[n];

        // 第一步：初始化
        cPrime[0] = upper[0] / main[0];
        dPrime[0] = rhs[0] / main[0];

        // 第二步：前向消元
        for (int i = 1; i < n - 1; i++) {
            double denominator = main[i] - lower[i - 1] * cPrime[i - 1];
            cPrime[i] = upper[i] / denominator;
            dPrime[i] = (rhs[i] - lower[i - 1] * dPrime[i - 1]) / denominator;
        }
        dPrime[n - 1] = (rhs[n - 1] - lower[n - 2] * dPrime[n - 2]) / 
                        (main[n - 1] - lower[n - 2] * cPrime[n - 2]);

        // 第三步：回代
        x[n - 1] = dPrime[n - 1];
        for (int i = n - 2; i >= 0; i--) {
            x[i] = dPrime[i] - cPrime[i] * x[i + 1];
        }

        return x;
    }

    /**
     * 构造Vandermonde矩阵
     * V[i][j] = x_i^j，其中 i,j = 0,1,...,n-1
     */
    public static double[][] createVandermondeMatrix(double[] x) {
        int n = x.length;
        double[][] V = new double[n][n];
        for (int i = 0; i < n; i++) {
            double xi = 1.0;
            for (int j = 0; j < n; j++) {
                V[i][j] = xi;
                xi *= x[i];
            }
        }
        return V;
    }
}
