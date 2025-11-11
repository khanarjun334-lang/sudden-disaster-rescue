package com.niit.qgj.entity.enums;

/**
 * 用户状态：active|disabled|pending
 */
public enum UserStatus {
    /** 正常可用 */
    ACTIVE("正常可用"),
    /** 已禁用，无法登录或参与 */
    DISABLED("已禁用"),
    /** 待审核/待激活 */
    PENDING("待审核/待激活");

    private final String label;

    UserStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}