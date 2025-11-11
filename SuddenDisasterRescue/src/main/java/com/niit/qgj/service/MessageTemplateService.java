package com.niit.qgj.service;

import com.niit.qgj.entity.MessageTemplate;

import java.util.List;
import java.util.Optional;

public interface MessageTemplateService {
    List<MessageTemplate> list();
    Optional<MessageTemplate> get(Long id);
    MessageTemplate create(MessageTemplate entity);
    Optional<MessageTemplate> update(Long id, MessageTemplate entity);
    boolean delete(Long id);
}