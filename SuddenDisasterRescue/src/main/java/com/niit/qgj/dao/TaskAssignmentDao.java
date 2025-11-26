package com.niit.qgj.dao;

import com.niit.qgj.entity.TaskAssignment;
import com.niit.qgj.entity.Task;
import com.niit.qgj.dto.MyTaskItemDTO;
import com.niit.qgj.mapper.TaskAssignmentMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TaskAssignmentDao {

    private final TaskAssignmentMapper mapper;

    public TaskAssignmentDao(TaskAssignmentMapper mapper) { this.mapper = mapper; }

    public List<TaskAssignment> findAll() { return mapper.selectAll(); }

    public Optional<TaskAssignment> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }

    public int insert(TaskAssignment entity) { return mapper.insert(entity); }

    public int update(TaskAssignment entity) { return mapper.update(entity); }

    public int deleteById(Long id) { return mapper.deleteById(id); }

    public List<TaskAssignment> findPage(int offset, int limit) { return mapper.selectPage(offset, limit); }

    public long countAll() { return mapper.countAll(); }

    public List<Task> findTasksForUser(Long userId, String status, Long eventId, Boolean includeCancelled) {
        return mapper.selectTasksForUser(userId, status, eventId, includeCancelled);
    }

    public List<MyTaskItemDTO> findMyTaskItems(Long userId, String status, Long eventId, Boolean includeCancelled) {
        return mapper.selectMyTaskItems(userId, status, eventId, includeCancelled);
    }
}
