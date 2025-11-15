package com.niit.qgj.service.impl;

import com.niit.qgj.dao.PushStrategyDao;
import com.niit.qgj.dao.MessageRecordDao;
import com.niit.qgj.entity.PushStrategy;
import com.niit.qgj.entity.MessageRecord;
import com.niit.qgj.entity.MessageTemplate;
import com.niit.qgj.entity.enums.Channel;
import com.niit.qgj.entity.enums.AudienceType;
import com.niit.qgj.entity.enums.MessageStatus;
import com.niit.qgj.service.PushStrategyService;
import com.niit.qgj.dao.MessageTemplateDao;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.niit.qgj.websocket.NotificationWebSocketHandler;
import com.niit.qgj.notify.NotificationEvent;
import com.niit.qgj.notify.NotificationPublisher;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PushStrategyServiceImpl implements PushStrategyService {
    private static final Logger log = LoggerFactory.getLogger(PushStrategyServiceImpl.class);
    private final PushStrategyDao dao;
    private final MessageRecordDao recordDao;
    private final MessageTemplateDao templateDao;
    private final NotificationWebSocketHandler wsHandler;
    private final ObjectMapper mapper;
    private final NotificationPublisher publisher;
    public PushStrategyServiceImpl(PushStrategyDao dao, MessageRecordDao recordDao, MessageTemplateDao templateDao, NotificationWebSocketHandler wsHandler, ObjectMapper mapper, NotificationPublisher publisher) {
        this.dao = dao; this.recordDao = recordDao; this.templateDao = templateDao; this.wsHandler = wsHandler; this.mapper = mapper; this.publisher = publisher;
    }
    public List<PushStrategy> list() { return dao.findAll(); }
    public Optional<PushStrategy> get(Long id) { return dao.findById(id); }
    public PushStrategy create(PushStrategy entity) {
        if (entity.getTemplate()!=null && entity.getTemplate().getId()!=null) {
            MessageTemplate tpl = templateDao.findById(entity.getTemplate().getId()).orElse(null);
            if (tpl != null) {
                entity.setTemplate(tpl);
                entity.setChannel(tpl.getChannel());
            }
        }
        dao.insert(entity);
        try {
            NotificationEvent evt = new NotificationEvent();
            evt.sceneCode = "PUSH_STRATEGY";
            evt.channel = entity.getChannel();
            evt.title = entity.getTemplate()!=null?entity.getTemplate().getTitle():"通知";
            evt.content = entity.getTemplate()!=null?entity.getTemplate().getContentTemplate():"通知内容";
            if (entity.getUser()!=null) {
                evt.audienceType = AudienceType.指定用户;
                evt.receiverUserId = entity.getUser().getId();
            } else if (entity.getRole()!=null && !entity.getRole().isEmpty()) {
                evt.audienceType = AudienceType.角色群体;
            } else {
                evt.audienceType = AudienceType.全体用户;
            }
            evt.templateId = entity.getTemplate()!=null?entity.getTemplate().getId():null;
            evt.strategyId = entity.getId();
            log.info("通知上传MQ-{}-受众:{}", evt.content, evt.audienceType + (evt.receiverUserId!=null?("#"+evt.receiverUserId):""));
            publisher.publish(evt);
        } catch (Exception e) { log.warn("publish notification failed: {}", e.getMessage()); }
        return entity;
    }
    public Optional<PushStrategy> update(Long id, PushStrategy entity) {
        return dao.findById(id).map(ex -> {
            entity.setId(id);
            if (entity.getTemplate()!=null && entity.getTemplate().getId()!=null) {
                MessageTemplate tpl = templateDao.findById(entity.getTemplate().getId()).orElse(null);
                if (tpl != null) {
                    entity.setTemplate(tpl);
                    entity.setChannel(tpl.getChannel());
                }
            }
            dao.update(entity);
            return entity;
        });
    }
    public boolean delete(Long id) { return dao.deleteById(id) > 0; }
}