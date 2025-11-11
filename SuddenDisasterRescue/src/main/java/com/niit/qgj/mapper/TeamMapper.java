package com.niit.qgj.mapper;

import com.niit.qgj.entity.Team;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TeamMapper {
    List<Team> selectAll();
    Team selectById(@Param("id") Long id);
    int insert(Team entity);
    int update(Team entity);
    int deleteById(@Param("id") Long id);
    List<Team> selectPage(@Param("offset") int offset, @Param("limit") int limit);
    long countAll();
}