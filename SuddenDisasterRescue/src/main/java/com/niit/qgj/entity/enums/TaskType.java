package com.niit.qgj.entity.enums;

/**
 * 任务类型：evacuation|firefight|medical|traffic|command
 */
public enum TaskType {
    疏散转移("疏散转移"),
    消防灭火("消防灭火"),
    医疗救护("医疗救护"),
    交通疏导("交通疏导"),
    指挥协调("指挥协调"),
    搜救行动("搜救行动"),
    现场勘察("现场勘察"),
    排险加固("排险加固"),
    物资补给("物资补给"),
    通讯保障("通讯保障"),
    电力抢修("电力抢修"),
    后勤保障("后勤保障"),
    心理疏导("心理疏导"),
    治安维护("治安维护"),
    临时安置("临时安置"),
    环境消杀("环境消杀"),
    信息采集("信息采集"),
    设备调度("设备调度"),
    边界管控("边界管控");

    private final String label;

    TaskType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
