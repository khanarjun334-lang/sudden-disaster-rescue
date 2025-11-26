package com.niit.qgj.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class MyTaskItemDTO {
    private Long assignmentId;
    private String assignmentStatus;
    private String assigneeType;
    private Long assigneeUserId;
    private Long assigneeTeamId;
    private String roleHint;
    private String acceptedAt;
    private String startedAt;
    private String finishedAt;
    private String assignmentCreatedAt;

    private Long taskId;
    private String taskTitle;
    private String taskType;
    private Integer taskPriority;
    private String taskDescription;
    private String taskStatus;
    private String taskCreatedAt;
    private String taskUpdatedAt;

    private Long eventId;
    private String eventTitle;
    private BigDecimal centerLatitude;
    private BigDecimal centerLongitude;
    private Integer aiLevel;
    private Integer alertRadiusM;
    private Integer intensity;
    private String eventStatus;
    private String eventCreatedAt;
    private String eventUpdatedAt;

    private Long teamId;
    private String teamName;
}
