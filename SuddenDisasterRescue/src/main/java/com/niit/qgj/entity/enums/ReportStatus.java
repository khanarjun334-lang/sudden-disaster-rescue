package com.niit.qgj.entity.enums;

/**
 * 上报状态：pending|verified|assigned|resolved|rejected
 */
public enum ReportStatus {
    /** 待审核/待验证 */
    PENDING("待审核/待验证"),
    /** 已验证为有效 */
    VERIFIED("已验证为有效"),
    /** 已分派处理 */
    ASSIGNED("已分派处理"),
    /** 已处置完成 */
    RESOLVED("已处置完成"),
    /** 已驳回/无效上报 */
    REJECTED("已驳回/无效上报");

    private final String label;

    ReportStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}