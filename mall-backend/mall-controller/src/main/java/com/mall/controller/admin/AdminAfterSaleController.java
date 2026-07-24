package com.mall.controller.admin;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.AfterSale;
import com.mall.service.AfterSaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "售后管理接口")
@RestController
@RequestMapping("/api/admin/aftersale")
@RequiredArgsConstructor
public class AdminAfterSaleController {

    private final AfterSaleService afterSaleService;

    @Operation(summary = "售后列表")
    @GetMapping("/page")
    public Result<List<AfterSale>> page(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(afterSaleService.getAfterSalePage(status, page, pageSize));
    }

    @Operation(summary = "售后详情")
    @GetMapping("/{id}")
    public Result<AfterSale> detail(@PathVariable Long id) {
        AfterSale afterSale = afterSaleService.getById(id);
        if (afterSale == null) {
            return Result.error(404, "售后单不存在");
        }
        return Result.success(afterSale);
    }

    @Operation(summary = "审核售后")
    @OperLog(module = "售后管理", operation = "审核售后")
    @PutMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id,
                              @RequestParam boolean approved,
                              @RequestParam(required = false) String remark) {
        afterSaleService.auditAfterSale(id, approved, remark);
        return Result.success();
    }

    @Operation(summary = "确认收货")
    @OperLog(module = "售后管理", operation = "确认收货")
    @PutMapping("/{id}/receive")
    public Result<Void> receive(@PathVariable Long id,
                                @RequestParam(required = false) String remark) {
        afterSaleService.confirmReceive(id, remark);
        return Result.success();
    }

    @Operation(summary = "退款处理")
    @OperLog(module = "售后管理", operation = "退款处理")
    @PutMapping("/{id}/refund")
    public Result<Void> refund(@PathVariable Long id,
                               @RequestParam(required = false) String remark) {
        afterSaleService.processRefund(id, remark);
        return Result.success();
    }
}
