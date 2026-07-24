package com.mall.portal.controller;

import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.Shop;
import com.mall.model.entity.ShopApply;
import com.mall.security.annotation.RequiresShop;
import com.mall.security.util.MerchantContext;
import com.mall.service.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "店铺接口")
@RestController
@RequestMapping("/api/shop")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;

    @Operation(summary = "申请入驻")
    @PostMapping("/apply")
    public Result<Void> applyShop(@RequestBody ShopApply apply) {
        Long userId = MerchantContext.getUserId();
        shopService.applyShop(userId, apply);
        return Result.success();
    }

    @Operation(summary = "获取我的店铺")
    @GetMapping("/my")
    @RequiresShop
    public Result<Shop> getMyShop() {
        Long userId = MerchantContext.getUserId();
        return Result.success(shopService.getMyShop(userId));
    }

    @Operation(summary = "更新店铺信息")
    @PutMapping("/my")
    @RequiresShop
    public Result<Void> updateShop(@RequestBody Shop shop) {
        Long userId = MerchantContext.getUserId();
        shopService.updateShop(userId, shop);
        return Result.success();
    }

    @Operation(summary = "店铺详情")
    @GetMapping("/{id}")
    public Result<Shop> getShopDetail(@PathVariable Long id) {
        return Result.success(shopService.getShopDetail(id));
    }

    @Operation(summary = "店铺列表")
    @GetMapping("/list")
    public Result<PageResult<Shop>> getShopList(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(shopService.getShopList(keyword, page, pageSize));
    }
}
