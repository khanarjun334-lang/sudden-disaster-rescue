package com.niit.qgj.entity.enums;

/**
 * 任务类型：evacuation|firefight|medical|traffic|command
 */
public enum TaskType {
    疏散转移("疏散转移"),
    消防灭火("消防灭火"),
    医疗救护("医疗救护"),
    交通疏导("交通疏导"),
    指挥协调("指挥协调");

    private final String label;

    TaskType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}