package org.example.core.parameter;

import org.example.core.math.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * 参数化计算器
 * 实现四种点列参数化方法（严格按GAMES102课件公式）
 */
public class Parameterizer {

    /**
     * 根据指定方法对型值点进行参数化
     * 
     * @param points 型值点序列
     * @param method 参数化方法
     * @return 参数值数组 t_i ∈ [0, 1]
     */
    public static double[] parameterize(List<Point2D> points, ParameterizationMethod method) {
        if (points == null || points.size() < 2) {
            throw new IllegalArgumentException("至少需要2个点进行参数化");
        }

        int n = points.size();
        double[] parameters = new double[n];

        switch (method) {
            case UNIFORM:
                parameters = uniformParameterization(n);
                break;
            case CHORD_LENGTH:
                parameters = chordLengthParameterization(points);
                break;
            case CENTRIPETAL:
                parameters = centripetalParameterization(points);
                break;
            case FOLEY:
                parameters = foleyParameterization(points);
                break;
            default:
                throw new IllegalArgumentException("未知的参数化方法: " + method);
        }

        // 归一化到 [0, 1]
        return normalize(parameters);
    }

    /**
     * 均匀参数化
     * t_i = i / (n-1), i = 0, 1, ..., n-1
     */
    private static double[] uniformParameterization(int n) {
        double[] t = new double[n];
        for (int i = 0; i < n; i++) {
            t[i] = (double) i / (n - 1);
        }
        return t;
    }

    /**
     * 弦长参数化
     * t_0 = 0, t_i = t_{i-1} + |P_i - P_{i-1}| / L, 其中 L 为总弦长
     */
    private static double[] chordLengthParameterization(List<Point2D> points) {
        int n = points.size();
        double[] t = new double[n];
        t[0] = 0.0;

        // 计算累积弦长
        double totalLength = 0.0;
        for (int i = 1; i < n; i++) {
            double distance = Point2D.distance(points.get(i - 1), points.get(i));
            totalLength += distance;
            t[i] = totalLength;
        }

        // 如果总长度为0（所有点重合），退化为均匀参数化
        if (totalLength < 1e-10) {
            return uniformParameterization(n);
        }

        return t;
    }

    /**
     * 向心参数化
     * t_0 = 0, t_i = t_{i-1} + sqrt(|P_i - P_{i-1}|) / L, 其中 L 为总长度
     * 特点：对尖角和急转弯更敏感，能更好地保持曲线形状
     */
    private static double[] centripetalParameterization(List<Point2D> points) {
        int n = points.size();
        double[] t = new double[n];
        t[0] = 0.0;

        // 计算累积向心长度（距离的平方根）
        double totalLength = 0.0;
        for (int i = 1; i < n; i++) {
            double distance = Point2D.distance(points.get(i - 1), points.get(i));
            totalLength += Math.sqrt(distance);
            t[i] = totalLength;
        }

        // 如果总长度为0，退化为均匀参数化
        if (totalLength < 1e-10) {
            return uniformParameterization(n);
        }

        return t;
    }

    /**
     * Foley参数化
     * 考虑相邻弦长的角度变化，对曲率变化大的区域分配更多参数空间
     * t_i = t_{i-1} + (|P_i - P_{i-1}| * (1 + cos(θ_i))) / L
     * 其中 θ_i 是向量 P_{i-1}P_i 和 P_iP_{i+1} 的夹角
     */
    private static double[] foleyParameterization(List<Point2D> points) {
        int n = points.size();
        double[] t = new double[n];
        t[0] = 0.0;

        if (n == 2) {
            // 只有两个点时，退化为弦长参数化
            t[1] = Point2D.distance(points.get(0), points.get(1));
            return normalize(t);
        }

        // 计算每个区间的Foley权重
        double[] weights = new double[n - 1];
        for (int i = 0; i < n - 1; i++) {
            double dist = Point2D.distance(points.get(i), points.get(i + 1));
            
            // 计算角度因子
            double angleFactor = 1.0;
            if (i > 0 && i < n - 2) {
                // 计算前后两段弦的夹角余弦
                double cosTheta = calculateCosineAngle(
                    points.get(i - 1), points.get(i), points.get(i + 1)
                );
                // Foley公式：权重 = 距离 * (1 + |cos(θ)|)
                angleFactor = 1.0 + Math.abs(cosTheta);
            }
            
            weights[i] = dist * angleFactor;
        }

        // 累积权重
        double totalWeight = 0.0;
        for (int i = 1; i < n; i++) {
            totalWeight += weights[i - 1];
            t[i] = totalWeight;
        }

        // 如果总权重为0，退化为均匀参数化
        if (totalWeight < 1e-10) {
            return uniformParameterization(n);
        }

        return t;
    }

    /**
     * 计算三点构成的夹角的余弦值
     * ∠P1P2P3 的余弦
     */
    private static double calculateCosineAngle(Point2D p1, Point2D p2, Point2D p3) {
        // 向量 P2->P1 和 P2->P3
        double v1x = p1.x - p2.x;
        double v1y = p1.y - p2.y;
        double v2x = p3.x - p2.x;
        double v2y = p3.y - p2.y;

        // 点积
        double dotProduct = v1x * v2x + v1y * v2y;
        
        // 模长
        double len1 = Math.sqrt(v1x * v1x + v1y * v1y);
        double len2 = Math.sqrt(v2x * v2x + v2y * v2y);

        // 避免除以零
        if (len1 < 1e-10 || len2 < 1e-10) {
            return 1.0;
        }

        // 余弦值
        double cosTheta = dotProduct / (len1 * len2);
        
        // 限制在 [-1, 1] 范围内（防止浮点误差）
        return Math.max(-1.0, Math.min(1.0, cosTheta));
    }

    /**
     * 归一化参数到 [0, 1] 区间
     */
    private static double[] normalize(double[] t) {
        int n = t.length;
        double min = t[0];
        double max = t[n - 1];
        
        double range = max - min;
        if (range < 1e-10) {
            // 如果范围为0，返回均匀分布
            return uniformParameterization(n);
        }

        double[] normalized = new double[n];
        for (int i = 0; i < n; i++) {
            normalized[i] = (t[i] - min) / range;
        }
        
        // 确保端点精确为 0 和 1
        normalized[0] = 0.0;
        normalized[n - 1] = 1.0;
        
        return normalized;
    }
}
