package com.niit.qgj.mapper;

import com.niit.qgj.entity.DisasterReport;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DisasterReportMapper {
    List<DisasterReport> selectAll();
    DisasterReport selectById(@Param("id") Long id);
    int insert(DisasterReport entity);
    int update(DisasterReport entity);
    int deleteById(@Param("id") Long id);
    List<DisasterReport> selectPage(@Param("offset") int offset, @Param("limit") int limit);
    long countAll();
}