package com.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.Order;
import com.mall.model.entity.OrderItem;
import com.mall.model.vo.OrderDetailVO;
import com.mall.model.vo.OrderItemVO;
import com.mall.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "订单管理")
@RestController
@RequestMapping("/api/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @Operation(summary = "分页查询订单列表")
    @GetMapping("/page")
    public Result<PageResult<Order>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String receiverName,
            @RequestParam(required = false) String receiverPhone) {
        Page<Order> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(orderNo != null && !orderNo.isEmpty(), Order::getOrderNo, orderNo)
                .eq(status != null, Order::getStatus, status)
                .like(receiverName != null && !receiverName.isEmpty(), Order::getReceiverName, receiverName)
                .like(receiverPhone != null && !receiverPhone.isEmpty(), Order::getReceiverPhone, receiverPhone)
                .orderByDesc(Order::getCreateTime);
        Page<Order> result = orderService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "获取订单详情")
    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Long id) {
        return Result.success(orderService.getById(id));
    }

    @Operation(summary = "订单发货")
    @OperLog(module = "订单管理", operation = "订单发货")
    @PutMapping("/{id}/deliver")
    public Result<Void> deliver(@PathVariable Long id) {
        Order order = orderService.getById(id);
        if (order != null) {
            order.setStatus(2);
            order.setDeliveryTime(LocalDateTime.now());
            orderService.updateById(order);
        }
        return Result.success();
    }

    @Operation(summary = "更新订单备注")
    @OperLog(module = "订单管理", operation = "更新订单备注")
    @PutMapping("/{id}/remark")
    public Result<Void> updateRemark(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Order order = orderService.getById(id);
        if (order != null) {
            order.setAdminRemark(body.get("remark"));
            orderService.updateById(order);
        }
        return Result.success();
    }

    @Operation(summary = "关闭订单")
    @OperLog(module = "订单管理", operation = "关闭订单")
    @PutMapping("/{id}/close")
    public Result<Void> close(@PathVariable Long id) {
        Order order = orderService.getById(id);
        if (order != null) {
            order.setStatus(4);
            orderService.updateById(order);
        }
        return Result.success();
    }

    @Operation(summary = "修改订单价格")
    @OperLog(module = "订单管理", operation = "修改订单价格")
    @PutMapping("/{id}/price")
    public Result<Void> updatePrice(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        BigDecimal newPrice = new BigDecimal(params.get("price").toString());
        String reason = (String) params.getOrDefault("reason", "");
        orderService.updateOrderPrice(id, newPrice, reason);
        return Result.success();
    }

    @Operation(summary = "批量发货")
    @OperLog(module = "订单管理", operation = "批量发货")
    @PostMapping("/batch-deliver")
    public Result<Void> batchDeliver(@RequestBody Map<String, Object> params) {
        List<Long> orderIds = ((List<?>) params.get("orderIds")).stream()
                .map(id -> Long.valueOf(id.toString())).collect(Collectors.toList());
        String trackingCompany = (String) params.get("trackingCompany");
        String trackingNo = (String) params.get("trackingNo");
        orderService.batchDeliver(orderIds, trackingCompany, trackingNo);
        return Result.success();
    }
}
