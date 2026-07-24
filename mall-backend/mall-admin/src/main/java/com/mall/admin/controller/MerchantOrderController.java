package com.mall.admin.controller;

import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.MerchantMessage;
import com.mall.model.vo.OrderDetailVO;
import com.mall.security.annotation.RequiresShop;
import com.mall.service.MerchantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "商家订单管理")
@RestController
@RequestMapping("/api/admin/merchant/order")
@RequiredArgsConstructor
public class MerchantOrderController {

    private final MerchantService merchantService;

    @Operation(summary = "商家仪表盘数据")
    @GetMapping("/dashboard/{shopId}")
    public Result<Map<String, Object>> dashboard(@PathVariable Long shopId) {
        return Result.success(merchantService.getDashboard(shopId));
    }

    @Operation(summary = "分页查询商家订单列表")
    @GetMapping("/page")
    @RequiresShop
    public Result<PageResult<OrderDetailVO>> page(
            @RequestParam Long shopId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(merchantService.getOrderList(shopId, status, page, pageSize));
    }

    @Operation(summary = "获取商家订单详情")
    @GetMapping("/{shopId}/{orderId}")
    @RequiresShop
    public Result<PageResult<OrderDetailVO>> detail(
            @PathVariable Long shopId,
            @PathVariable Long orderId) {
        PageResult<OrderDetailVO> result = merchantService.getOrderList(shopId, null, 1, 1);
        OrderDetailVO order = result.getList().stream()
                .filter(o -> o.getId().equals(orderId))
                .findFirst()
                .orElse(null);
        if (order == null) {
            return Result.error(404, "订单不存在");
        }
        return Result.success(PageResult.of(java.util.List.of(order), 1L, 1, 1));
    }

    @Operation(summary = "商家发货")
    @PostMapping("/{shopId}/{orderId}/ship")
    @RequiresShop
    public Result<Void> ship(
            @PathVariable Long shopId,
            @PathVariable Long orderId,
            @RequestBody Map<String, String> params) {
        String trackingCompany = params.getOrDefault("trackingCompany", "");
        String trackingNo = params.getOrDefault("trackingNo", "");
        if (trackingCompany.isEmpty() || trackingNo.isEmpty()) {
            return Result.error(400, "快递公司和快递单号不能为空");
        }
        merchantService.shipOrder(shopId, orderId, trackingCompany, trackingNo);
        return Result.success();
    }

    @Operation(summary = "查询商家消息列表")
    @GetMapping("/{shopId}/message/page")
    @RequiresShop
    public Result<PageResult<MerchantMessage>> messagePage(
            @PathVariable Long shopId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(merchantService.getMessageList(shopId, page, pageSize));
    }

    @Operation(summary = "标记消息已读")
    @PutMapping("/{shopId}/message/{messageId}/read")
    @RequiresShop
    public Result<Void> readMessage(
            @PathVariable Long shopId,
            @PathVariable Long messageId) {
        merchantService.readMessage(shopId, messageId);
        return Result.success();
    }

    @Operation(summary = "获取未读消息数量")
    @GetMapping("/{shopId}/message/unread-count")
    @RequiresShop
    public Result<Integer> unreadCount(@PathVariable Long shopId) {
        return Result.success(merchantService.getUnreadCount(shopId));
    }
}
