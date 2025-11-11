package com.niit.qgj.mapper;

import com.niit.qgj.entity.DisasterEvent;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DisasterEventMapper {
    List<DisasterEvent> selectAll();
    DisasterEvent selectById(@Param("id") Long id);
    int insert(DisasterEvent entity);
    int update(DisasterEvent entity);
    int deleteById(@Param("id") Long id);
    List<DisasterEvent> selectPage(@Param("offset") int offset, @Param("limit") int limit);
    long countAll();
}