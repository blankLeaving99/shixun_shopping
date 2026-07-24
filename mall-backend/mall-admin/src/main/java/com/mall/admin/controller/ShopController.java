package com.mall.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.Shop;
import com.mall.model.entity.ShopApply;
import com.mall.security.annotation.RequiresShop;
import com.mall.service.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "店铺管理")
@RestController
@RequestMapping("/api/admin/shop")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;

    @Operation(summary = "分页查询店铺列表")
    @GetMapping("/page")
    public Result<PageResult<Shop>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<Shop> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Shop> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(keyword != null && !keyword.isEmpty(), Shop::getShopName, keyword)
                .eq(status != null, Shop::getStatus, status)
                .orderByDesc(Shop::getCreateTime);
        Page<Shop> result = shopService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "获取店铺详情")
    @GetMapping("/{id}")
    @RequiresShop(param = "id")
    public Result<Shop> detail(@PathVariable Long id) {
        return Result.success(shopService.getById(id));
    }

    @Operation(summary = "分页查询入驻申请列表")
    @GetMapping("/apply/page")
    public Result<PageResult<ShopApply>> applyPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(shopService.getApplyList(status, page, pageSize));
    }

    @Operation(summary = "审核店铺入驻申请")
    @PostMapping("/apply/{id}/audit")
    public Result<Void> auditApply(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String rejectReason) {
        shopService.auditShop(id, status, rejectReason);
        return Result.success();
    }

    @Operation(summary = "冻结店铺")
    @PutMapping("/{id}/freeze")
    public Result<Void> freeze(@PathVariable Long id) {
        shopService.freezeShop(id);
        return Result.success();
    }

    @Operation(summary = "解冻店铺")
    @PutMapping("/{id}/unfreeze")
    public Result<Void> unfreeze(@PathVariable Long id) {
        shopService.unfreezeShop(id);
        return Result.success();
    }

    @Operation(summary = "更新店铺状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Shop shop = shopService.getById(id);
        if (shop == null) {
            return Result.error(404, "店铺不存在");
        }
        shop.setStatus(status);
        shopService.updateById(shop);
        return Result.success();
    }

    @Operation(summary = "导出店铺列表")
    @GetMapping("/export")
    public Result<java.util.List<Shop>> export(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Shop> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(keyword != null && !keyword.isEmpty(), Shop::getShopName, keyword)
                .eq(status != null, Shop::getStatus, status)
                .orderByDesc(Shop::getCreateTime)
                .last("LIMIT 10000");
        return Result.success(shopService.list(wrapper));
    }
}
