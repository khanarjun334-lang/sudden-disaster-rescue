package com.niit.qgj.service;

import com.niit.qgj.entity.Task;

import java.util.List;
import java.util.Optional;

public interface TaskService {
    List<Task> list();
    Optional<Task> get(Long id);
    Task create(Task entity);
    Optional<Task> update(Long id, Task entity);
    boolean delete(Long id);
    List<Task> listByUser(Long userId);
    List<com.niit.qgj.dto.MyTaskItemDTO> listMyItems(Long userId, String status, Long eventId, Boolean includeCancelled);
}
