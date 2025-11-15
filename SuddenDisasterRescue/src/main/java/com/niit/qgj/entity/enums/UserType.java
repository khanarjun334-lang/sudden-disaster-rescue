package com.niit.qgj.entity.enums;

/**
 * 用户类型：user|volunteer|team_member|admin
 */
public enum UserType {
    用户("普通平台用户"),
    志愿者("志愿者"),
    队伍成员("队伍成员"),
    管理员("管理员");

    private final String label;

    UserType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}