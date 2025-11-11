package com.niit.qgj.service.impl;

import com.niit.qgj.dao.MessageRecordDao;
import com.niit.qgj.entity.MessageRecord;
import com.niit.qgj.service.MessageRecordService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MessageRecordServiceImpl implements MessageRecordService {
    private final MessageRecordDao dao;
    public MessageRecordServiceImpl(MessageRecordDao dao) { this.dao = dao; }
    public List<MessageRecord> list() { return dao.findAll(); }
    public Optional<MessageRecord> get(Long id) { return dao.findById(id); }
    public MessageRecord create(MessageRecord entity) {
        dao.insert(entity);
        return entity;
    }
    public Optional<MessageRecord> update(Long id, MessageRecord entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }
}