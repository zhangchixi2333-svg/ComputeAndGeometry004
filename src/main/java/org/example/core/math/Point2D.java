package org.example.core.math;

/**
 * 二维点类
 * 用于表示曲线中的型值点和控制点
 */
public class Point2D {
    public final double x;
    public final double y;

    public Point2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * 计算两点之间的欧氏距离
     */
    public static double distance(Point2D p1, Point2D p2) {
        double dx = p1.x - p2.x;
        double dy = p1.y - p2.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String toString() {
        return String.format("(%.4f, %.4f)", x, y);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Point2D point2D = (Point2D) obj;
        return Math.abs(x - point2D.x) < 1e-6 && Math.abs(y - point2D.y) < 1e-6;
    }
}
