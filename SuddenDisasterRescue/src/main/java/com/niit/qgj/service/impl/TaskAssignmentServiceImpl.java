package com.niit.qgj.service.impl;

import com.niit.qgj.dao.TaskAssignmentDao;
import com.niit.qgj.entity.TaskAssignment;
import com.niit.qgj.service.TaskAssignmentService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TaskAssignmentServiceImpl implements TaskAssignmentService {
    private final TaskAssignmentDao dao;
    public TaskAssignmentServiceImpl(TaskAssignmentDao dao) { this.dao = dao; }
    public List<TaskAssignment> list() { return dao.findAll(); }
    public Optional<TaskAssignment> get(Long id) { return dao.findById(id); }
    public TaskAssignment create(TaskAssignment entity) {
        dao.insert(entity);
        return entity;
    }
    public Optional<TaskAssignment> update(Long id, TaskAssignment entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }
}