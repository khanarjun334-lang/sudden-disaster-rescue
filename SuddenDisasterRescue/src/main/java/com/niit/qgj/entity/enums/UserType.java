package com.niit.qgj.entity.enums;

/**
 * 用户类型：user|volunteer|team_member|admin
 */
public enum UserType {
    /** 普通平台用户（未纳入志愿/队伍编制） */
    USER("普通平台用户"),
    /** 志愿者（个人参与救援的用户） */
    VOLUNTEER("志愿者"),
    /** 队伍成员（属于救援队伍的编制人员） */
    TEAM_MEMBER("队伍成员"),
    /** 管理员/指挥员（具备系统管理与指挥权限） */
    ADMIN("管理员/指挥员");

    private final String label;

    UserType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}