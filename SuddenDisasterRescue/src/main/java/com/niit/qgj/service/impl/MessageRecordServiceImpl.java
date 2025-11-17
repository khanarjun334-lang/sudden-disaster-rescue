package com.niit.qgj.service.impl;

import com.niit.qgj.dao.MessageRecordDao;
import com.niit.qgj.entity.MessageRecord;
import com.niit.qgj.service.MessageRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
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

    private static final Logger log = LoggerFactory.getLogger(MessageRecordServiceImpl.class);

    @Transactional
    public boolean markDelivered(Long id, Long operatorUserId, boolean admin) {
        Long guard = admin ? null : operatorUserId;
        int n = dao.markDeliveredById(id, guard, java.time.LocalDateTime.now());
        log.info("notification.markDelivered id={} operator={} admin={} affected={}", id, operatorUserId, admin, n);
        return n > 0;
    }

    @Transactional
    public int markAllDeliveredForUser(Long targetUserId, Long operatorUserId, boolean admin) {
        Long uid = admin ? targetUserId : operatorUserId;
        int n = dao.markAllDeliveredByUserId(uid, java.time.LocalDateTime.now());
        log.info("notification.markAllDelivered targetUser={} operator={} admin={} affected={}", targetUserId, operatorUserId, admin, n);
        return n;
    }
}