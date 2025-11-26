package com.niit.qgj.service.impl;

import com.niit.qgj.dao.TaskAssignmentDao;
import com.niit.qgj.dao.TaskDao;
import com.niit.qgj.dao.TeamDao;
import com.niit.qgj.dao.TeamMemberDao;
import com.niit.qgj.entity.Task;
import com.niit.qgj.dto.MyTaskItemDTO;
import com.niit.qgj.service.TaskService;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TaskServiceImpl implements TaskService {
    private final TaskDao dao;
    private final TaskAssignmentDao assignmentDao;
    private final TeamMemberDao teamMemberDao;
    private final TeamDao teamDao;

    public TaskServiceImpl(TaskDao dao, TaskAssignmentDao assignmentDao, TeamMemberDao teamMemberDao, TeamDao teamDao) {
        this.dao = dao;
        this.assignmentDao = assignmentDao;
        this.teamMemberDao = teamMemberDao;
        this.teamDao = teamDao;
    }

    public List<Task> list() { return dao.findAll(); }
    public Optional<Task> get(Long id) { return dao.findById(id); }
    public Task create(Task entity) {
        dao.insert(entity);
        return entity;
    }
    public Optional<Task> update(Long id, Task entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }

    @Override
    public List<Task> listByUser(Long userId) {
        if (userId == null) return Collections.emptyList();
        try {
            List<Task> tasks = assignmentDao.findTasksForUser(userId, null, null, Boolean.FALSE);
            return tasks != null ? tasks : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @Override
    public List<MyTaskItemDTO> listMyItems(Long userId, String status, Long eventId, Boolean includeCancelled) {
        if (userId == null) return Collections.emptyList();
        try {
            List<MyTaskItemDTO> items = assignmentDao.findMyTaskItems(userId, status, eventId, includeCancelled);
            return items != null ? items : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
