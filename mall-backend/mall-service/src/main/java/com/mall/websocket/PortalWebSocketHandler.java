package com.mall.websocket;

import com.mall.common.util.JwtUtils;
import com.mall.model.entity.UserMessage;
import com.mall.dao.mapper.UserMessageMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Slf4j
@Component
@RequiredArgsConstructor
public class PortalWebSocketHandler extends TextWebSocketHandler {

    private final JwtUtils jwtUtils;
    private final StringRedisTemplate redisTemplate;
    private final UserMessageMapper userMessageMapper;

    private final Map<Long, CopyOnWriteArraySet<WebSocketSession>> userSessions = new ConcurrentHashMap<>();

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

        Long userId = jwtUtils.getUserId(token);
        if (userId == null) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        userSessions.computeIfAbsent(userId, k -> new CopyOnWriteArraySet<>()).add(session);
        log.info("用户 {} WebSocket连接成功", userId);

        long unreadCount = userMessageMapper.selectCount(
            new LambdaQueryWrapper<UserMessage>()
                .eq(UserMessage::getUserId, userId)
                .eq(UserMessage::getIsRead, 0));
        session.sendMessage(new TextMessage("{\"type\":\"unread\",\"count\":" + unreadCount + "}"));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        userSessions.values().forEach(sessions -> sessions.remove(session));
    }

    public void sendToUser(Long userId, String message) {
        CopyOnWriteArraySet<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions != null) {
            for (WebSocketSession session : sessions) {
                if (session.isOpen()) {
                    try {
                        session.sendMessage(new TextMessage(message));
                    } catch (IOException e) {
                        log.error("发送消息失败: userId={}", userId, e);
                    }
                }
            }
        }
    }

    public void broadcast(String message) {
        userSessions.values().forEach(sessions ->
            sessions.forEach(session -> {
                if (session.isOpen()) {
                    try {
                        session.sendMessage(new TextMessage(message));
                    } catch (IOException e) {
                        log.error("广播消息失败", e);
                    }
                }
            }));
    }

    public int getOnlineCount() {
        return userSessions.size();
    }
}
