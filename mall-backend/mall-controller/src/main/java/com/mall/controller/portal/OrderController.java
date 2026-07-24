package com.mall.controller.portal;

import com.mall.common.annotation.Idempotent;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.dto.OrderSubmitDTO;
import com.mall.model.entity.*;
import com.mall.model.vo.OrderDetailVO;
import com.mall.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "订单接口")
@RestController
@RequestMapping("/api/portal/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserAddressService addressService;
    private final CartService cartService;
    private final UserPointsService userPointsService;
    private final CouponService couponService;
    private final ShippingService shippingService;
    private final com.mall.dao.mapper.SkuMapper skuMapper;

    @Operation(summary = "提交订单")
    @Idempotent(expireSeconds = 5)
    @PostMapping("/submit")
    public Result<OrderDetailVO> submitOrder(Authentication authentication,
                                             @Valid @RequestBody OrderSubmitDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        OrderDetailVO order = orderService.submitOrder(userId, dto);
        return Result.success(order);
    }

    @Operation(summary = "获取订单列表")
    @GetMapping("/list")
    public Result<PageResult<OrderDetailVO>> getOrderList(
            Authentication authentication,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = (Long) authentication.getPrincipal();
        PageResult<OrderDetailVO> orders = orderService.getOrderList(userId, status, page, pageSize);
        return Result.success(orders);
    }

    @Operation(summary = "获取订单详情")
    @GetMapping("/{orderNo}")
    public Result<OrderDetailVO> getOrderDetail(Authentication authentication,
                                                @PathVariable String orderNo) {
        Long userId = (Long) authentication.getPrincipal();
        OrderDetailVO order = orderService.getOrderDetail(userId, orderNo);
        return Result.success(order);
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{orderNo}/cancel")
    public Result<Void> cancelOrder(Authentication authentication,
                                    @PathVariable String orderNo) {
        Long userId = (Long) authentication.getPrincipal();
        orderService.cancelOrder(userId, orderNo);
        return Result.success();
    }

    @Operation(summary = "确认收货")
    @PutMapping("/{orderNo}/receive")
    public Result<Void> confirmReceive(Authentication authentication,
                                       @PathVariable String orderNo) {
        Long userId = (Long) authentication.getPrincipal();
        orderService.confirmReceive(userId, orderNo);
        return Result.success();
    }

    @Operation(summary = "订单确认页数据")
    @PostMapping("/confirm")
    public Result<Map<String, Object>> confirmOrder(Authentication authentication,
                                                    @RequestBody Map<String, Object> params) {
        Long userId = (Long) authentication.getPrincipal();
        List<UserAddress> addresses = addressService.getAddressList(userId);

        // 获取购物车选中的商品
        List<CartItem> cartItems = cartService.getCartList(userId);
        List<CartItem> selectedItems = cartItems.stream()
            .filter(item -> Boolean.TRUE.equals(item.getSelected()) && !Boolean.TRUE.equals(item.getInvalid()))
            .toList();

        // 获取用户积分
        UserPoints userPoints = userPointsService.getUserPoints(userId);

        // 获取用户优惠券
        List<Coupon> availableCoupons = couponService.getAvailableCoupons(userId);

        // 计算预估运费
        java.math.BigDecimal estimatedShipping = java.math.BigDecimal.ZERO;
        UserAddress defaultAddress = addresses.stream()
            .filter(a -> a.getIsDefault() != null && a.getIsDefault() == 1)
            .findFirst().orElse(null);
        if (defaultAddress != null) {
            // 获取选中商品的SKU信息用于计算运费重量/体积
            java.math.BigDecimal orderAmount = java.math.BigDecimal.ZERO;
            int totalQuantity = 0;
            int totalWeight = 0;
            for (CartItem item : selectedItems) {
                com.mall.model.entity.Sku sku = skuMapper.selectById(item.getSkuId());
                if (sku != null) {
                    orderAmount = orderAmount.add(sku.getPrice().multiply(java.math.BigDecimal.valueOf(item.getCount())));
                    totalQuantity += item.getCount();
                    // 假设每个商品约300g
                    totalWeight += item.getCount() * 300;
                }
            }
            // 如果有收货地址且有运费模板ID，计算运费
            Object shippingTemplateId = params.get("shippingTemplateId");
            if (shippingTemplateId != null) {
                Long templateId = Long.valueOf(shippingTemplateId.toString());
                estimatedShipping = shippingService.calculateShipping(
                    templateId,
                    defaultAddress.getProvince(),
                    totalQuantity,
                    totalWeight,
                    0,
                    orderAmount
                );
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("addresses", addresses);
        data.put("defaultAddress", defaultAddress);
        data.put("cartItems", selectedItems);
        data.put("userPoints", userPoints);
        data.put("availableCoupons", availableCoupons);
        data.put("estimatedShipping", estimatedShipping);
        return Result.success(data);
    }

    @Operation(summary = "删除订单")
    @DeleteMapping("/{orderNo}")
    @OperLog(module = "订单", operation = "删除订单")
    public Result<Void> deleteOrder(Authentication authentication,
                                    @PathVariable String orderNo) {
        Long userId = (Long) authentication.getPrincipal();
        orderService.deleteOrder(userId, orderNo);
        return Result.success();
    }

    @Operation(summary = "再次购买")
    @PostMapping("/{orderNo}/rebuy")
    public Result<Void> rebuy(Authentication authentication,
                              @PathVariable String orderNo) {
        Long userId = (Long) authentication.getPrincipal();
        orderService.rebuy(userId, orderNo);
        return Result.success();
    }

    @Operation(summary = "申请退款")
    @PutMapping("/{orderNo}/refund")
    public Result<Void> refund(Authentication authentication,
                               @PathVariable String orderNo,
                               @RequestBody Map<String, String> params) {
        Long userId = (Long) authentication.getPrincipal();
        String reason = params.getOrDefault("reason", "");
        orderService.refundOrder(userId, orderNo, reason);
        return Result.success();
    }
}
