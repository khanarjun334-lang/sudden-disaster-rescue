package com.niit.qgj.notify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.niit.qgj.dao.MessageRecordDao;
import com.niit.qgj.dao.UserDao;
import com.niit.qgj.dao.PushStrategyDao;
import com.niit.qgj.entity.MessageRecord;
import com.niit.qgj.entity.User;
import com.niit.qgj.entity.PushStrategy;
import com.niit.qgj.entity.enums.MessageStatus;
import com.niit.qgj.entity.enums.UserStatus;
import com.niit.qgj.entity.enums.Channel;
import com.niit.qgj.entity.enums.AudienceType;
import com.niit.qgj.entity.enums.UserType;
import com.niit.qgj.websocket.NotificationWebSocketHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationConsumer {
    private final MessageRecordDao recordDao;
    private final NotificationWebSocketHandler wsHandler;
    private final ObjectMapper mapper;
    private final UserDao userDao;
    private final PushStrategyDao pushStrategyDao;

    public NotificationConsumer(MessageRecordDao recordDao, NotificationWebSocketHandler wsHandler, ObjectMapper mapper, UserDao userDao, PushStrategyDao pushStrategyDao) {
        this.recordDao = recordDao; this.wsHandler = wsHandler; this.mapper = mapper; this.userDao = userDao; this.pushStrategyDao = pushStrategyDao;
    }

    @RabbitListener(queues = com.niit.qgj.config.RabbitMQConfig.QUEUE)
    public void onEvent(NotificationEvent evt) {
        try {
            org.slf4j.LoggerFactory.getLogger(NotificationConsumer.class)
                    .info("通知消费MQ-{}-受众:{}", evt.content, evt.audienceType + (evt.receiverUserId!=null?("#"+evt.receiverUserId):""));
            if (evt.audienceType == AudienceType.指定用户 && evt.receiverUserId != null) {
                MessageRecord mr = baseRecord(evt);
                User u = new User(); u.setId(evt.receiverUserId); mr.setReceiverUser(u);
                mr.setTraceId(java.util.UUID.randomUUID().toString());
                recordDao.insert(mr);
                String payload = mapper.writeValueAsString(mr);
                wsHandler.sendToUser(evt.receiverUserId, payload);
                return;
            }

            List<User> candidates;
            if (evt.audienceType == AudienceType.角色群体) {
                String roleText = resolveRoleText(evt);
                if (roleText != null && !roleText.isEmpty()) {
                    final String rt = roleText;
                    candidates = userDao.findAll().stream().filter(u -> matchRole(u.getUserType(), rt)).collect(Collectors.toList());
                } else {
                    candidates = java.util.Collections.emptyList();
                }
            } else if (evt.audienceType == AudienceType.全体用户) {
                candidates = userDao.findAll();
            } else {
                candidates = java.util.Collections.emptyList();
            }

            List<User> targets = candidates.stream()
                    .filter(u -> u.getStatus() == UserStatus.正常可用)
                    .filter(u -> channelEligible(evt.channel, u))
                    .collect(Collectors.toList());

            if (!targets.isEmpty()) {
                java.util.List<MessageRecord> batch = new java.util.ArrayList<>();
                java.util.List<Long> uids = new java.util.ArrayList<>();
                for (User tu : targets) {
                    MessageRecord mr = baseRecord(evt);
                    mr.setReceiverUser(new User());
                    mr.getReceiverUser().setId(tu.getId());
                    mr.setTraceId(java.util.UUID.randomUUID().toString());
                    batch.add(mr);
                    uids.add(tu.getId());
                }
                recordDao.insertBatch(batch);
                java.util.List<String> tids = batch.stream().map(MessageRecord::getTraceId).collect(java.util.stream.Collectors.toList());
                java.util.List<MessageRecord> saved = recordDao.findByTraceIds(tids);
                java.util.Map<Long, MessageRecord> idxMap = saved.stream().filter(x->x.getReceiverUser()!=null && x.getReceiverUser().getId()!=null).collect(java.util.stream.Collectors.toMap(x->x.getReceiverUser().getId(), x->x, (a,b)->a));
                for (Long uid : uids) {
                    MessageRecord r = idxMap.get(uid);
                    if (r != null) {
                        String payload = mapper.writeValueAsString(r);
                        wsHandler.sendToUser(uid, payload);
                    }
                }
            } else {
                MessageRecord mr = baseRecord(evt);
                mr.setTraceId(java.util.UUID.randomUUID().toString());
                recordDao.insert(mr);
                String payload = mapper.writeValueAsString(mr);
                wsHandler.broadcast(payload);
            }
        } catch (Exception ignored) {}
    }

    private String resolveRoleText(NotificationEvent evt) {
        String roleText = null;
        try {
            java.lang.reflect.Field f = evt.getClass().getDeclaredField("role");
            f.setAccessible(true);
            Object v = f.get(evt);
            roleText = v == null ? null : String.valueOf(v);
        } catch (Exception ignored) {}
        if ((roleText == null || roleText.isEmpty()) && evt.strategyId != null) {
            try { roleText = pushStrategyDao.findById(evt.strategyId).map(PushStrategy::getRole).orElse(null); } catch (Exception ignored) {}
        }
        return roleText;
    }

    private boolean channelEligible(Channel ch, User u) {
        if (ch == null) return true;
        switch (ch) {
            case 短信:
                return u.getPhone() != null && !u.getPhone().isEmpty();
            case 电子邮件:
                return u.getEmail() != null && !u.getEmail().isEmpty();
            default:
                return true;
        }
    }

    private MessageRecord baseRecord(NotificationEvent evt) {
        MessageRecord mr = new MessageRecord();
        mr.setSceneCode(evt.sceneCode!=null?evt.sceneCode:"PUSH_STRATEGY");
        mr.setChannel(evt.channel);
        mr.setTitle(evt.title);
        mr.setContent(evt.content);
        mr.setAudienceType(evt.audienceType);
        if (evt.channel != null && ("平台公告".equals(evt.channel.name()) || "站内通知".equals(evt.channel.name()))) {
            mr.setStatus(MessageStatus.已发送);
            mr.setSentAt(LocalDateTime.now());
        } else {
            mr.setStatus(MessageStatus.待发送);
        }
        return mr;
    }

    private boolean matchRole(UserType ut, String roleText) {
        if (ut == null || roleText == null) return false;
        String r = roleText.trim();
        if (r.contains("管理员")) return ut == UserType.管理员;
        if (r.contains("志愿者")) return ut == UserType.志愿者;
        if (r.contains("队伍成员") || r.contains("团队成员")) return ut == UserType.队伍成员;
        if (r.contains("用户")) return ut == UserType.用户;
        return false;
    }
}