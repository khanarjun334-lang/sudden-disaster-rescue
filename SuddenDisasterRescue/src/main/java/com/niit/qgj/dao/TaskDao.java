package com.niit.qgj.dao;

import com.niit.qgj.entity.Task;
import com.niit.qgj.mapper.TaskMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TaskDao {

    private final TaskMapper mapper;

    public TaskDao(TaskMapper mapper) { this.mapper = mapper; }

    public List<Task> findAll() { return mapper.selectAll(); }

    public Optional<Task> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }

    public int insert(Task entity) { return mapper.insert(entity); }

    public int update(Task entity) { return mapper.update(entity); }

    public int deleteById(Long id) { return mapper.deleteById(id); }

    public List<Task> findPage(int offset, int limit) { return mapper.selectPage(offset, limit); }

    public long countAll() { return mapper.countAll(); }
}