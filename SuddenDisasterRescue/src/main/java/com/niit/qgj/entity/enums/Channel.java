package com.niit.qgj.entity.enums;

/**
 * 通知渠道：platform_notice|announcement|sms|email
 */
public enum Channel {
    /** 平台站内通知（如消息中心） */
    PLATFORM_NOTICE("站内通知"),
    /** 平台公告（公开广播） */
    ANNOUNCEMENT("平台公告"),
    /** 短信 */
    SMS("短信"),
    /** 电子邮件 */
    EMAIL("电子邮件");

    private final String label;

    Channel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}