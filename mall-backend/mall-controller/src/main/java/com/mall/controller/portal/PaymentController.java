package com.mall.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.model.entity.Order;
import com.mall.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Tag(name = "支付接口")
@RestController
@RequestMapping("/api/portal/pay")
@RequiredArgsConstructor
public class PaymentController {

    private final OrderService orderService;

    @Operation(summary = "创建支付（模拟支付）")
    @PostMapping("/create")
    public Result<Map<String, Object>> createPayment(Authentication auth, @RequestBody Map<String, Object> params) {
        Long userId = (Long) auth.getPrincipal();
        String orderNo = (String) params.get("orderNo");
        Integer payType = (Integer) params.get("payType");

        // 模拟支付 - 更新订单状态为已付款
        Order order = orderService.getOne(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo)
                .eq(Order::getUserId, userId)
        );
        if (order != null && order.getStatus() == 0) {
            order.setStatus(1); // 待发货
            order.setPayType(payType);
            order.setPayTime(LocalDateTime.now());
            orderService.updateById(order);
        } else {
            return Result.error(3001, "订单不存在或状态异常");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("orderNo", orderNo);
        data.put("payType", payType);
        data.put("status", "success");
        data.put("message", "支付成功");

        return Result.success(data);
    }

    @Operation(summary = "查询支付状态")
    @GetMapping("/status/{orderNo}")
    public Result<Map<String, Object>> getPayStatus(Authentication auth, @PathVariable String orderNo) {
        Long userId = (Long) auth.getPrincipal();
        Order order = orderService.getOne(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo)
                .eq(Order::getUserId, userId)
        );
        Map<String, Object> data = new HashMap<>();
        data.put("orderNo", orderNo);
        data.put("payStatus", order != null ? order.getStatus() : 0);
        return Result.success(data);
    }

    @Operation(summary = "模拟支付（开发用）")
    @PostMapping("/mock")
    public Result<Void> mockPay(Authentication auth, @RequestParam String orderNo) {
        Long userId = (Long) auth.getPrincipal();
        Order order = orderService.getOne(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo)
                .eq(Order::getUserId, userId)
        );
        if (order == null) {
            return Result.error(3001, "订单不存在");
        }
        if (order.getStatus() != 0) {
            return Result.error(3002, "订单状态异常");
        }
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        order.setPayType(1);
        orderService.updateById(order);
        return Result.success();
    }

    @Operation(summary = "支付回调通知")
    @PostMapping("/notify")
    public Result<String> payNotify(@RequestBody Map<String, Object> params) {
        String orderNo = (String) params.get("orderNo");
        String status = (String) params.getOrDefault("status", "success");
        Integer payType = (Integer) params.getOrDefault("payType", 1);

        if (orderNo == null || orderNo.isEmpty()) {
            return Result.error(400, "订单号不能为空");
        }

        Order order = orderService.getOne(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo)
                .eq(Order::getStatus, 0)
        );

        if (order == null) {
            return Result.error(404, "订单不存在或已处理");
        }

        if ("success".equals(status)) {
            order.setStatus(1);
            order.setPayType(payType);
            order.setPayTime(LocalDateTime.now());
            orderService.updateById(order);
            return Result.success("success");
        } else {
            return Result.error(500, "支付失败");
        }
    }
}
