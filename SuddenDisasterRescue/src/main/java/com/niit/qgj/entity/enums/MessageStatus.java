package com.niit.qgj.entity.enums;

/**
 * 通知记录状态：pending|sent|delivered|failed
 */
public enum MessageStatus {
    /** 待发送 */
    PENDING("待发送"),
    /** 已发送（不保证送达） */
    SENT("已发送"),
    /** 已送达/对方收到 */
    DELIVERED("已送达"),
    /** 发送失败 */
    FAILED("发送失败");

    private final String label;

    MessageStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}