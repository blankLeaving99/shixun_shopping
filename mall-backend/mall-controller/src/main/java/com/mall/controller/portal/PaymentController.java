package com.mall.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.model.entity.Order;
import com.mall.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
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
    public Result<Map<String, Object>> createPayment(@RequestBody Map<String, Object> params) {
        String orderNo = (String) params.get("orderNo");
        Integer payType = (Integer) params.get("payType");

        // 模拟支付 - 更新订单状态为已付款
        Order order = orderService.getOne(
            new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        if (order != null && order.getStatus() == 0) {
            order.setStatus(1); // 待发货
            order.setPayType(payType);
            order.setPayTime(LocalDateTime.now());
            orderService.updateById(order);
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
    public Result<Map<String, Object>> getPayStatus(@PathVariable String orderNo) {
        Order order = orderService.getOne(
            new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        Map<String, Object> data = new HashMap<>();
        data.put("orderNo", orderNo);
        data.put("payStatus", order != null ? order.getStatus() : 0);
        return Result.success(data);
    }
}
