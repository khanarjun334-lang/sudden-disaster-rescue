package com.niit.qgj.mapper;

import com.niit.qgj.entity.DisasterEventReport;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DisasterEventReportMapper {
    List<DisasterEventReport> selectAll();
    DisasterEventReport selectById(@Param("id") Long id);
    int insert(DisasterEventReport entity);
    int update(DisasterEventReport entity);
    int deleteById(@Param("id") Long id);
    List<DisasterEventReport> selectPage(@Param("offset") int offset, @Param("limit") int limit);
    long countAll();
}