package com.niit.qgj.mapper;

import com.niit.qgj.entity.Command;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CommandMapper {
    List<Command> selectAll();
    Command selectById(@Param("id") Long id);
    int insert(Command entity);
    int update(Command entity);
    int deleteById(@Param("id") Long id);
    List<Command> selectPage(@Param("offset") int offset, @Param("limit") int limit);
    long countAll();
}