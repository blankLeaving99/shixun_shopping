package com.mall.controller.portal;

import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.CartItem;
import com.mall.model.dto.CartAddDTO;
import com.mall.model.dto.CartUpdateDTO;
import com.mall.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "购物车接口")
@RestController
@RequestMapping("/api/portal/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @Operation(summary = "获取购物车列表")
    @GetMapping("/list")
    public Result<List<CartItem>> getCartList(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        List<CartItem> items = cartService.getCartList(userId);
        return Result.success(items);
    }

    @Operation(summary = "添加购物车")
    @PostMapping("/add")
    public Result<Void> addCart(Authentication authentication,
                                @Valid @RequestBody CartAddDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.addCart(userId, dto.getSkuId(), dto.getCount());
        return Result.success();
    }

    @Operation(summary = "更新购物车")
    @PutMapping("/update")
    public Result<Void> updateCart(Authentication authentication,
                                   @Valid @RequestBody CartUpdateDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.updateCart(userId, dto.getSkuId(), dto.getCount(), dto.getSelected());
        return Result.success();
    }

    @Operation(summary = "删除购物车商品")
    @DeleteMapping("/remove")
    public Result<Void> removeCart(Authentication authentication,
                                   @RequestBody List<Long> skuIds) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.removeCart(userId, skuIds);
        return Result.success();
    }

    @Operation(summary = "清空购物车")
    @DeleteMapping("/clear")
    public Result<Void> clearCart(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.clearCart(userId);
        return Result.success();
    }

    @Operation(summary = "获取购物车数量")
    @GetMapping("/count")
    public Result<Integer> getCartCount(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Integer count = cartService.getCartCount(userId);
        return Result.success(count);
    }

    @Operation(summary = "全选/取消全选")
    @PutMapping("/select-all")
    public Result<Void> selectAll(Authentication authentication, @RequestBody Map<String, Boolean> params) {
        Long userId = (Long) authentication.getPrincipal();
        Boolean selected = params.getOrDefault("selected", true);
        cartService.selectAll(userId, selected);
        return Result.success();
    }

    @Operation(summary = "合并购物车")
    @PostMapping("/merge")
    public Result<Void> mergeCart(Authentication authentication,
                                   @RequestBody List<CartItem> localCartItems) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.mergeCart(userId, localCartItems);
        return Result.success();
    }

    @Operation(summary = "刷新购物车失效商品")
    @GetMapping("/check-invalid")
    public Result<Void> checkInvalid(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.checkInvalidItems(userId);
        return Result.success();
    }
}
