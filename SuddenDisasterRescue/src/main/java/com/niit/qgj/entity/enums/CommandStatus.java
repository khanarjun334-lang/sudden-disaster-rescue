package com.niit.qgj.entity.enums;

/**
 * 指令状态：issued|acknowledged|completed|cancelled
 */
public enum CommandStatus {
    /** 已下达 */
    ISSUED("已下达"),
    /** 已确认接收 */
    ACKNOWLEDGED("已确认接收"),
    /** 已执行完成 */
    COMPLETED("已执行完成"),
    /** 已撤回/取消 */
    CANCELLED("已撤回/取消");

    private final String label;

    CommandStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}