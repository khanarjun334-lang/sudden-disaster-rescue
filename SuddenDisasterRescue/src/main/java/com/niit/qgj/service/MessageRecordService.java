package com.niit.qgj.service;

import com.niit.qgj.entity.MessageRecord;

import java.util.List;
import java.util.Optional;

public interface MessageRecordService {
    List<MessageRecord> list();
    Optional<MessageRecord> get(Long id);
    MessageRecord create(MessageRecord entity);
    Optional<MessageRecord> update(Long id, MessageRecord entity);
    boolean delete(Long id);
    boolean markDelivered(Long id, Long operatorUserId, boolean admin);
    int markAllDeliveredForUser(Long targetUserId, Long operatorUserId, boolean admin);
}