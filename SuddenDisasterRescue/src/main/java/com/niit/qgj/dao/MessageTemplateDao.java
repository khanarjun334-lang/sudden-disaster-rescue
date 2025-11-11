package com.niit.qgj.dao;

import com.niit.qgj.entity.MessageTemplate;
import com.niit.qgj.mapper.MessageTemplateMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MessageTemplateDao {

    private final MessageTemplateMapper mapper;

    public MessageTemplateDao(MessageTemplateMapper mapper) { this.mapper = mapper; }

    public List<MessageTemplate> findAll() { return mapper.selectAll(); }

    public Optional<MessageTemplate> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }

    public int insert(MessageTemplate entity) { return mapper.insert(entity); }

    public int update(MessageTemplate entity) { return mapper.update(entity); }

    public int deleteById(Long id) { return mapper.deleteById(id); }

    public List<MessageTemplate> findPage(int offset, int limit) { return mapper.selectPage(offset, limit); }

    public long countAll() { return mapper.countAll(); }
}