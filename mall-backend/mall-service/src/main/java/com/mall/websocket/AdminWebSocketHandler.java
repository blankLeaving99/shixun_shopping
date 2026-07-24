package com.mall.websocket;

import com.mall.common.util.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminWebSocketHandler extends TextWebSocketHandler {

    private final JwtUtils jwtUtils;
    private final StringRedisTemplate redisTemplate;

    private final Map<Long, CopyOnWriteArraySet<WebSocketSession>> adminSessions = new ConcurrentHashMap<>();
    private final CopyOnWriteArraySet<WebSocketSession> allAdminSessions = new CopyOnWriteArraySet<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String query = session.getUri().getQuery();
        String token = UriComponentsBuilder.newInstance()
                .query(query != null ? query : "")
                .build()
                .getQueryParams()
                .getFirst("token");

        if (token == null || token.isEmpty()) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        Long adminId = jwtUtils.getUserId(token);
        if (adminId == null) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        adminSessions.computeIfAbsent(adminId, k -> new CopyOnWriteArraySet<>()).add(session);
        allAdminSessions.add(session);
        log.info("管理员 {} WebSocket连接成功", adminId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        adminSessions.values().forEach(sessions -> sessions.remove(session));
        allAdminSessions.remove(session);
    }

    public void sendToAdmin(Long adminId, String message) {
        CopyOnWriteArraySet<WebSocketSession> sessions = adminSessions.get(adminId);
        if (sessions != null) {
            for (WebSocketSession session : sessions) {
                if (session.isOpen()) {
                    try {
                        session.sendMessage(new TextMessage(message));
                    } catch (IOException e) {
                        log.error("发送管理消息失败: adminId={}", adminId, e);
                    }
                }
            }
        }
    }

    public void broadcastToAllAdmins(String message) {
        allAdminSessions.forEach(session -> {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(message));
                } catch (IOException e) {
                    log.error("广播管理消息失败", e);
                }
            }
        });
    }

    public int getOnlineAdminCount() {
        return adminSessions.size();
    }
}
