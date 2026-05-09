package org.example.ui;

import org.example.core.curve.SplineBoundaryCondition;
import org.example.core.parameter.ParameterizationMethod;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * 控制面板
 * 提供曲线类型、参数化方法等选项的切换
 */
public class ControlPanel extends JPanel {

    private final CurveVisualization visualization;
    private final DemoController demoController;
    private JComboBox<CurveVisualization.CurveType> curveTypeCombo;
    private JComboBox<ParameterizationMethod> paramMethodCombo;
    private JComboBox<SplineBoundaryCondition> boundaryConditionCombo;

    public ControlPanel(CurveVisualization visualization) {
        this.visualization = visualization;
        this.demoController = new DemoController(visualization);

        setPreferredSize(new Dimension(250, 800));
        setBackground(new Color(240, 240, 240));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        initComponents();
    }

    private void initComponents() {
        // 标题
        JLabel titleLabel = new JLabel("曲线拟合控制面板");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(titleLabel);
        add(Box.createVerticalStrut(20));

        // 曲线类型选择
        add(createSection("曲线类型:", createCurveTypePanel()));
        add(Box.createVerticalStrut(15));

        // 参数化方法选择
        add(createSection("参数化方法:", createParameterizationPanel()));
        add(Box.createVerticalStrut(15));

        // 边界条件（仅三次样条）
        add(createSection("边界条件:", createBoundaryConditionPanel()));
        add(Box.createVerticalStrut(15));

        // 操作按钮
        add(createSection("操作:", createButtonPanel()));
        add(Box.createVerticalStrut(15));
        
        // 演示控制
        add(createSection("自动演示:", createDemoPanel()));
        add(Box.createVerticalStrut(15));
        
        // 显示选项
        add(createSection("显示选项:", createDisplayOptionsPanel()));
        add(Box.createVerticalStrut(15));

        // 说明文本
        add(createInfoSection());
    }

    /**
     * 创建带标签的面板区域
     */
    private JPanel createSection(String label, JPanel content) {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.setMaximumSize(new Dimension(230, Short.MAX_VALUE));

        JLabel sectionLabel = new JLabel(label);
        sectionLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        sectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.add(sectionLabel);
        section.add(Box.createVerticalStrut(5));
        section.add(content);

        return section;
    }

    /**
     * 创建曲线类型选择面板
     */
    private JPanel createCurveTypePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(230, 30));

        curveTypeCombo = new JComboBox<>(CurveVisualization.CurveType.values());
        curveTypeCombo.setSelectedItem(CurveVisualization.CurveType.BEZIER);
        curveTypeCombo.addActionListener(e -> {
            CurveVisualization.CurveType selected = 
                (CurveVisualization.CurveType) curveTypeCombo.getSelectedItem();
            if (selected != null) {
                visualization.setCurrentCurveType(selected);
            }
        });

        panel.add(curveTypeCombo);
        return panel;
    }

    /**
     * 创建参数化方法选择面板
     */
    private JPanel createParameterizationPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(230, 30));

        paramMethodCombo = new JComboBox<>(ParameterizationMethod.values());
        paramMethodCombo.setSelectedItem(ParameterizationMethod.CHORD_LENGTH);
        paramMethodCombo.addActionListener(e -> {
            ParameterizationMethod selected = 
                (ParameterizationMethod) paramMethodCombo.getSelectedItem();
            if (selected != null) {
                visualization.setParameterizationMethod(selected);
            }
        });

        panel.add(paramMethodCombo);
        return panel;
    }

    /**
     * 创建边界条件选择面板
     */
    private JPanel createBoundaryConditionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(230, 30));

        boundaryConditionCombo = new JComboBox<>(SplineBoundaryCondition.values());
        boundaryConditionCombo.setEnabled(false);  // 默认禁用
        
        // 监听曲线类型变化，仅在三次样条时启用
        curveTypeCombo.addActionListener(e -> {
            CurveVisualization.CurveType type = 
                (CurveVisualization.CurveType) curveTypeCombo.getSelectedItem();
            boundaryConditionCombo.setEnabled(type == CurveVisualization.CurveType.CUBIC_SPLINE);
        });

        panel.add(boundaryConditionCombo);
        return panel;
    }

    /**
     * 创建按钮面板
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(3, 1, 5, 5));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(230, 100));

        JButton resetButton = new JButton("重置为示例点集");
        resetButton.addActionListener(e -> visualization.resetToExample());

        JButton clearButton = new JButton("清除所有点");
        clearButton.addActionListener(e -> visualization.clearPoints());
        
        JButton replayButton = new JButton("重播动画");
        replayButton.addActionListener(e -> visualization.replayAnimation());

        panel.add(resetButton);
        panel.add(clearButton);
        panel.add(replayButton);

        return panel;
    }
    
    /**
     * 创建显示选项面板
     */
    private JPanel createDisplayOptionsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 1, 5, 5));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(230, 120));
        
        JCheckBox gridCheck = new JCheckBox("显示网格", true);
        gridCheck.addActionListener(e -> visualization.toggleGrid());
        
        JCheckBox axesCheck = new JCheckBox("显示坐标轴", true);
        axesCheck.addActionListener(e -> visualization.toggleAxes());
        
        JCheckBox tangentCheck = new JCheckBox("显示切向量", false);
        tangentCheck.addActionListener(e -> visualization.toggleTangentVectors());
        
        JCheckBox curvatureCheck = new JCheckBox("显示曲率分析", false);
        curvatureCheck.addActionListener(e -> visualization.toggleCurvature());
        
        panel.add(gridCheck);
        panel.add(axesCheck);
        panel.add(tangentCheck);
        panel.add(curvatureCheck);
        
        return panel;
    }
    
    /**
     * 创建演示面板
     */
    private JPanel createDemoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(1, 1, 5, 5));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(230, 40));
        
        JButton demoButton = new JButton("🎬 开始自动演示");
        demoButton.setFont(new Font("微软雅黑", Font.BOLD, 13));
        demoButton.setBackground(new Color(70, 130, 180));
        demoButton.setForeground(Color.WHITE);
        demoButton.addActionListener(e -> {
            demoButton.setEnabled(false);
            SwingUtilities.invokeLater(() -> demoController.startDemo());
            // 演示结束后重新启用按钮
            new Timer(30000, evt -> {
                demoButton.setEnabled(true);
                ((Timer)evt.getSource()).stop();
            }).start();
        });
        
        panel.add(demoButton);
        return panel;
    }

    /**
     * 创建信息说明区域
     */
    private JPanel createInfoSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(BorderFactory.createTitledBorder("使用说明"));

        JTextArea infoText = new JTextArea(
            "• 点击绘图区添加控制点\n" +
            "• 滚轮缩放视图\n" +
            "• 红色点：控制点/型值点\n" +
            "• 蓝色虚线：控制多边形\n" +
            "• 绿色实线：生成的曲线\n\n" +
            "理论要点：\n" +
            "• Bezier：凸包性、端点性质\n" +
            "• 样条：C²连续性\n" +
            "• 参数化：弦长优于均匀"
        );
        infoText.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        infoText.setEditable(false);
        infoText.setBackground(panel.getBackground());
        infoText.setLineWrap(true);
        infoText.setWrapStyleWord(true);

        panel.add(infoText);
        return panel;
    }
}
