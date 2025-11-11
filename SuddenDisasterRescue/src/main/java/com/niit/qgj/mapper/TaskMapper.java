package com.niit.qgj.mapper;

import com.niit.qgj.entity.Task;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TaskMapper {
    List<Task> selectAll();
    Task selectById(@Param("id") Long id);
    int insert(Task entity);
    int update(Task entity);
    int deleteById(@Param("id") Long id);
    List<Task> selectPage(@Param("offset") int offset, @Param("limit") int limit);
    long countAll();
}