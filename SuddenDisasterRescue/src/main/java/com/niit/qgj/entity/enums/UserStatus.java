package com.niit.qgj.entity.enums;

/**
 * 用户状态：active|disabled|pending
 */
public enum UserStatus {
    正常可用("正常可用"),
    已禁用("已禁用"),
    待审核待激活("待审核/待激活");

    private final String label;

    UserStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}