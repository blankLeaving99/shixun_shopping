package com.mall.controller.portal;

import com.mall.common.result.Result;
import com.mall.model.dto.AfterSaleApplyDTO;
import com.mall.model.entity.AfterSale;
import com.mall.service.AfterSaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "售后接口")
@RestController
@RequestMapping("/api/portal/aftersale")
@RequiredArgsConstructor
public class AfterSaleController {

    private final AfterSaleService afterSaleService;

    @Operation(summary = "申请售后")
    @PostMapping("/apply")
    public Result<Void> apply(Authentication authentication, @Valid @RequestBody AfterSaleApplyDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        afterSaleService.applyAfterSale(userId, dto);
        return Result.success();
    }

    @Operation(summary = "我的售后列表")
    @GetMapping("/list")
    public Result<List<AfterSale>> list(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(afterSaleService.getUserAfterSaleList(userId));
    }

    @Operation(summary = "售后详情")
    @GetMapping("/{id}")
    public Result<AfterSale> detail(Authentication authentication, @PathVariable Long id) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(afterSaleService.getAfterSaleDetail(userId, id));
    }

    @Operation(summary = "取消售后")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(Authentication authentication, @PathVariable Long id) {
        Long userId = (Long) authentication.getPrincipal();
        afterSaleService.cancelAfterSale(userId, id);
        return Result.success();
    }

    @Operation(summary = "填写寄回物流")
    @PutMapping("/{id}/ship")
    public Result<Void> ship(Authentication authentication,
                             @PathVariable Long id,
                             @RequestParam String trackingCompany,
                             @RequestParam String trackingNo) {
        Long userId = (Long) authentication.getPrincipal();
        afterSaleService.shipAfterSale(userId, id, trackingCompany, trackingNo);
        return Result.success();
    }
}
