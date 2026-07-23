package com.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.SeckillSession;
import com.mall.service.SeckillSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "秒杀管理")
@RestController
@RequestMapping("/api/admin/seckill")
@RequiredArgsConstructor
public class AdminSeckillController {

    private final SeckillSessionService seckillSessionService;

    @Operation(summary = "分页查询秒杀活动列表")
    @GetMapping("/page")
    public Result<PageResult<SeckillSession>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        Page<SeckillSession> pageParam = new Page<>(page, pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SeckillSession>();
        wrapper.like(name != null && !name.isEmpty(), SeckillSession::getName, name)
                .eq(status != null, SeckillSession::getStatus, status)
                .orderByDesc(SeckillSession::getCreateTime);
        Page<SeckillSession> result = seckillSessionService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }
}
