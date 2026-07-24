package com.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.dao.mapper.UserMessageMapper;
import com.mall.model.entity.UserMessage;
import com.mall.websocket.AdminWebSocketHandler;
import com.mall.websocket.PortalWebSocketHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageService {

    private final PortalWebSocketHandler portalWebSocketHandler;
    private final AdminWebSocketHandler adminWebSocketHandler;
    private final UserMessageMapper userMessageMapper;
    private final ObjectMapper objectMapper;

    public void sendToUser(Long userId, String title, String content, Integer type) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "notification");
        message.put("title", title);
        message.put("content", content);
        message.put("msgType", type);

        try {
            portalWebSocketHandler.sendToUser(userId, objectMapper.writeValueAsString(message));
        } catch (Exception e) {
            log.error("发送用户消息失败: userId={}", userId, e);
        }
    }

    public void sendOrderNotification(Long userId, String orderNo, String status) {
        String title = "订单状态更新";
        String content = "订单 " + orderNo + " " + status;
        sendToUser(userId, title, content, 1);
    }

    public void sendActivityNotification(String title, String content) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "activity");
        message.put("title", title);
        message.put("content", content);

        try {
            portalWebSocketHandler.broadcast(objectMapper.writeValueAsString(message));
        } catch (Exception e) {
            log.error("广播活动消息失败", e);
        }
    }

    public void broadcastSystemNotification(String title, String content) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "system");
        message.put("title", title);
        message.put("content", content);

        try {
            portalWebSocketHandler.broadcast(objectMapper.writeValueAsString(message));
        } catch (Exception e) {
            log.error("广播系统消息失败", e);
        }
    }

    public void notifyAdmins(String title, String content) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "admin_notification");
        message.put("title", title);
        message.put("content", content);

        try {
            adminWebSocketHandler.broadcastToAllAdmins(objectMapper.writeValueAsString(message));
        } catch (Exception e) {
            log.error("通知管理员失败", e);
        }
    }

    public void notifyNewOrder(String orderNo, String amount) {
        String title = "新订单";
        String content = "新订单 " + orderNo + "，金额 " + amount + " 元";
        notifyAdmins(title, content);
    }

    public void notifyNewAfterSale(String orderNo) {
        String title = "新售后申请";
        String content = "订单 " + orderNo + " 有新的售后申请";
        notifyAdmins(title, content);
    }

    public Page<UserMessage> listByUser(Long userId, Integer type, Integer page, Integer pageSize) {
        LambdaQueryWrapper<UserMessage> wrapper = new LambdaQueryWrapper<UserMessage>()
            .eq(UserMessage::getUserId, userId)
            .orderByDesc(UserMessage::getCreateTime);
        if (type != null) {
            wrapper.eq(UserMessage::getType, type);
        }
        return userMessageMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    public long countUnread(Long userId) {
        return userMessageMapper.selectCount(
            new LambdaQueryWrapper<UserMessage>()
                .eq(UserMessage::getUserId, userId)
                .eq(UserMessage::getIsRead, 0));
    }

    public void markRead(Long id) {
        UserMessage message = userMessageMapper.selectById(id);
        if (message != null) {
            message.setIsRead(1);
            userMessageMapper.updateById(message);
        }
    }

    public void markAllRead(Long userId) {
        userMessageMapper.update(null,
            new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<UserMessage>()
                .eq(UserMessage::getUserId, userId)
                .eq(UserMessage::getIsRead, 0)
                .set(UserMessage::getIsRead, 1));
    }

    public void deleteMessage(Long id) {
        userMessageMapper.deleteById(id);
    }
}
