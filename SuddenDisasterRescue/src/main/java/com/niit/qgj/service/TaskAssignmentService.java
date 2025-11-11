package com.niit.qgj.service;

import com.niit.qgj.entity.TaskAssignment;

import java.util.List;
import java.util.Optional;

public interface TaskAssignmentService {
    List<TaskAssignment> list();
    Optional<TaskAssignment> get(Long id);
    TaskAssignment create(TaskAssignment entity);
    Optional<TaskAssignment> update(Long id, TaskAssignment entity);
    boolean delete(Long id);
}