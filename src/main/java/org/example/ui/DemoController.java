package org.example.ui;

import org.example.core.curve.*;
import org.example.core.math.Point2D;
import org.example.core.parameter.ParameterizationMethod;
import org.example.core.parameter.Parameterizer;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 自动演示控制器
 * 流畅炫酷地演示完整曲线生成过程
 */
public class DemoController {

    private final CurveVisualization visualization;
    private Timer demoTimer;
    private int currentStep = 0;
    private List<DemoStep> steps;

    public DemoController(CurveVisualization visualization) {
        this.visualization = visualization;
        initializeDemoSteps();
    }

    /**
     * 初始化演示步骤
     */
    private void initializeDemoSteps() {
        steps = new ArrayList<>();

        // 步骤1: 展示Bezier曲线
        steps.add(new DemoStep(
            "Bezier曲线演示",
            "观察Bernstein基的凸包性质",
            CurveVisualization.CurveType.BEZIER,
            ParameterizationMethod.CHORD_LENGTH,
            createBezierDemoPoints(),
            3000
        ));

        // 步骤2: 展示三次样条
        steps.add(new DemoStep(
            "三次样条曲线演示",
            "验证C²连续性和光滑性",
            CurveVisualization.CurveType.CUBIC_SPLINE,
            ParameterizationMethod.CHORD_LENGTH,
            createSplineDemoPoints(),
            3000
        ));

        // 步骤3: 展示多项式插值
        steps.add(new DemoStep(
            "多项式插值演示",
            "注意高次多项式的Runge现象",
            CurveVisualization.CurveType.POLYNOMIAL,
            ParameterizationMethod.CHORD_LENGTH,
            createPolynomialDemoPoints(),
            3000
        ));

        // 步骤4: 展示拉格朗日插值
        steps.add(new DemoStep(
            "拉格朗日插值演示",
            "与幂基方法结果一致（唯一性定理）",
            CurveVisualization.CurveType.LAGRANGE,
            ParameterizationMethod.CHORD_LENGTH,
            createPolynomialDemoPoints(),
            3000
        ));

        // 步骤5: 参数化方法对比 - 均匀
        steps.add(new DemoStep(
            "参数化对比：均匀参数化",
            "点距不均时效果较差",
            CurveVisualization.CurveType.CUBIC_SPLINE,
            ParameterizationMethod.UNIFORM,
            createNonUniformPoints(),
            2500
        ));

        // 步骤6: 参数化方法对比 - 弦长
        steps.add(new DemoStep(
            "参数化对比：弦长参数化",
            "适应点距变化，推荐使用",
            CurveVisualization.CurveType.CUBIC_SPLINE,
            ParameterizationMethod.CHORD_LENGTH,
            createNonUniformPoints(),
            2500
        ));

        // 步骤7: 参数化方法对比 - 向心
        steps.add(new DemoStep(
            "参数化对比：向心参数化",
            "对尖角和急转弯更敏感",
            CurveVisualization.CurveType.CUBIC_SPLINE,
            ParameterizationMethod.CENTRIPETAL,
            createNonUniformPoints(),
            2500
        ));

        // 步骤8: 复杂Bezier曲线
        steps.add(new DemoStep(
            "高阶Bezier曲线",
            "de Casteljau算法保证数值稳定性",
            CurveVisualization.CurveType.BEZIER,
            ParameterizationMethod.CHORD_LENGTH,
            createComplexBezierPoints(),
            3000
        ));
    }

    /**
     * 开始演示
     */
    public void startDemo() {
        currentStep = 0;
        executeCurrentStep();

        demoTimer = new Timer(500, e -> {
            currentStep++;
            if (currentStep < steps.size()) {
                executeCurrentStep();
            } else {
                ((Timer) e.getSource()).stop();
                showDemoCompleteMessage();
            }
        });
        demoTimer.start();
    }

    /**
     * 执行当前步骤
     */
    private void executeCurrentStep() {
        DemoStep step = steps.get(currentStep);

        // 更新控制点
        visualization.clearPoints();
        for (Point2D p : step.points) {
            visualization.getControlPoints().add(p);
        }

        // 设置曲线类型和参数化方法
        visualization.setCurrentCurveType(step.curveType);
        visualization.setParameterizationMethod(step.paramMethod);

        // 显示步骤信息
        showStepInfo(step);

        // 重播动画
        SwingUtilities.invokeLater(() -> {
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            visualization.replayAnimation();
        });
    }

    /**
     * 显示步骤信息（右上角阻塞式，等待用户点击继续）
     */
    private void showStepInfo(DemoStep step) {
        // 创建自定义对话框，显示在右上角
        JDialog infoDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(visualization));
        infoDialog.setTitle("GAMES102 曲线拟合演示 - 步骤 " + (currentStep + 1) + "/" + steps.size());
        infoDialog.setModal(true);  // 阻塞式，等待用户点击
        infoDialog.setAlwaysOnTop(true);  // 始终置顶
        
        // 创建内容面板
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contentPanel.setBackground(Color.WHITE);
        
        // 标题
        JLabel titleLabel = new JLabel(step.title);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        
        // 简要描述
        JTextArea descArea = new JTextArea(step.description);
        descArea.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setBackground(Color.WHITE);
        descArea.setMaximumSize(new Dimension(400, 60));
        contentPanel.add(descArea);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // 分隔线
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(450, 2));
        contentPanel.add(separator);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // 数学原理标题
        JLabel mathTitle = new JLabel("📐 数学原理：");
        mathTitle.setFont(new Font("微软雅黑", Font.BOLD, 14));
        mathTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(mathTitle);
        contentPanel.add(Box.createVerticalStrut(8));
        
        // 数学原理详细说明
        JTextArea mathArea = new JTextArea(getMathPrinciple(step.curveType, step.paramMethod));
        mathArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        mathArea.setLineWrap(true);
        mathArea.setWrapStyleWord(true);
        mathArea.setEditable(false);
        mathArea.setBackground(new Color(250, 250, 255));
        mathArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        mathArea.setMaximumSize(new Dimension(450, 250));
        
        JScrollPane scrollPane = new JScrollPane(mathArea);
        scrollPane.setPreferredSize(new Dimension(450, 200));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        contentPanel.add(scrollPane);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // 进度信息
        JLabel progressLabel = new JLabel("步骤 " + (currentStep + 1) + " / " + steps.size() + " | 预计观看时间: " + (step.duration/1000.0) + "秒");
        progressLabel.setFont(new Font("微软雅黑", Font.ITALIC, 12));
        progressLabel.setForeground(Color.GRAY);
        progressLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(progressLabel);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // 继续按钮
        JButton continueButton = new JButton("继续阅读 →");
        continueButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        continueButton.setBackground(new Color(70, 130, 180));
        continueButton.setForeground(Color.WHITE);
        continueButton.setFocusPainted(false);
        continueButton.addActionListener(e -> {
            infoDialog.dispose();
        });
        continueButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(continueButton);
        
        infoDialog.add(contentPanel);
        infoDialog.pack();
        
        // 设置位置：屏幕右上角
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = screenSize.width - infoDialog.getWidth() - 50;
        int y = 50;
        infoDialog.setLocation(x, y);
        
        // 阻塞式显示，等待用户点击"继续阅读"
        infoDialog.setVisible(true);
    }
    
    /**
     * 获取曲线类型的数学原理说明
     */
    private String getMathPrinciple(CurveVisualization.CurveType curveType, ParameterizationMethod paramMethod) {
        StringBuilder sb = new StringBuilder();
        
        switch (curveType) {
            case BEZIER:
                sb.append("Bezier曲线定义：\n");
                sb.append("  C(t) = Σ P_i · B_i^n(t), t ∈ [0,1]\n\n");
                sb.append("Bernstein基函数：\n");
                sb.append("  B_i^n(t) = C(n,i) · t^i · (1-t)^(n-i)\n\n");
                sb.append("de Casteljau算法（递推）：\n");
                sb.append("  P_i^0 = P_i\n");
                sb.append("  P_i^k = (1-t)·P_i^(k-1) + t·P_(i+1)^(k-1)\n\n");
                sb.append("性质验证：\n");
                sb.append("  ✓ 正性：B_i^n(t) ≥ 0\n");
                sb.append("  ✓ 权性：Σ B_i^n(t) = 1\n");
                sb.append("  ✓ 凸包性：曲线在凸包内\n");
                sb.append("  ✓ 端点：C(0)=P_0, C(1)=P_n");
                break;
                
            case CUBIC_SPLINE:
                sb.append("三次样条定义（每段）：\n");
                sb.append("  S_i(t) = a_i + b_i·Δt + c_i·Δt² + d_i·Δt³\n\n");
                sb.append("约束条件：\n");
                sb.append("  1. 插值：S_i(t_i) = P_i\n");
                sb.append("  2. C⁰连续：S_i(t_(i+1)) = S_(i+1)(t_(i+1))\n");
                sb.append("  3. C¹连续：S'_i(t_(i+1)) = S'_(i+1)(t_(i+1))\n");
                sb.append("  4. C²连续：S''_i(t_(i+1)) = S''_(i+1)(t_(i+1))\n\n");
                sb.append("三弯矩方程：\n");
                sb.append("  λ_i·M_(i-1) + 2M_i + μ_i·M_(i+1) = g_i\n\n");
                sb.append("求解方法：追赶法 O(n)");
                break;
                
            case POLYNOMIAL:
                sb.append("多项式插值定义：\n");
                sb.append("  P(t) = a_0 + a_1·t + ... + a_n·t^n\n\n");
                sb.append("Vandermonde矩阵：\n");
                sb.append("  V[i][j] = t_i^j\n\n");
                sb.append("线性方程组：\n");
                sb.append("  V · a = y  =>  a = V^(-1)·y\n\n");
                sb.append("求解方法：高斯消元法（列主元）\n\n");
                sb.append("⚠️ 警告：\n");
                sb.append("  高次时矩阵病态（Runge现象）\n");
                sb.append("  建议次数 < 10");
                break;
                
            case LAGRANGE:
                sb.append("拉格朗日插值定义：\n");
                sb.append("  C(t) = Σ P_i · L_i(t)\n\n");
                sb.append("拉格朗日基函数：\n");
                sb.append("  L_i(t) = Π_(j≠i) (t-t_j)/(t_i-t_j)\n\n");
                sb.append("性质：\n");
                sb.append("  • L_i(t_j) = δ_ij（克罗内克δ）\n");
                sb.append("  • Σ L_i(t) = 1（权性）\n\n");
                sb.append("优势：\n");
                sb.append("  ✓ 无需解方程组\n");
                sb.append("  ✓ 避免Vandermonde病态\n");
                sb.append("  ✓ 与幂基结果一致（唯一性）");
                break;
        }
        
        // 添加参数化方法说明
        sb.append("\n\n━━━━━━━━━━━━━━━\n\n");
        sb.append("参数化方法（").append(paramMethod.getDisplayName()).append("）：\n\n");
        
        switch (paramMethod) {
            case UNIFORM:
                sb.append("公式：t_i = i/(n-1)\n");
                sb.append("特点：简单快速，但点距不均\n");
                sb.append("      时曲线质量差");
                break;
            case CHORD_LENGTH:
                sb.append("公式：t_i = t_(i-1) + |P_i-P_(i-1)|/L\n");
                sb.append("其中：L = Σ|P_j-P_(j-1)|\n\n");
                sb.append("特点：⭐ 推荐方法\n");
                sb.append("      自适应点距变化");
                break;
            case CENTRIPETAL:
                sb.append("公式：t_i = t_(i-1) + √|P_i-P_(i-1)|/L\n\n");
                sb.append("特点：对尖角和急转弯敏感\n");
                sb.append("      更好地保持形状");
                break;
            case FOLEY:
                sb.append("公式：t_i += d_i·(1+|cos(θ_i)|)/L\n\n");
                sb.append("其中：θ_i为相邻弦夹角\n\n");
                sb.append("特点：考虑角度变化\n");
                sb.append("      最复杂但效果好");
                break;
        }
        
        return sb.toString();
    }

    /**
     * 显示演示完成消息
     */
    private void showDemoCompleteMessage() {
        JDialog completeDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(visualization));
        completeDialog.setTitle("🎉 演示完成！");
        completeDialog.setModal(false);
        completeDialog.setAlwaysOnTop(true);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(new Color(240, 255, 240));
        
        // 标题
        JLabel titleLabel = new JLabel("🎉 演示完成！");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // 说明文字
        JTextArea infoArea = new JTextArea(
            "您已观看所有曲线类型的生成过程。\n\n" +
            "关键要点总结：\n" +
            "• Bezier：凸包性、端点性质、de Casteljau算法\n" +
            "• 样条：C²连续性、三弯矩方程、追赶法求解\n" +
            "• 参数化：弦长 > 均匀（适应点距变化）\n" +
            "• 高次多项式：注意Runge现象（矩阵病态）\n\n" +
            "数学工具：\n" +
            "• 高斯消元法（列主元）- O(n³)\n" +
            "• 追赶法（Thomas Algorithm）- O(n)\n" +
            "• Horner方法 - 高效多项式求值\n" +
            "• 递推法组合数 - 避免阶乘溢出\n\n" +
            "现在可以自由交互探索！"
        );
        infoArea.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        infoArea.setEditable(false);
        infoArea.setBackground(new Color(240, 255, 240));
        infoArea.setMaximumSize(new Dimension(500, 400));
        
        contentPanel.add(infoArea);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // 关闭按钮
        JButton closeButton = new JButton("关闭");
        closeButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        closeButton.addActionListener(e -> {
            completeDialog.dispose();
        });
        closeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(closeButton);
        
        completeDialog.add(contentPanel);
        completeDialog.pack();
        
        // 居中显示
        completeDialog.setLocationRelativeTo(visualization);
        completeDialog.setVisible(true);
    }

    /**
     * 创建Bezier演示点集
     */
    private List<Point2D> createBezierDemoPoints() {
        List<Point2D> points = new ArrayList<>();
        points.add(new Point2D(0, 0));
        points.add(new Point2D(2, 3));
        points.add(new Point2D(4, 2));
        points.add(new Point2D(6, 4));
        points.add(new Point2D(8, 1));
        return points;
    }

    /**
     * 创建样条演示点集
     */
    private List<Point2D> createSplineDemoPoints() {
        List<Point2D> points = new ArrayList<>();
        points.add(new Point2D(0, 0));
        points.add(new Point2D(1.5, 2));
        points.add(new Point2D(3, 1.5));
        points.add(new Point2D(4.5, 3));
        points.add(new Point2D(6, 2.5));
        points.add(new Point2D(7.5, 4));
        points.add(new Point2D(9, 3.5));
        return points;
    }

    /**
     * 创建多项式演示点集（展示Runge现象）
     */
    private List<Point2D> createPolynomialDemoPoints() {
        List<Point2D> points = new ArrayList<>();
        // 使用等距点，容易观察到Runge现象
        for (int i = 0; i <= 8; i++) {
            double x = i * 1.0;
            double y = Math.sin(x * 0.8) * 2 + 2;
            points.add(new Point2D(x, y));
        }
        return points;
    }

    /**
     * 创建非均匀点集（用于参数化对比）
     */
    private List<Point2D> createNonUniformPoints() {
        List<Point2D> points = new ArrayList<>();
        points.add(new Point2D(0, 0));
        points.add(new Point2D(0.5, 1));  // 密集
        points.add(new Point2D(1, 1.5));  // 密集
        points.add(new Point2D(3, 2));    // 稀疏
        points.add(new Point2D(5, 2.5));  // 稀疏
        points.add(new Point2D(5.5, 3.5)); // 密集
        points.add(new Point2D(6, 4));    // 密集
        return points;
    }

    /**
     * 创建复杂Bezier点集
     */
    private List<Point2D> createComplexBezierPoints() {
        List<Point2D> points = new ArrayList<>();
        // 10个控制点的高阶Bezier曲线
        points.add(new Point2D(0, 0));
        points.add(new Point2D(1, 2));
        points.add(new Point2D(2, 3));
        points.add(new Point2D(3, 2.5));
        points.add(new Point2D(4, 3.5));
        points.add(new Point2D(5, 2));
        points.add(new Point2D(6, 3));
        points.add(new Point2D(7, 2.5));
        points.add(new Point2D(8, 3.5));
        points.add(new Point2D(9, 1));
        return points;
    }

    /**
     * 演示步骤数据结构
     */
    private static class DemoStep {
        String title;
        String description;
        CurveVisualization.CurveType curveType;
        ParameterizationMethod paramMethod;
        List<Point2D> points;
        int duration;

        DemoStep(String title, String description, CurveVisualization.CurveType curveType,
                ParameterizationMethod paramMethod, List<Point2D> points, int duration) {
            this.title = title;
            this.description = description;
            this.curveType = curveType;
            this.paramMethod = paramMethod;
            this.points = points;
            this.duration = duration;
        }
    }
}
