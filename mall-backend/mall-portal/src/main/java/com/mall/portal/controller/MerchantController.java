package com.mall.portal.controller;

import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.MerchantMessage;
import com.mall.model.entity.Shop;
import com.mall.model.vo.OrderDetailVO;
import com.mall.security.annotation.RequiresShop;
import com.mall.security.util.MerchantContext;
import com.mall.service.MerchantService;
import com.mall.service.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "商家接口")
@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
@RequiresShop
public class MerchantController {

    private final MerchantService merchantService;
    private final ShopService shopService;

    @Operation(summary = "商家仪表盘")
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard() {
        Long userId = MerchantContext.getUserId();
        Shop shop = shopService.getMyShop(userId);
        return Result.success(merchantService.getDashboard(shop.getId()));
    }

    @Operation(summary = "商家订单列表")
    @GetMapping("/orders")
    public Result<PageResult<OrderDetailVO>> getOrderList(
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = MerchantContext.getUserId();
        Shop shop = shopService.getMyShop(userId);
        return Result.success(merchantService.getOrderList(shop.getId(), status, page, pageSize));
    }

    @Operation(summary = "商家发货")
    @PostMapping("/orders/{orderId}/ship")
    public Result<Void> shipOrder(
            @PathVariable Long orderId,
            @RequestParam String trackingCompany,
            @RequestParam String trackingNo) {
        Long userId = MerchantContext.getUserId();
        Shop shop = shopService.getMyShop(userId);
        merchantService.shipOrder(shop.getId(), orderId, trackingCompany, trackingNo);
        return Result.success();
    }

    @Operation(summary = "商家消息列表")
    @GetMapping("/messages")
    public Result<PageResult<MerchantMessage>> getMessageList(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = MerchantContext.getUserId();
        Shop shop = shopService.getMyShop(userId);
        return Result.success(merchantService.getMessageList(shop.getId(), page, pageSize));
    }

    @Operation(summary = "标记消息已读")
    @PutMapping("/messages/{messageId}/read")
    public Result<Void> readMessage(@PathVariable Long messageId) {
        Long userId = MerchantContext.getUserId();
        Shop shop = shopService.getMyShop(userId);
        merchantService.readMessage(shop.getId(), messageId);
        return Result.success();
    }

    @Operation(summary = "未读消息数")
    @GetMapping("/messages/unread-count")
    public Result<Integer> getUnreadCount() {
        Long userId = MerchantContext.getUserId();
        Shop shop = shopService.getMyShop(userId);
        return Result.success(merchantService.getUnreadCount(shop.getId()));
    }
}
