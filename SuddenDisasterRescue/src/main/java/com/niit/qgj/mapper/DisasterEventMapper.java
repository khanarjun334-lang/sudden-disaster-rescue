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
    DisasterEvent selectNearbyByTitleRecent(@Param("title") String title,
                                            @Param("latMin") java.math.BigDecimal latMin,
                                            @Param("latMax") java.math.BigDecimal latMax,
                                            @Param("lngMin") java.math.BigDecimal lngMin,
                                            @Param("lngMax") java.math.BigDecimal lngMax);
}