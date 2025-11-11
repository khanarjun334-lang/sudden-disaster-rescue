package com.niit.qgj.mapper;

import com.niit.qgj.entity.MessageTemplate;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MessageTemplateMapper {
    List<MessageTemplate> selectAll();
    MessageTemplate selectById(@Param("id") Long id);
    int insert(MessageTemplate entity);
    int update(MessageTemplate entity);
    int deleteById(@Param("id") Long id);
    List<MessageTemplate> selectPage(@Param("offset") int offset, @Param("limit") int limit);
    long countAll();
}