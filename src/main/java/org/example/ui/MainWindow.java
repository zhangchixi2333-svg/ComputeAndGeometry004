package org.example.ui;

import org.example.core.parameter.ParameterizationMethod;

import javax.swing.*;
import java.awt.*;

/**
 * 主窗口框架
 */
public class MainWindow extends JFrame {

    private final CurveVisualization visualization;

    public MainWindow() {
        super("GAMES102 曲线拟合算法可视化");

        // 创建可视化面板
        visualization = new CurveVisualization();

        // 创建控制面板
        ControlPanel controlPanel = new ControlPanel(visualization);

        // 布局
        setLayout(new BorderLayout());
        add(controlPanel, BorderLayout.WEST);
        add(visualization, BorderLayout.CENTER);

        // 窗口设置
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);  // 居中显示
        setResizable(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}
