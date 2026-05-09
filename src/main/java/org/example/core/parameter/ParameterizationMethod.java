package org.example.core.parameter;

import org.example.core.math.Point2D;

import java.util.List;

/**
 * 参数化方法枚举
 * 对应课程文档5中的四种参数化方法
 */
public enum ParameterizationMethod {
    UNIFORM("均匀参数化"),
    CHORD_LENGTH("弦长参数化"),
    CENTRIPETAL("向心参数化"),
    FOLEY("Foley参数化");

    private final String displayName;

    ParameterizationMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
