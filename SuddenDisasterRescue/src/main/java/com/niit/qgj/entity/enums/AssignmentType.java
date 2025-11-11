package com.niit.qgj.entity.enums;

/**
 * 指派对象类型：volunteer|team|user
 */
public enum AssignmentType {
    /** 指派给志愿者个人 */
    VOLUNTEER("指派给志愿者个人"),
    /** 指派给救援队伍 */
    TEAM("指派给救援队伍"),
    /** 指派给系统用户（如管理员） */
    USER("指派给系统用户")
    ;

    private final String label;

    AssignmentType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}