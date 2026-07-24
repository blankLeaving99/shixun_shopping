package com.mall.controller.admin;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.dto.SeckillProductDTO;
import com.mall.model.entity.SeckillProduct;
import com.mall.model.entity.SeckillSession;
import com.mall.service.SeckillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "秒杀管理")
@RestController
@RequestMapping("/api/admin/seckill")
@RequiredArgsConstructor
public class AdminSeckillController {

    private final SeckillService seckillService;

    @Operation(summary = "秒杀场次列表")
    @GetMapping("/session/list")
    public Result<PageResult<SeckillSession>> sessionPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(seckillService.getSessionPage(page, pageSize));
    }

    @Operation(summary = "创建秒杀场次")
    @OperLog(module = "秒杀管理", operation = "创建秒杀场次")
    @PostMapping("/session")
    public Result<Void> createSession(@RequestBody SeckillSession session) {
        seckillService.createSession(session);
        return Result.success();
    }

    @Operation(summary = "添加秒杀商品")
    @OperLog(module = "秒杀管理", operation = "添加秒杀商品")
    @PostMapping("/product")
    public Result<Void> addProduct(@Valid @RequestBody SeckillProductDTO dto) {
        seckillService.addSeckillProduct(dto);
        return Result.success();
    }

    @Operation(summary = "场次商品列表")
    @GetMapping("/product/{sessionId}")
    public Result<List<SeckillProduct>> sessionProducts(@PathVariable Long sessionId) {
        return Result.success(seckillService.getSeckillProducts(sessionId));
    }
}
