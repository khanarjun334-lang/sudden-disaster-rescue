package com.niit.qgj.service.impl;

import com.niit.qgj.dao.TaskDao;
import com.niit.qgj.entity.Task;
import com.niit.qgj.service.TaskService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TaskServiceImpl implements TaskService {
    private final TaskDao dao;

    public TaskServiceImpl(TaskDao dao) { this.dao = dao; }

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
}