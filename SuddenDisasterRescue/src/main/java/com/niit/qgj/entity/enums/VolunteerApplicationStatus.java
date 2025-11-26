package com.niit.qgj.entity.enums;

public enum VolunteerApplicationStatus {
    待审核("待审核"),
    已通过("已通过"),
    已拒绝("已拒绝");

    private final String label;
    VolunteerApplicationStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
