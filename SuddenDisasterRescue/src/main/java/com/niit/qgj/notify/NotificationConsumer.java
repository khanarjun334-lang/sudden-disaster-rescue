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
    private final com.niit.qgj.sms.SmsProvider smsProvider;
    private final com.niit.qgj.dao.MessageTemplateDao templateDao;

    public NotificationConsumer(MessageRecordDao recordDao,
                                NotificationWebSocketHandler wsHandler,
                                ObjectMapper mapper,
                                UserDao userDao,
                                PushStrategyDao pushStrategyDao,
                                com.niit.qgj.sms.SmsProvider smsProvider,
                                com.niit.qgj.dao.MessageTemplateDao templateDao) {
        this.recordDao = recordDao;
        this.wsHandler = wsHandler;
        this.mapper = mapper;
        this.userDao = userDao;
        this.pushStrategyDao = pushStrategyDao;
        this.smsProvider = smsProvider;
        this.templateDao = templateDao;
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
                if (evt.channel == Channel.短信) {
                    userDao.findById(evt.receiverUserId).ifPresent(uu -> sendSmsForRecord(evt, uu, mr));
                }
                return;
            }

            List<User> candidates;
            if (evt.audienceType == AudienceType.角色群体) {
                String roleText = resolveRoleText(evt);
                if (roleText != null && !roleText.isEmpty()) {
                    final String rt = roleText;
                    if (rt.contains("管理员")) {
                        try {
                            candidates = userDao.findAdmins();
                        } catch (Exception ignored) {
                            candidates = userDao.findAll().stream().filter(u -> matchRole(u.getUserType(), rt)).collect(Collectors.toList());
                        }
                    } else {
                        candidates = userDao.findAll().stream().filter(u -> matchRole(u.getUserType(), rt)).collect(Collectors.toList());
                    }
                } else {
                    candidates = java.util.Collections.emptyList();
                }
            } else if (evt.audienceType == AudienceType.全体用户) {
                candidates = userDao.findAll();
            } else {
                candidates = java.util.Collections.emptyList();
            }

            org.slf4j.LoggerFactory.getLogger(NotificationConsumer.class)
                    .info("通知消费候选用户数: {}", candidates!=null?candidates.size():0);

            List<User> targets = candidates.stream()
                    .filter(u -> u.getStatus() == UserStatus.正常可用)
                    .filter(u -> channelEligible(evt.channel, u))
                    .collect(Collectors.toList());

            org.slf4j.LoggerFactory.getLogger(NotificationConsumer.class)
                    .info("通知消费最终发送目标数: {} (channel={})", targets!=null?targets.size():0, evt.channel);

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
                        if (evt.channel == Channel.短信) {
                            for (User tu : targets) {
                                if (tu.getId().equals(uid)) { sendSmsForRecord(evt, tu, r); break; }
                            }
                        }
                    }
                }
            } else {
                MessageRecord mr = baseRecord(evt);
                if (evt.channel == Channel.短信) {
                    mr.setStatus(MessageStatus.发送失败);
                }
                mr.setTraceId(java.util.UUID.randomUUID().toString());
                recordDao.insert(mr);
                String payload = mapper.writeValueAsString(mr);
                wsHandler.broadcast(payload);
                if (evt.channel == Channel.短信) {
                    org.slf4j.LoggerFactory.getLogger(NotificationConsumer.class)
                            .warn("SMS跳过发送：无符合条件的目标用户（可能无管理员或无手机号）");
                }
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

    private void sendSmsForRecord(NotificationEvent evt, User u, MessageRecord r) {
        if (smsProvider == null || u == null) return;
        String phone = u.getPhone();
        if (phone == null || phone.trim().isEmpty()) return;
        String[] sp = splitPhone(phone);
        String cc = sp[0];
        String local = sp[1];
        String alias = resolveAlias(evt);
        java.util.Map<String, String> params = java.util.Collections.emptyMap();
        boolean ok = false;
        try {
            org.slf4j.LoggerFactory.getLogger(NotificationConsumer.class).info("SMS try send alias={} to={}#{}, record={}", alias, cc, local, r.getId());
            ok = smsProvider.sendTemplateByAliasWithResult(alias, cc, local, params);
        } catch (Exception ignored) { ok = false; }
        if (ok) {
            r.setStatus(MessageStatus.已发送);
            r.setSentAt(LocalDateTime.now());
        } else {
            r.setStatus(MessageStatus.发送失败);
            org.slf4j.LoggerFactory.getLogger(NotificationConsumer.class).warn("SMS send failed alias={} to={}#{} record={}", alias, cc, local, r.getId());
        }
        recordDao.update(r);
    }

    private String resolveAlias(NotificationEvent evt) {
        if (evt.templateId != null && templateDao != null) {
            try { return templateDao.findById(evt.templateId).map(com.niit.qgj.entity.MessageTemplate::getCode).orElse("notify"); } catch (Exception ignored) {}
        }
        return "notify";
    }

    private String buildContent(String title, String content) {
        String t = title == null ? "" : title.trim();
        String c = content == null ? "" : content.trim();
        String s = t.isEmpty() ? c : (t + "：" + c);
        int max = 120;
        if (s.length() <= max) return s;
        return s.substring(0, max);
    }

    private String buildSummary(String content) {
        String c = content == null ? "" : content.trim();
        int max = 120;
        if (c.length() <= max) return c;
        return c.substring(0, max);
    }

    private String[] splitPhone(String phone) {
        String s = phone == null ? "" : phone.trim();
        if (s.startsWith("+")) s = s.substring(1);
        if (s.startsWith("0086")) return new String[]{"86", s.substring(4)};
        if (s.startsWith("086")) return new String[]{"86", s.substring(3)};
        if (s.startsWith("86") && s.length() > 2) return new String[]{"86", s.substring(2)};
        if (s.length() == 11 && s.startsWith("1")) return new String[]{"86", s};
        return new String[]{"", s};
    }
}