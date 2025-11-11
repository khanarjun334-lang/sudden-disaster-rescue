package com.niit.qgj.service.impl;

import com.niit.qgj.dao.MessageTemplateDao;
import com.niit.qgj.entity.MessageTemplate;
import com.niit.qgj.service.MessageTemplateService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MessageTemplateServiceImpl implements MessageTemplateService {
    private final MessageTemplateDao dao;
    public MessageTemplateServiceImpl(MessageTemplateDao dao) { this.dao = dao; }
    public List<MessageTemplate> list() { return dao.findAll(); }
    public Optional<MessageTemplate> get(Long id) { return dao.findById(id); }
    public MessageTemplate create(MessageTemplate entity) {
        dao.insert(entity);
        return entity;
    }
    public Optional<MessageTemplate> update(Long id, MessageTemplate entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }
}