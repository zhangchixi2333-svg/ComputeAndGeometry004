package org.example;

import org.example.ui.MainWindow;

/**
 * GAMES102 曲线拟合算法实现 - 主入口
 * 
 * 功能说明：
 * 1. 多项式插值（幂基 + Vandermonde矩阵）
 * 2. 拉格朗日插值（拉格朗日基函数）
 * 3. Bezier曲线（Bernstein基 + de Casteljau算法）
 * 4. 三次样条曲线（C²连续 + 多种边界条件）
 * 5. 四种参数化方法（均匀/弦长/向心/Foley）
 * 
 * 使用方法：
 * - 运行可视化界面：直接执行 main 方法
 * - 运行测试程序：执行 CurveTest.main()
 */
public class Main {
    public static void main(String[] args) {
        // 启动可视化界面
        MainWindow.main(args);
        
        // 如需运行测试程序，取消下面注释：
        // CurveTest.main(args);
    }
}