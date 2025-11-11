package com.niit.qgj.entity.enums;

/**
 * 事件状态：open|in_progress|resolved|closed
 */
public enum EventStatus {
    /** 已创建，待处置 */
    OPEN("已创建，待处置"),
    /** 处置进行中 */
    IN_PROGRESS("处置进行中"),
    /** 已处置完成，待关闭 */
    RESOLVED("已处置完成，待关闭"),
    /** 已关闭并归档 */
    CLOSED("已关闭并归档");

    private final String label;

    EventStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}