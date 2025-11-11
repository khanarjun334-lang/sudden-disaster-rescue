package com.niit.qgj.entity.enums;

/**
 * 受众类型：USER|ROLE|ALL
 */
public enum AudienceType {
    /** 指定用户 */
    USER("指定用户"),
    /** 角色群体（如 ADMIN、RESCUER） */
    ROLE("角色群体"),
    /** 全体用户 */
    ALL("全体用户");

    private final String label;

    AudienceType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}