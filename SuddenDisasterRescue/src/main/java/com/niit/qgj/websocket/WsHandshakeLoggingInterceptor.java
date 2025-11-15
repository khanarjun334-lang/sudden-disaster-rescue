package com.niit.qgj.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Component
public class WsHandshakeLoggingInterceptor implements HandshakeInterceptor {
    private static final Logger log = LoggerFactory.getLogger(WsHandshakeLoggingInterceptor.class);
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) {
        log.info("WS握手开始 uri={}", request.getURI());
        try {
            String q = request.getURI().getQuery();
            if (q != null) {
                for (String part : q.split("&")) {
                    String[] kv = part.split("=");
                    if (kv.length == 2 && ("uid".equalsIgnoreCase(kv[0]) || "userId".equalsIgnoreCase(kv[0]))) {
                        attributes.put("uid", kv[1]);
                        log.info("WS握手绑定用户 uid={}", kv[1]);
                    }
                }
            }
        } catch (Exception ignored) {}
        return true;
    }
    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
        log.info("WS握手完成 uri={}", request.getURI());
    }
}