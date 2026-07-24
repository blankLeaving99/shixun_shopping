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
    public Result<Void> deliver(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String trackingCompany = params.getOrDefault("trackingCompany", "");
        String trackingNo = params.getOrDefault("trackingNo", "");
        if (trackingCompany.isEmpty() || trackingNo.isEmpty()) {
            return Result.error(400, "快递公司和快递单号不能为空");
        }
        orderService.batchDeliver(List.of(id), trackingCompany, trackingNo);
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
        if (order == null) {
            return Result.error(404, "订单不存在");
        }
        if (order.getStatus() == 0) {
            // 待付款 → 直接取消
            orderService.cancelOrder(order.getUserId(), order.getOrderNo());
        } else if (order.getStatus() == 1) {
            // 已付款/待发货 → 取消并退款
            orderService.cancelOrder(order.getUserId(), order.getOrderNo());
        } else if (order.getStatus() == 2) {
            // 已发货/待收货 → 申请退款
            orderService.refundOrder(order.getUserId(), order.getOrderNo(), "管理员关闭订单");
        } else {
            return Result.error(400, "当前订单状态不允许关闭");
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

    @Operation(summary = "管理员退款")
    @OperLog(module = "订单管理", operation = "管理员退款")
    @PutMapping("/{id}/refund")
    public Result<Void> refund(@PathVariable Long id, @RequestBody Map<String, String> params) {
        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error(404, "订单不存在");
        }
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            return Result.error(400, "当前订单状态不允许退款");
        }
        String reason = params.getOrDefault("reason", "管理员退款");
        orderService.refundOrder(order.getUserId(), order.getOrderNo(), reason);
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

    @Operation(summary = "查看指定用户的订单列表")
    @GetMapping("/user/{userId}")
    public Result<PageResult<Order>> userOrders(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Page<Order> pageParam = new Page<>(page, pageSize);
        var wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);
        Page<Order> result = orderService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "导出订单列表")
    @GetMapping("/export")
    public Result<List<Order>> export(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        var wrapper = new LambdaQueryWrapper<Order>()
                .eq(status != null, Order::getStatus, status)
                .like(orderNo != null && !orderNo.isEmpty(), Order::getOrderNo, orderNo)
                .orderByDesc(Order::getCreateTime)
                .last("LIMIT 10000");
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(Order::getCreateTime, java.time.LocalDateTime.parse(startDate + "T00:00:00"));
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(Order::getCreateTime, java.time.LocalDateTime.parse(endDate + "T23:59:59"));
        }
        List<Order> list = orderService.list(wrapper);
        return Result.success(list);
    }
}
