package com.niit.qgj.notify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.niit.qgj.dao.MessageRecordDao;
import com.niit.qgj.entity.MessageRecord;
import com.niit.qgj.entity.User;
import com.niit.qgj.entity.enums.MessageStatus;
import com.niit.qgj.websocket.NotificationWebSocketHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NotificationConsumer {
    private final MessageRecordDao recordDao;
    private final NotificationWebSocketHandler wsHandler;
    private final ObjectMapper mapper;

    public NotificationConsumer(MessageRecordDao recordDao, NotificationWebSocketHandler wsHandler, ObjectMapper mapper) {
        this.recordDao = recordDao; this.wsHandler = wsHandler; this.mapper = mapper;
    }

    @RabbitListener(queues = com.niit.qgj.config.RabbitMQConfig.QUEUE)
    public void onEvent(NotificationEvent evt) {
        try {
            org.slf4j.LoggerFactory.getLogger(NotificationConsumer.class)
                    .info("通知消费MQ-{}-受众:{}", evt.content, evt.audienceType + (evt.receiverUserId!=null?("#"+evt.receiverUserId):""));
            MessageRecord mr = new MessageRecord();
            mr.setSceneCode(evt.sceneCode!=null?evt.sceneCode:"PUSH_STRATEGY");
            mr.setChannel(evt.channel);
            mr.setTitle(evt.title);
            mr.setContent(evt.content);
            mr.setAudienceType(evt.audienceType);
            if (evt.receiverUserId != null) {
                User u = new User(); u.setId(evt.receiverUserId); mr.setReceiverUser(u);
            }
            if (evt.channel != null && ("平台公告".equals(evt.channel.name()) || "站内通知".equals(evt.channel.name()))) {
                mr.setStatus(MessageStatus.已发送);
                mr.setSentAt(LocalDateTime.now());
            } else {
                mr.setStatus(MessageStatus.待发送);
            }
            recordDao.insert(mr);
            String payload = mapper.writeValueAsString(mr);
            if (evt.receiverUserId != null) wsHandler.sendToUser(evt.receiverUserId, payload); else wsHandler.broadcast(payload);
        } catch (Exception ignored) {}
    }
}