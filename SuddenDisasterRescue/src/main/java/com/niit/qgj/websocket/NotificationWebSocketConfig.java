package com.niit.qgj.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class NotificationWebSocketConfig implements WebSocketConfigurer {
    private final NotificationWebSocketHandler handler;
    private final WsHandshakeLoggingInterceptor interceptor;
    public NotificationWebSocketConfig(NotificationWebSocketHandler handler, WsHandshakeLoggingInterceptor interceptor) {
        this.handler = handler; this.interceptor = interceptor;
    }
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/notifications").addInterceptors(interceptor).setAllowedOriginPatterns("*");
    }
}