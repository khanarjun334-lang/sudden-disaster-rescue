package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.dao.DisasterReportDao;
import com.niit.qgj.dao.DisasterEventDao;
import com.niit.qgj.dao.TaskDao;
import com.niit.qgj.dao.UserDao;
import com.niit.qgj.entity.DisasterReport;
import com.niit.qgj.entity.DisasterEvent;
import com.niit.qgj.entity.Task;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.dev33.satoken.annotation.SaCheckLogin;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "仪表盘", description = "仪表盘统计数据")
@SaCheckLogin
public class DashboardController {
    private final UserDao userDao;
    private final DisasterReportDao reportDao;
    private final DisasterEventDao eventDao;
    private final TaskDao taskDao;

    public DashboardController(UserDao userDao, DisasterReportDao reportDao, DisasterEventDao eventDao, TaskDao taskDao) {
        this.userDao = userDao;
        this.reportDao = reportDao;
        this.eventDao = eventDao;
        this.taskDao = taskDao;
    }

    @GetMapping("/stats")
    @Operation(summary = "获取仪表盘统计数据")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 用户统计
        long totalUsers = userDao.countAll();
        stats.put("totalUsers", totalUsers);
        
        // 灾情上报统计
        List<DisasterReport> allReports = reportDao.findAll();
        stats.put("totalReports", allReports.size());
        
        // 按状态统计上报
        Map<String, Long> reportsByStatus = allReports.stream()
            .collect(Collectors.groupingBy(
                r -> mapReportStatus(r.getStatus().name()),
                Collectors.counting()
            ));
        stats.put("reportsByStatus", reportsByStatus);
        
        // 按等级统计上报
        Map<String, Long> reportsByLevel = allReports.stream()
            .collect(Collectors.groupingBy(
                r -> "等级" + r.getLevel(),
                Collectors.counting()
            ));
        stats.put("reportsByLevel", reportsByLevel);
        
        // 灾情事件统计
        List<DisasterEvent> allEvents = eventDao.findAll();
        stats.put("totalEvents", allEvents.size());
        
        // 按状态统计事件
        Map<String, Long> eventsByStatus = allEvents.stream()
            .collect(Collectors.groupingBy(
                e -> mapEventStatus(e.getStatus().name()),
                Collectors.counting()
            ));
        stats.put("eventsByStatus", eventsByStatus);
        
        // 按强度统计事件
        Map<String, Long> eventsByIntensity = allEvents.stream()
            .collect(Collectors.groupingBy(
                e -> getIntensityLabel(e.getIntensity()),
                Collectors.counting()
            ));
        stats.put("eventsByIntensity", eventsByIntensity);
        
        // 任务统计
        List<Task> allTasks = taskDao.findAll();
        stats.put("totalTasks", allTasks.size());
        
        // 按状态统计任务
        Map<String, Long> tasksByStatus = allTasks.stream()
            .collect(Collectors.groupingBy(
                t -> mapTaskStatus(t.getStatus().name()),
                Collectors.counting()
            ));
        stats.put("tasksByStatus", tasksByStatus);
        
        // 按类型统计任务
        Map<String, Long> tasksByType = allTasks.stream()
            .collect(Collectors.groupingBy(
                t -> mapTaskType(t.getType().name()),
                Collectors.counting()
            ));
        stats.put("tasksByType", tasksByType);
        
        // 活跃事件（未完成的事件，用于地图显示）
        List<Map<String, Object>> activeEvents = allEvents.stream()
            .filter(e -> !e.getStatus().name().contains("已关闭"))
            .map(e -> {
                Map<String, Object> item = new HashMap<>();
                item.put("id", e.getId());
                item.put("title", e.getTitle());
                item.put("status", mapEventStatus(e.getStatus().name()));
                item.put("intensity", e.getIntensity());
                item.put("aiLevel", e.getAiLevel());
                item.put("latitude", e.getCenterLatitude());
                item.put("longitude", e.getCenterLongitude());
                item.put("alertRadius", e.getAlertRadiusM());
                return item;
            })
            .collect(Collectors.toList());
        stats.put("activeEvents", activeEvents);
        
        // 最近上报（最新10条）
        List<Map<String, Object>> recentReports = allReports.stream()
            .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
            .limit(10)
            .map(r -> {
                Map<String, Object> item = new HashMap<>();
                item.put("id", r.getId());
                item.put("title", r.getTitle());
                item.put("status", mapReportStatus(r.getStatus().name()));
                item.put("level", r.getLevel());
                item.put("createdAt", r.getCreatedAt().toString());
                item.put("reporterName", r.getReporter() != null ? r.getReporter().getNickname() : "未知");
                return item;
            })
            .collect(Collectors.toList());
        stats.put("recentReports", recentReports);
        
        return Result.ok(stats);
    }
    
    private String mapReportStatus(String status) {
        if (status == null) return "未知";
        if (status.equals("pending")) return "待审核";
        if (status.equals("verified")) return "处理中";
        if (status.equals("assigned")) return "处理中";
        if (status.equals("resolved")) return "已完成";
        if (status.equals("rejected")) return "已驳回";
        return status;
    }
    
    private String mapEventStatus(String status) {
        if (status == null) return "未知";
        if (status.equals("已创建待处置")) return "待确认";
        if (status.equals("处置进行中")) return "执行中";
        if (status.equals("已处置完成待关闭")) return "已完成";
        if (status.equals("已关闭并归档")) return "已完成";
        if (status.equals("open")) return "待确认";
        if (status.equals("in_progress")) return "执行中";
        if (status.equals("resolved")) return "已完成";
        if (status.equals("closed")) return "已完成";
        return status;
    }
    
    private String mapTaskStatus(String status) {
        if (status == null) return "未知";
        if (status.equals("created")) return "待接受";
        if (status.equals("assigned")) return "已指派";
        if (status.equals("in_progress")) return "执行中";
        if (status.equals("completed")) return "已完成";
        if (status.equals("cancelled")) return "已取消";
        return status;
    }
    
    private String mapTaskType(String type) {
        if (type == null) return "未知";
        if (type.equals("evacuation")) return "疏散撤离";
        if (type.equals("firefight")) return "消防灭火";
        if (type.equals("medical")) return "医疗救护";
        if (type.equals("traffic")) return "交通管制";
        if (type.equals("command")) return "指挥协调";
        return type;
    }
    
    private String getIntensityLabel(Integer intensity) {
        if (intensity == null) return "未知";
        if (intensity >= 5) return "特大危急";
        if (intensity >= 4) return "高度紧急";
        if (intensity >= 3) return "中度紧急";
        return "低度关注";
    }
}
