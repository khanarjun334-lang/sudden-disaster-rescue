package com.niit.qgj.dao;

import com.niit.qgj.entity.MessageRecord;
import com.niit.qgj.mapper.MessageRecordMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MessageRecordDao {

    private final MessageRecordMapper mapper;

    public MessageRecordDao(MessageRecordMapper mapper) { this.mapper = mapper; }

    public List<MessageRecord> findAll() { return mapper.selectAll(); }

    public Optional<MessageRecord> findById(Long id) { return Optional.ofNullable(mapper.selectById(id)); }

    public int insert(MessageRecord entity) { return mapper.insert(entity); }

    public int update(MessageRecord entity) { return mapper.update(entity); }

    public int deleteById(Long id) { return mapper.deleteById(id); }

    public List<MessageRecord> findPage(int offset, int limit) { return mapper.selectPage(offset, limit); }

    public long countAll() { return mapper.countAll(); }
}