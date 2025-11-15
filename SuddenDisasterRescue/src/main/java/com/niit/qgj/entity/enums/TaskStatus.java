package com.niit.qgj.entity.enums;

/**
 * 任务状态：created|assigned|in_progress|completed|cancelled
 */
public enum TaskStatus {
    已创建待分派("已创建，待分派"),
    已指派执行人("已指派执行人"),
    执行中("执行中"),
    已完成("已完成"),
    已取消("已取消");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}