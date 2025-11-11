package com.niit.qgj.mapper;

import com.niit.qgj.entity.PushStrategy;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PushStrategyMapper {
    List<PushStrategy> selectAll();
    PushStrategy selectById(@Param("id") Long id);
    int insert(PushStrategy entity);
    int update(PushStrategy entity);
    int deleteById(@Param("id") Long id);
    List<PushStrategy> selectPage(@Param("offset") int offset, @Param("limit") int limit);
    long countAll();
}