package com.niit.qgj.service.impl;

import com.niit.qgj.dao.TaskAssignmentDao;
import com.niit.qgj.dao.TaskDao;
import com.niit.qgj.dao.DisasterEventDao;
import com.niit.qgj.dao.DisasterReportDao;
import com.niit.qgj.entity.TaskAssignment;
import com.niit.qgj.entity.Task;
import com.niit.qgj.entity.DisasterEvent;
import com.niit.qgj.entity.DisasterReport;
import com.niit.qgj.entity.enums.AssignmentStatus;
import com.niit.qgj.entity.enums.AssignmentType;
import com.niit.qgj.entity.enums.TaskStatus;
import com.niit.qgj.entity.enums.EventStatus;
import com.niit.qgj.entity.enums.ReportStatus;
import com.niit.qgj.notify.NotificationEvent;
import com.niit.qgj.notify.NotificationPublisher;
import com.niit.qgj.entity.enums.AudienceType;
import com.niit.qgj.entity.enums.Channel;
import com.niit.qgj.service.TaskAssignmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TaskAssignmentServiceImpl implements TaskAssignmentService {
    private final TaskAssignmentDao dao;
    private final TaskDao taskDao;
    private final DisasterEventDao eventDao;
    private final DisasterReportDao reportDao;
    private final NotificationPublisher publisher;
    
    public TaskAssignmentServiceImpl(TaskAssignmentDao dao, TaskDao taskDao, DisasterEventDao eventDao, 
                                     DisasterReportDao reportDao, NotificationPublisher publisher) {
        this.dao = dao;
        this.taskDao = taskDao;
        this.eventDao = eventDao;
        this.reportDao = reportDao;
        this.publisher = publisher;
    }
    public List<TaskAssignment> list() { return dao.findAll(); }
    public Optional<TaskAssignment> get(Long id) { return dao.findById(id); }
    public TaskAssignment create(TaskAssignment entity) {
        dao.insert(entity);
        try {
            Long taskId = entity.getTask() != null ? entity.getTask().getId() : null;
            if (taskId != null) {
                Optional<Task> tOpt = taskDao.findById(taskId);
                if (tOpt.isPresent()) {
                    Task t = tOpt.get();
                    DisasterEvent ev = t.getEvent();
                    if (ev != null && ev.getStatus() != EventStatus.已关闭并归档) {
                        ev.setStatus(EventStatus.处置进行中);
                        eventDao.update(ev);
                    }
                    if (t.getStatus() == null || t.getStatus() == TaskStatus.已创建待分派 || t.getStatus() == TaskStatus.已指派执行人) {
                        t.setStatus(TaskStatus.已指派执行人);
                        taskDao.update(t);
                    }
                }
            }
        } catch (Exception ignored) {}
        return entity;
    }
    public Optional<TaskAssignment> update(Long id, TaskAssignment entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            try {
                Long taskId = entity.getTask() != null && entity.getTask().getId() != null ? entity.getTask().getId() : (ex.getTask() != null ? ex.getTask().getId() : null);
                Task t = taskId != null ? taskDao.findById(taskId).orElse(null) : null;
                if (t != null) {
                    if (entity.getStatus() == AssignmentStatus.执行中) {
                        t.setStatus(TaskStatus.执行中);
                        taskDao.update(t);
                        DisasterEvent ev = t.getEvent();
                        if (ev != null && ev.getStatus() != EventStatus.已关闭并归档) {
                            ev.setStatus(EventStatus.处置进行中);
                            eventDao.update(ev);
                        }
                    }
                    if (entity.getStatus() == AssignmentStatus.已完成) {
                        if (entity.getAssigneeType() == AssignmentType.救援队伍) {
                            Long teamId = entity.getAssigneeTeam() != null ? entity.getAssigneeTeam().getId() : (ex.getAssigneeTeam() != null ? ex.getAssigneeTeam().getId() : null);
                            if (teamId != null) {
                                List<TaskAssignment> allForTask = dao.findAll();
                                for (TaskAssignment ta : allForTask) {
                                    Long taTaskId = ta.getTask() != null ? ta.getTask().getId() : null;
                                    Long taTeamId = ta.getAssigneeTeam() != null ? ta.getAssigneeTeam().getId() : null;
                                    if (taTaskId != null && taTeamId != null && taTaskId.equals(taskId) && taTeamId.equals(teamId)) {
                                        if (ta.getStatus() != AssignmentStatus.已完成 && ta.getStatus() != AssignmentStatus.已取消) {
                                            ta.setStatus(AssignmentStatus.已完成);
                                            ta.setFinishedAt(LocalDateTime.now());
                                            dao.update(ta);
                                        }
                                    }
                                }
                            }
                        }
                        List<TaskAssignment> all = dao.findAll();
                        boolean allDone = all.stream()
                                .filter(a -> a.getTask() != null && a.getTask().getId() != null && a.getTask().getId().equals(taskId))
                                .allMatch(a -> a.getStatus() == AssignmentStatus.已完成 || a.getStatus() == AssignmentStatus.已取消);
                        if (allDone) {
                            t.setStatus(TaskStatus.已完成);
                            taskDao.update(t);
                            DisasterEvent ev = t.getEvent();
                            if (ev != null) {
                                List<Task> tasks = taskDao.findAll();
                                boolean allTasksDone = tasks.stream()
                                        .filter(x -> x.getEvent() != null && x.getEvent().getId() != null && x.getEvent().getId().equals(ev.getId()))
                                        .allMatch(x -> x.getStatus() == TaskStatus.已完成 || x.getStatus() == TaskStatus.已取消);
                                if (allTasksDone) {
                                    ev.setStatus(EventStatus.已关闭并归档);
                                    eventDao.update(ev);
                                }
                            }
                            if (publisher != null) {
                                NotificationEvent evt = new NotificationEvent();
                                evt.sceneCode = "assignment_complete";
                                evt.channel = Channel.站内通知;
                                evt.title = "任务已完成";
                                evt.content = "任务" + String.valueOf(t.getTitle()) + "已完成";
                                evt.audienceType = AudienceType.角色群体;
                                evt.role = "管理员";
                                publisher.publish(evt);
                            }
                        }
                    }
                }
            } catch (Exception ignored) {}
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }

    @Override
    @Transactional
    public Optional<TaskAssignment> acceptAssignment(Long id) {
        return dao.findById(id).map(assignment -> {
            assignment.setStatus(AssignmentStatus.已接受);
            assignment.setAcceptedAt(LocalDateTime.now());
            dao.update(assignment);
            
            // 发送通知到管理员后台
            sendNotificationToAdmin("任务已接受", "志愿者已接受任务指派");
            return assignment;
        });
    }

    @Override
    @Transactional
    public Optional<TaskAssignment> rejectAssignment(Long id) {
        return dao.findById(id).map(assignment -> {
            assignment.setStatus(AssignmentStatus.已拒绝);
            dao.update(assignment);
            
            // 发送通知到管理员后台
            sendNotificationToAdmin("任务已拒绝", "志愿者已拒绝任务指派，请重新分配");
            return assignment;
        });
    }

    @Override
    @Transactional
    public Optional<TaskAssignment> confirmRealDisaster(Long id) {
        return dao.findById(id).map(assignment -> {
            assignment.setStatus(AssignmentStatus.执行中);
            assignment.setStartedAt(LocalDateTime.now());
            dao.update(assignment);
            
            // 更新任务状态为执行中
            Task task = assignment.getTask();
            if (task != null) {
                task.setStatus(TaskStatus.执行中);
                taskDao.update(task);
                
                // 更新灾情上报状态为已验证有效
                updateDisasterReportStatus(task, ReportStatus.已验证为有效);
            }
            
            // 发送通知到管理员后台
            sendNotificationToAdmin("确认真实险情", "救援人员已确认险情为真实，任务开始执行");
            
            // 向所有用户推送避险通知
            sendDisasterWarningToAllUsers(task);
            
            return assignment;
        });
    }

    @Override
    @Transactional
    public Optional<TaskAssignment> confirmFakeReport(Long id) {
        return dao.findById(id).map(assignment -> {
            assignment.setStatus(AssignmentStatus.已取消);
            assignment.setStartedAt(LocalDateTime.now());
            assignment.setFinishedAt(LocalDateTime.now());
            dao.update(assignment);
            
            // 更新任务状态为已取消
            Task task = assignment.getTask();
            if (task != null) {
                task.setStatus(TaskStatus.已取消);
                taskDao.update(task);
                
                // 更新灾情上报状态为已驳回无效上报
                updateDisasterReportStatus(task, ReportStatus.已驳回无效上报);
            }
            
            // 发送通知到管理员后台
            sendNotificationToAdmin("确认虚假上报", "救援人员已确认为虚假上报，任务已取消");
            return assignment;
        });
    }

    @Override
    @Transactional
    public Optional<TaskAssignment> completeAssignment(Long id) {
        return dao.findById(id).map(assignment -> {
            assignment.setStatus(AssignmentStatus.已完成);
            assignment.setFinishedAt(LocalDateTime.now());
            dao.update(assignment);
            
            // 更新任务状态为已完成
            Task task = assignment.getTask();
            if (task != null) {
                task.setStatus(TaskStatus.已完成);
                taskDao.update(task);
                
                // 更新灾情上报状态为已处置完成
                updateDisasterReportStatus(task, ReportStatus.已处置完成);
                
                // 更新灾情事件状态
                DisasterEvent event = task.getEvent();
                if (event != null) {
                    event.setStatus(EventStatus.已关闭并归档);
                    eventDao.update(event);
                }
            }
            
            // 发送通知到管理员后台
            sendNotificationToAdmin("任务已完成", "救援任务已完成");
            return assignment;
        });
    }

    @Override
    public List<Long> getAvailableVolunteers(Long taskId) {
        // 获取该任务已拒绝的志愿者ID列表
        List<TaskAssignment> allAssignments = dao.findAll();
        List<Long> rejectedUserIds = allAssignments.stream()
                .filter(a -> a.getTask() != null && a.getTask().getId() != null && a.getTask().getId().equals(taskId))
                .filter(a -> a.getStatus() == AssignmentStatus.已拒绝)
                .filter(a -> a.getAssigneeUser() != null)
                .map(a -> a.getAssigneeUser().getId())
                .collect(Collectors.toList());
        
        // 返回排除已拒绝志愿者后的可用志愿者列表
        // 注：实际实现需要从UserDao获取所有志愿者，这里返回已拒绝的ID列表供调用方排除
        return rejectedUserIds;
    }

    /**
     * 更新灾情上报状态
     */
    private void updateDisasterReportStatus(Task task, ReportStatus status) {
        if (task == null || task.getEvent() == null) return;
        try {
            // 通过任务关联的事件找到对应的灾情上报
            DisasterEvent event = task.getEvent();
            List<DisasterReport> reports = reportDao.findAll();
            for (DisasterReport report : reports) {
                // 根据事件ID或其他关联字段匹配
                if (report.getTitle() != null && event.getTitle() != null 
                    && report.getTitle().equals(event.getTitle())) {
                    report.setStatus(status);
                    reportDao.update(report);
                    break;
                }
            }
        } catch (Exception ignored) {}
    }

    /**
     * 发送通知到管理员后台
     */
    private void sendNotificationToAdmin(String title, String content) {
        if (publisher != null) {
            NotificationEvent evt = new NotificationEvent();
            evt.sceneCode = "task_status_change";
            evt.channel = Channel.站内通知;
            evt.title = title;
            evt.content = content;
            evt.audienceType = AudienceType.角色群体;
            evt.role = "管理员";
            publisher.publish(evt);
        }
    }

    /**
     * 向所有用户推送避险通知
     */
    private void sendDisasterWarningToAllUsers(Task task) {
        if (publisher != null && task != null) {
            NotificationEvent evt = new NotificationEvent();
            evt.sceneCode = "disaster_warning";
            evt.channel = Channel.电子邮件;
            evt.title = "【紧急】灾情预警通知";
            evt.content = "发现真实灾情：" + (task.getTitle() != null ? task.getTitle() : "未知") 
                        + "，请注意避险！";
            evt.audienceType = AudienceType.全体用户;
            publisher.publish(evt);
        }
    }
}
