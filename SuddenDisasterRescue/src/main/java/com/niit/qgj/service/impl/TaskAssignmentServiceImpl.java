package com.niit.qgj.service.impl;

import com.niit.qgj.dao.TaskAssignmentDao;
import com.niit.qgj.dao.TaskDao;
import com.niit.qgj.dao.DisasterEventDao;
import com.niit.qgj.entity.TaskAssignment;
import com.niit.qgj.entity.Task;
import com.niit.qgj.entity.DisasterEvent;
import com.niit.qgj.entity.enums.AssignmentStatus;
import com.niit.qgj.entity.enums.AssignmentType;
import com.niit.qgj.entity.enums.TaskStatus;
import com.niit.qgj.entity.enums.EventStatus;
import com.niit.qgj.notify.NotificationEvent;
import com.niit.qgj.notify.NotificationPublisher;
import com.niit.qgj.entity.enums.AudienceType;
import com.niit.qgj.entity.enums.Channel;
import com.niit.qgj.service.TaskAssignmentService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TaskAssignmentServiceImpl implements TaskAssignmentService {
    private final TaskAssignmentDao dao;
    private final TaskDao taskDao;
    private final DisasterEventDao eventDao;
    private final NotificationPublisher publisher;
    public TaskAssignmentServiceImpl(TaskAssignmentDao dao, TaskDao taskDao, DisasterEventDao eventDao, NotificationPublisher publisher) {
        this.dao = dao;
        this.taskDao = taskDao;
        this.eventDao = eventDao;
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
}
