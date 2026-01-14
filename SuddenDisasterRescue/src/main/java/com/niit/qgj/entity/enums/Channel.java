package com.niit.qgj.entity.enums;

/**
 * 通知渠道：platform_notice|announcement|email
 * 注：已删除短信通知渠道，改为邮箱通知
 */
public enum Channel {
    站内通知("站内通知"),
    平台公告("平台公告"),
    电子邮件("电子邮件");

    private final String label;

    Channel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}