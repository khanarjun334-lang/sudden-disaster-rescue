package com.niit.qgj.mapper;

import com.niit.qgj.entity.MessageRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MessageRecordMapper {
    List<MessageRecord> selectAll();
    MessageRecord selectById(@Param("id") Long id);
    int insert(MessageRecord entity);
    int update(MessageRecord entity);
    int deleteById(@Param("id") Long id);
    List<MessageRecord> selectPage(@Param("offset") int offset, @Param("limit") int limit);
    long countAll();
    int insertBatch(@Param("list") java.util.List<MessageRecord> list);
    java.util.List<MessageRecord> selectByTraceIds(@Param("traceIds") java.util.List<String> traceIds);
    int markDeliveredById(@Param("id") Long id, @Param("userId") Long userId, @Param("ts") java.time.LocalDateTime ts);
    int markAllDeliveredByUserId(@Param("userId") Long userId, @Param("ts") java.time.LocalDateTime ts);
}