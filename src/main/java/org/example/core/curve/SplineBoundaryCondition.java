package org.example.core.curve;

import org.example.core.math.LinearSolver;
import org.example.core.math.Point2D;

import java.util.ArrayList;
import java.util.List;

/**
 * 三次样条曲线边界条件类型
 * 基于课程文档4
 */
public enum SplineBoundaryCondition {
    NATURAL("自然边界: C''(0) = C''(1) = 0"),
    CLAMPED("夹持边界: 指定首尾一阶导数"),
    PARABOLIC("抛物端: 首末两段为抛物线");

    private final String description;

    SplineBoundaryCondition(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
