package com.niit.qgj.entity.enums;

/**
 * 指派状态：assigned|accepted|rejected|in_progress|completed|cancelled
 */
public enum AssignmentStatus {
    /** 已指派 */
    ASSIGNED("已指派"),
    /** 已接受 */
    ACCEPTED("已接受"),
    /** 已拒绝 */
    REJECTED("已拒绝"),
    /** 执行中 */
    IN_PROGRESS("执行中"),
    /** 已完成 */
    COMPLETED("已完成"),
    /** 已取消 */
    CANCELLED("已取消");

    private final String label;

    AssignmentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}