package com.niit.qgj.entity.enums;

/**
 * 上报状态：pending|verified|resolved|rejected
 * 注：已删除"已分派处理"状态，状态流转为：待审核待验证 -> 已验证为有效/已驳回无效上报 -> 已处置完成
 */
public enum ReportStatus {
    待审核待验证("待审核/待验证"),
    已验证为有效("已验证为有效"),
    已处置完成("已处置完成"),
    已驳回无效上报("已驳回/无效上报");

    private final String label;

    ReportStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}