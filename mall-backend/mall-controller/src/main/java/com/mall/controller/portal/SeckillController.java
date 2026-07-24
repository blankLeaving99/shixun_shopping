package com.mall.controller.portal;

import com.mall.common.annotation.RateLimit;
import com.mall.common.result.Result;
import com.mall.service.SeckillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "秒杀接口")
@RestController
@RequestMapping("/api/portal/seckill")
@RequiredArgsConstructor
public class SeckillController {

    private final SeckillService seckillService;

    @Operation(summary = "秒杀商品列表")
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list() {
        return Result.success(seckillService.getActiveSeckills());
    }

    @Operation(summary = "秒杀详情")
    @GetMapping("/{id}")
    public Result<com.mall.model.entity.SeckillProduct> detail(@PathVariable Long id) {
        return Result.success(seckillService.getSeckillProductDetail(id));
    }

    @Operation(summary = "秒杀抢购")
    @PostMapping("/buy")
    @RateLimit(count = 1, period = 1)
    public Result<Map<String, Object>> buy(Authentication auth, @RequestParam Long seckillProductId) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(seckillService.seckillBuy(userId, seckillProductId));
    }
}
