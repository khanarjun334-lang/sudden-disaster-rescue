package com.niit.qgj.entity.enums;

/**
 * 通知记录状态：pending|sent|delivered|failed
 */
public enum MessageStatus {
    待发送("待发送"),
    已发送("已发送"),
    已送达("已送达"),
    发送失败("发送失败");

    private final String label;

    MessageStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}