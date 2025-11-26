package com.niit.qgj.mapper;

import com.niit.qgj.entity.VolunteerApplication;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface VolunteerApplicationMapper {
    VolunteerApplication selectById(@Param("id") Long id);
    VolunteerApplication selectLatestByUserId(@Param("userId") Long userId);
    List<VolunteerApplication> selectPage(@Param("status") String status,
                                          @Param("offset") int offset,
                                          @Param("size") int size);
    long countByStatus(@Param("status") String status);
    int insert(VolunteerApplication entity);
    int update(VolunteerApplication entity);
    void initDDL();
}
