package org.example.ui;

import org.example.core.curve.*;
import org.example.core.math.Point2D;
import org.example.core.parameter.ParameterizationMethod;
import org.example.core.parameter.Parameterizer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 曲线拟合可视化界面
 * 基于Swing实现，支持多种曲线类型和参数化方法的对比
 */
public class CurveVisualization extends JPanel {

    // 示例点集（可根据需要修改）
    private static final List<Point2D> EXAMPLE_POINTS = createExamplePoints();
    
    private CurveType currentCurveType = CurveType.BEZIER;
    private ParameterizationMethod currentParamMethod = ParameterizationMethod.CHORD_LENGTH;
    private SplineBoundaryCondition currentBoundaryCondition = SplineBoundaryCondition.NATURAL;
    
    private List<Point2D> curvePoints = new ArrayList<>();
    private List<Point2D> controlPoints = new ArrayList<>(EXAMPLE_POINTS);
    
    // 动画相关
    private double animationProgress = 0.0;  // 动画进度 0-1
    private boolean isAnimating = false;
    private long animationStartTime = 0;
    private int animationDuration = 2000;  // 2秒动画
    
    // 视图变换
    private double scale = 50.0;  // 缩放比例
    private double offsetX = 100.0;  // X偏移
    private double offsetY = 400.0;  // Y偏移（注意：屏幕坐标Y轴向下）
    
    private boolean showControlPolygon = true;
    private boolean showDataPoints = true;
    private boolean showGrid = true;
    private boolean showAxes = true;
    private boolean showTangentVectors = false;  // 显示切向量
    private boolean showCurvature = false;  // 显示曲率

    public CurveVisualization() {
        setPreferredSize(new Dimension(1200, 800));
        setBackground(Color.WHITE);
        
        // 鼠标交互
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // 添加控制点
                Point2D worldPos = screenToWorld(e.getX(), e.getY());
                controlPoints.add(worldPos);
                updateCurve();
                repaint();
            }
        });

        // 滚轮缩放
        addMouseWheelListener(e -> {
            double factor = e.getWheelRotation() < 0 ? 1.1 : 0.9;
            scale *= factor;
            scale = Math.max(10.0, Math.min(200.0, scale));
            repaint();
        });
        
        // 鼠标拖拽平移
        addMouseListener(new MouseAdapter() {
            private Point lastPoint;
            
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    lastPoint = e.getPoint();
                } else {
                    // 添加控制点
                    Point2D worldPos = screenToWorld(e.getX(), e.getY());
                    controlPoints.add(worldPos);
                    startAnimation();
                    updateCurve();
                    repaint();
                }
            }
            
            @Override
            public void mouseDragged(MouseEvent e) {
                if (lastPoint != null) {
                    int dx = e.getX() - lastPoint.x;
                    int dy = e.getY() - lastPoint.y;
                    offsetX += dx;
                    offsetY += dy;
                    lastPoint = e.getPoint();
                    repaint();
                }
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                lastPoint = null;
            }
        });
        
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    // 已在MouseListener中处理
                }
            }
        });

        // 初始化曲线
        updateCurve();
    }

    /**
     * 创建示例点集
     */
    private static List<Point2D> createExamplePoints() {
        List<Point2D> points = new ArrayList<>();
        // 创建一个波浪形点集
        points.add(new Point2D(0.0, 0.0));
        points.add(new Point2D(1.0, 2.0));
        points.add(new Point2D(2.0, 1.5));
        points.add(new Point2D(3.0, 3.0));
        points.add(new Point2D(4.0, 2.5));
        points.add(new Point2D(5.0, 4.0));
        points.add(new Point2D(6.0, 3.5));
        points.add(new Point2D(7.0, 5.0));
        return points;
    }

    /**
     * 更新曲线计算
     */
    private void updateCurve() {
        if (controlPoints.size() < 2) {
            curvePoints.clear();
            return;
        }

        try {
            switch (currentCurveType) {
                case POLYNOMIAL:
                    updatePolynomialCurve();
                    break;
                case LAGRANGE:
                    updateLagrangeCurve();
                    break;
                case BEZIER:
                    updateBezierCurve();
                    break;
                case CUBIC_SPLINE:
                    updateCubicSplineCurve();
                    break;
            }
        } catch (Exception e) {
            System.err.println("曲线计算错误: " + e.getMessage());
            curvePoints.clear();
        }
    }

    private void updatePolynomialCurve() {
        double[] params = Parameterizer.parameterize(controlPoints, currentParamMethod);
        PolynomialInterpolation poly = new PolynomialInterpolation(controlPoints, params);
        curvePoints = poly.discretize(200);
    }

    private void updateLagrangeCurve() {
        double[] params = Parameterizer.parameterize(controlPoints, currentParamMethod);
        LagrangeInterpolation lagrange = new LagrangeInterpolation(controlPoints, params);
        curvePoints = lagrange.discretize(200);
    }

    private void updateBezierCurve() {
        BezierCurve bezier = new BezierCurve(controlPoints);
        curvePoints = bezier.discretize(200);
    }

    private void updateCubicSplineCurve() {
        if (controlPoints.size() < 3) {
            curvePoints.clear();
            return;
        }
        double[] params = Parameterizer.parameterize(controlPoints, currentParamMethod);
        CubicSpline spline = new CubicSpline(controlPoints, params, currentBoundaryCondition);
        curvePoints = spline.discretize(200);
    }

    /**
     * 启动动画
     */
    private void startAnimation() {
        isAnimating = true;
        animationProgress = 0.0;
        animationStartTime = System.currentTimeMillis();
        
        Timer timer = new Timer(16, e -> {  // ~60 FPS
            long elapsed = System.currentTimeMillis() - animationStartTime;
            animationProgress = Math.min(1.0, (double) elapsed / animationDuration);
            
            // 使用缓动函数
            animationProgress = easeInOutCubic(animationProgress);
            
            if (animationProgress >= 1.0) {
                isAnimating = false;
                ((Timer) e.getSource()).stop();
            }
            
            repaint();
        });
        timer.start();
    }
    
    /**
     * 缓动函数 - 三次缓入缓出
     */
    private double easeInOutCubic(double t) {
        return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // 绘制渐变背景
        drawGradientBackground(g2d);

        // 绘制网格
        if (showGrid) {
            drawGrid(g2d);
        }

        // 绘制坐标轴
        if (showAxes) {
            drawAxes(g2d);
        }

        // 绘制控制多边形
        if (showControlPolygon && controlPoints.size() > 1) {
            drawControlPolygon(g2d);
        }

        // 绘制数据点
        if (showDataPoints) {
            drawDataPoints(g2d);
        }

        // 绘制曲线（带动画效果）
        if (!curvePoints.isEmpty()) {
            drawCurveWithAnimation(g2d);
        }
        
        // 绘制切向量
        if (showTangentVectors && !curvePoints.isEmpty()) {
            drawTangentVectors(g2d);
        }
        
        // 绘制曲率
        if (showCurvature && !curvePoints.isEmpty()) {
            drawCurvatureVisualization(g2d);
        }

        // 绘制信息面板
        drawInfoPanel(g2d);
        
        // 绘制动画进度条
        if (isAnimating) {
            drawProgressBar(g2d);
        }
    }

    /**
     * 绘制渐变背景
     */
    private void drawGradientBackground(Graphics2D g2d) {
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(245, 247, 250),
            0, getHeight(), new Color(230, 235, 240)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }

    /**
     * 绘制网格
     */
    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(new Color(200, 210, 220, 100));
        g2d.setStroke(new BasicStroke(1));

        // 垂直线
        for (int x = 0; x < getWidth(); x += scale) {
            g2d.drawLine(x, 0, x, getHeight());
        }

        // 水平线
        for (int y = 0; y < getHeight(); y += scale) {
            g2d.drawLine(0, y, getWidth(), y);
        }
    }

    /**
     * 绘制坐标轴
     */
    private void drawAxes(Graphics2D g2d) {
        g2d.setColor(new Color(50, 50, 50));
        g2d.setStroke(new BasicStroke(2.5f));

        int originX = (int) offsetX;
        int originY = (int) offsetY;

        // X轴
        g2d.drawLine(0, originY, getWidth(), originY);
        // Y轴
        g2d.drawLine(originX, 0, originX, getHeight());

        // 箭头 - X轴
        int[] xArrowX = {getWidth()-12, getWidth(), getWidth()-12};
        int[] xArrowY = {originY-6, originY, originY+6};
        g2d.fillPolygon(xArrowX, xArrowY, 3);
        
        // 箭头 - Y轴
        int[] yArrowX = {originX-6, originX, originX+6};
        int[] yArrowY = {12, 0, 12};
        g2d.fillPolygon(yArrowX, yArrowY, 3);
        
        // 标签
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 14));
        g2d.drawString("X", getWidth()-20, originY-10);
        g2d.drawString("Y", originX+10, 20);
        g2d.drawString("O", originX-15, originY+20);
    }

    /**
     * 绘制控制多边形（带渐变效果）
     */
    private void drawControlPolygon(Graphics2D g2d) {
        // 绘制连线
        g2d.setColor(new Color(100, 150, 255, 150));
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 
                                      0, new float[]{8, 4}, 0));

        for (int i = 0; i < controlPoints.size() - 1; i++) {
            Point p1 = worldToScreen(controlPoints.get(i));
            Point p2 = worldToScreen(controlPoints.get(i + 1));
            g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
        
        // 绘制顶点编号
        g2d.setFont(new Font("Arial", Font.BOLD, 11));
        g2d.setColor(new Color(80, 80, 80));
        for (int i = 0; i < controlPoints.size(); i++) {
            Point p = worldToScreen(controlPoints.get(i));
            g2d.drawString("P" + i, p.x + 8, p.y - 8);
        }
    }

    /**
     * 绘制数据点（带光晕效果）
     */
    private void drawDataPoints(Graphics2D g2d) {
        int radius = 6;

        for (Point2D point : controlPoints) {
            Point p = worldToScreen(point);
            
            // 外圈光晕
            g2d.setColor(new Color(255, 100, 100, 80));
            g2d.fillOval(p.x - radius - 2, p.y - radius - 2, 2 * (radius + 2), 2 * (radius + 2));
            
            // 内圈实心
            g2d.setColor(new Color(255, 50, 50));
            g2d.fillOval(p.x - radius, p.y - radius, 2 * radius, 2 * radius);
            
            // 边框
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(p.x - radius, p.y - radius, 2 * radius, 2 * radius);
        }
    }

    /**
     * 绘制曲线（带动画效果）
     */
    private void drawCurveWithAnimation(Graphics2D g2d) {
        // 计算当前应该绘制的点数
        int maxPoints = curvePoints.size();
        int currentPoints = isAnimating ? (int)(maxPoints * animationProgress) : maxPoints;
        
        if (currentPoints < 2) return;
        
        // 创建渐变色
        Color startColor = new Color(0, 200, 100);
        Color endColor = new Color(0, 150, 255);
        
        // 分段绘制，每段使用不同颜色
        g2d.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        for (int i = 0; i < currentPoints - 1; i++) {
            Point p1 = worldToScreen(curvePoints.get(i));
            Point p2 = worldToScreen(curvePoints.get(i + 1));
            
            // 计算颜色渐变
            float ratio = (float)i / (currentPoints - 1);
            int r = (int)(startColor.getRed() * (1 - ratio) + endColor.getRed() * ratio);
            int g = (int)(startColor.getGreen() * (1 - ratio) + endColor.getGreen() * ratio);
            int b = (int)(startColor.getBlue() * (1 - ratio) + endColor.getBlue() * ratio);
            
            g2d.setColor(new Color(r, g, b, 220));
            g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
        
        // 绘制发光效果
        if (!isAnimating) {
            g2d.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.setColor(new Color(0, 180, 150, 40));
            
            for (int i = 0; i < maxPoints - 1; i++) {
                Point p1 = worldToScreen(curvePoints.get(i));
                Point p2 = worldToScreen(curvePoints.get(i + 1));
                g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
            }
        }
    }
    
    /**
     * 绘制切向量
     */
    private void drawTangentVectors(Graphics2D g2d) {
        g2d.setColor(new Color(255, 165, 0, 180));
        g2d.setStroke(new BasicStroke(2));
        
        int step = Math.max(1, curvePoints.size() / 15);  // 最多显示15个向量
        
        for (int i = 0; i < curvePoints.size(); i += step) {
            Point2D p = curvePoints.get(i);
            Point screenP = worldToScreen(p);
            
            // 数值微分计算切向量
            double dt = 0.001;
            double t = (double)i / (curvePoints.size() - 1);
            Point2D pNext = evaluateCurveAt(t + dt);
            
            double dx = (pNext.x - p.x) / dt;
            double dy = (pNext.y - p.y) / dt;
            
            // 归一化并缩放
            double len = Math.sqrt(dx * dx + dy * dy);
            if (len > 1e-6) {
                double scale = 30.0 / len;
                dx *= scale;
                dy *= scale;
                
                int endX = (int)(screenP.x + dx);
                int endY = (int)(screenP.y - dy);  // Y轴翻转
                
                g2d.drawLine(screenP.x, screenP.y, endX, endY);
                
                // 箭头
                double angle = Math.atan2(-dy, dx);
                int arrowLen = 8;
                int[] arrowX = {
                    endX,
                    (int)(endX - arrowLen * Math.cos(angle - Math.PI / 6)),
                    (int)(endX - arrowLen * Math.cos(angle + Math.PI / 6))
                };
                int[] arrowY = {
                    endY,
                    (int)(endY - arrowLen * Math.sin(angle - Math.PI / 6)),
                    (int)(endY - arrowLen * Math.sin(angle + Math.PI / 6))
                };
                g2d.fillPolygon(arrowX, arrowY, 3);
            }
        }
    }
    
    /**
     * 在参数t处评估曲线
     */
    private Point2D evaluateCurveAt(double t) {
        if (t < 0) t = 0;
        if (t > 1) t = 1;
        
        int index = (int)(t * (curvePoints.size() - 1));
        if (index >= curvePoints.size()) index = curvePoints.size() - 1;
        
        return curvePoints.get(index);
    }
    
    /**
     * 绘制曲率可视化
     */
    private void drawCurvatureVisualization(Graphics2D g2d) {
        int barHeight = 50;
        int baseY = getHeight() - 60;
        
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        g2d.setColor(Color.BLACK);
        g2d.drawString("曲率分析", 10, baseY - 10);
        
        // 绘制基线
        g2d.setColor(Color.GRAY);
        g2d.setStroke(new BasicStroke(1));
        g2d.drawLine(10, baseY, getWidth() - 10, baseY);
        
        // 计算并绘制曲率柱状图
        int numBars = Math.min(50, curvePoints.size());
        int barWidth = (getWidth() - 20) / numBars;
        
        double maxCurvature = 0;
        double[] curvatures = new double[numBars];
        
        // 计算曲率
        for (int i = 1; i < numBars - 1; i++) {
            int idx = i * curvePoints.size() / numBars;
            Point2D pPrev = curvePoints.get(Math.max(0, idx - 1));
            Point2D pCurr = curvePoints.get(idx);
            Point2D pNext = curvePoints.get(Math.min(curvePoints.size() - 1, idx + 1));
            
            // 数值计算曲率
            double dx1 = pCurr.x - pPrev.x;
            double dy1 = pCurr.y - pPrev.y;
            double dx2 = pNext.x - pCurr.x;
            double dy2 = pNext.y - pCurr.y;
            
            double curvature = Math.abs(dx1 * dy2 - dy1 * dx2) /
                             Math.pow(dx1 * dx1 + dy1 * dy1, 1.5);
            
            curvatures[i] = curvature;
            maxCurvature = Math.max(maxCurvature, curvature);
        }
        
        // 绘制柱状图
        for (int i = 1; i < numBars - 1; i++) {
            if (maxCurvature > 1e-10) {
                int height = (int)(curvatures[i] / maxCurvature * barHeight);
                
                // 颜色根据曲率大小变化
                float hue = 0.3f * (1 - (float)(curvatures[i] / maxCurvature));
                g2d.setColor(Color.getHSBColor(hue, 0.8f, 0.9f));
                
                g2d.fillRect(10 + i * barWidth, baseY - height, barWidth - 1, height);
            }
        }
    }
    
    /**
     * 绘制进度条
     */
    private void drawProgressBar(Graphics2D g2d) {
        int barWidth = 300;
        int barHeight = 8;
        int x = (getWidth() - barWidth) / 2;
        int y = 30;
        
        // 背景
        g2d.setColor(new Color(200, 200, 200, 150));
        g2d.fillRoundRect(x, y, barWidth, barHeight, 4, 4);
        
        // 进度
        GradientPaint gradient = new GradientPaint(
            x, y, new Color(0, 150, 255),
            x + barWidth, y, new Color(0, 200, 100)
        );
        g2d.setPaint(gradient);
        g2d.fillRoundRect(x, y, (int)(barWidth * animationProgress), barHeight, 4, 4);
        
        // 边框
        g2d.setColor(new Color(100, 100, 100, 150));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawRoundRect(x, y, barWidth, barHeight, 4, 4);
        
        // 文字
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 13));
        g2d.setColor(Color.WHITE);
        String percent = String.format("%.0f%%", animationProgress * 100);
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(percent);
        g2d.drawString(percent, x + (barWidth - textWidth) / 2, y + barHeight - 1);
    }

    /**
     * 绘制信息面板
     */
    private void drawInfoPanel(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        int x = 10;
        int y = 20;
        int lineHeight = 20;

        g2d.drawString("当前曲线类型: " + currentCurveType.getDescription(), x, y);
        y += lineHeight;
        g2d.drawString("参数化方法: " + currentParamMethod.getDisplayName(), x, y);
        y += lineHeight;
        g2d.drawString("控制点数量: " + controlPoints.size(), x, y);
        y += lineHeight;
        g2d.drawString("缩放比例: " + String.format("%.1f", scale), x, y);
        y += lineHeight * 2;
        g2d.drawString("操作说明:", x, y);
        y += lineHeight;
        g2d.drawString("  - 点击空白处添加控制点", x, y);
        y += lineHeight;
        g2d.drawString("  - 鼠标滚轮缩放", x, y);
        y += lineHeight;
        g2d.drawString("  - 使用右侧面板切换曲线类型", x, y);
    }

    /**
     * 世界坐标转屏幕坐标
     */
    private Point worldToScreen(Point2D world) {
        int screenX = (int) (offsetX + world.x * scale);
        int screenY = (int) (offsetY - world.y * scale);  // Y轴翻转
        return new Point(screenX, screenY);
    }

    /**
     * 屏幕坐标转世界坐标
     */
    private Point2D screenToWorld(int screenX, int screenY) {
        double worldX = (screenX - offsetX) / scale;
        double worldY = -(screenY - offsetY) / scale;  // Y轴翻转
        return new Point2D(worldX, worldY);
    }

    /**
     * 设置当前曲线类型
     */
    public void setCurrentCurveType(CurveType type) {
        this.currentCurveType = type;
        updateCurve();
        repaint();
    }

    /**
     * 设置参数化方法
     */
    public void setParameterizationMethod(ParameterizationMethod method) {
        this.currentParamMethod = method;
        updateCurve();
        startAnimation();
        repaint();
    }
    
    /**
     * 切换网格显示
     */
    public void toggleGrid() {
        showGrid = !showGrid;
        repaint();
    }
    
    /**
     * 切换坐标轴显示
     */
    public void toggleAxes() {
        showAxes = !showAxes;
        repaint();
    }
    
    /**
     * 切换切向量显示
     */
    public void toggleTangentVectors() {
        showTangentVectors = !showTangentVectors;
        repaint();
    }
    
    /**
     * 切换曲率显示
     */
    public void toggleCurvature() {
        showCurvature = !showCurvature;
        repaint();
    }
    
    /**
     * 重播动画
     */
    public void replayAnimation() {
        if (!curvePoints.isEmpty()) {
            startAnimation();
        }
    }

    /**
     * 清除所有控制点
     */
    public void clearPoints() {
        controlPoints.clear();
        curvePoints.clear();
        repaint();
    }
    
    /**
     * 获取控制点列表（用于演示控制器）
     */
    public List<Point2D> getControlPoints() {
        return controlPoints;
    }

    /**
     * 重置为示例点集
     */
    public void resetToExample() {
        controlPoints = new ArrayList<>(EXAMPLE_POINTS);
        updateCurve();
        repaint();
    }

    /**
     * 曲线类型枚举
     */
    public enum CurveType {
        POLYNOMIAL("多项式插值"),
        LAGRANGE("拉格朗日插值"),
        BEZIER("Bezier曲线"),
        CUBIC_SPLINE("三次样条");

        private final String description;

        CurveType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
