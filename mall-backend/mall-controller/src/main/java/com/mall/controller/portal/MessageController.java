package com.mall.controller.portal;

import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.UserMessage;
import com.mall.dao.mapper.UserMessageMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "消息接口")
@RestController
@RequestMapping("/api/portal/message")
@RequiredArgsConstructor
public class MessageController {

    private final UserMessageMapper userMessageMapper;

    @Operation(summary = "获取消息列表")
    @GetMapping("/list")
    public Result<PageResult<UserMessage>> list(
            Authentication auth,
            @RequestParam(value = "type", required = false) Integer type,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = (Long) auth.getPrincipal();
        LambdaQueryWrapper<UserMessage> wrapper = new LambdaQueryWrapper<UserMessage>()
            .eq(UserMessage::getUserId, userId)
            .orderByDesc(UserMessage::getCreateTime);
        if (type != null) {
            wrapper.eq(UserMessage::getType, type);
        }
        Page<UserMessage> pageResult = userMessageMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return Result.success(PageResult.of(pageResult.getRecords(), pageResult.getTotal(), page, pageSize));
    }

    @Operation(summary = "获取未读消息数量")
    @GetMapping("/unread")
    public Result<Map<String, Object>> unread(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        long count = userMessageMapper.selectCount(
            new LambdaQueryWrapper<UserMessage>()
                .eq(UserMessage::getUserId, userId)
                .eq(UserMessage::getIsRead, 0));
        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }

    @Operation(summary = "标记消息已读")
    @PutMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable Long id) {
        UserMessage message = userMessageMapper.selectById(id);
        if (message != null) {
            message.setIsRead(1);
            userMessageMapper.updateById(message);
        }
        return Result.success();
    }

    @Operation(summary = "全部标记已读")
    @PutMapping("/read-all")
    public Result<Void> markAllRead(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        userMessageMapper.update(null,
            new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<UserMessage>()
                .eq(UserMessage::getUserId, userId)
                .eq(UserMessage::getIsRead, 0)
                .set(UserMessage::getIsRead, 1));
        return Result.success();
    }

    @Operation(summary = "删除消息")
    @DeleteMapping("/{id}")
    public Result<Void> deleteMessage(@PathVariable Long id) {
        userMessageMapper.deleteById(id);
        return Result.success();
    }
}
