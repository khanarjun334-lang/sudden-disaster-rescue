package com.niit.qgj.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {
    private static final Logger log = LoggerFactory.getLogger(NotificationWebSocketHandler.class);
    private final Set<WebSocketSession> sessions = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final java.util.Map<Long, java.util.Set<WebSocketSession>> sessionsByUid = new java.util.concurrent.ConcurrentHashMap<>();
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        Object uidAttr = session.getAttributes().get("uid");
        if (uidAttr != null) {
            try {
                Long uid = Long.valueOf(String.valueOf(uidAttr));
                sessionsByUid.computeIfAbsent(uid, k -> Collections.newSetFromMap(new ConcurrentHashMap<>())).add(session);
                log.info("WS已连接 sessions={} sessionId={} uid={}", sessions.size(), session.getId(), uid);
            } catch (Exception e) {
                log.warn("WS用户绑定失败: {}", e.getMessage());
                log.info("WS已连接 sessions={} newSessionId={}", sessions.size(), session.getId());
            }
        } else {
            log.info("WS已连接 sessions={} newSessionId={} (未绑定用户)", sessions.size(), session.getId());
        }
    }
    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) {
        sessions.remove(session);
        Object uidAttr = session.getAttributes().get("uid");
        if (uidAttr != null) {
            try {
                Long uid = Long.valueOf(String.valueOf(uidAttr));
                java.util.Set<WebSocketSession> set = sessionsByUid.get(uid);
                if (set != null) { set.remove(session); if (set.isEmpty()) sessionsByUid.remove(uid); }
                log.info("WS断开 sessions={} sessionId={} uid={}", sessions.size(), session.getId(), uid);
            } catch (Exception e) {
                log.info("WS断开 sessions={} sessionId={} (未绑定用户)", sessions.size(), session.getId());
            }
        } else {
            log.info("WS断开 sessions={} sessionId={} (未绑定用户)", sessions.size(), session.getId());
        }
    }
    public void broadcast(String payload) {
        TextMessage msg = new TextMessage(payload);
        for (WebSocketSession s : sessions) {
            try { s.sendMessage(msg); } catch (Exception e) { log.warn("WS发送失败: {}", e.getMessage()); }
        }
    }
    public void sendToUser(Long uid, String payload) {
        if (uid == null) { broadcast(payload); return; }
        java.util.Set<WebSocketSession> set = sessionsByUid.get(uid);
        if (set == null || set.isEmpty()) { log.info("WS目标用户未连接 uid={}", uid); return; }
        TextMessage msg = new TextMessage(payload);
        for (WebSocketSession s : set) {
            try { s.sendMessage(msg); } catch (Exception e) { log.warn("WS发送失败 uid={} err={}", uid, e.getMessage()); }
        }
    }
}