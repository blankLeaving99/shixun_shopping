package com.mall.controller.portal;

import com.mall.common.result.Result;
import com.mall.model.dto.OrderSubmitDTO;
import com.mall.model.vo.OrderDetailVO;
import com.mall.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "订单接口")
@RestController
@RequestMapping("/api/portal/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "提交订单")
    @PostMapping("/submit")
    public Result<OrderDetailVO> submitOrder(Authentication authentication,
                                             @Valid @RequestBody OrderSubmitDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        OrderDetailVO order = orderService.submitOrder(userId, dto);
        return Result.success(order);
    }

    @Operation(summary = "获取订单列表")
    @GetMapping("/list")
    public Result<List<OrderDetailVO>> getOrderList(
            Authentication authentication,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = (Long) authentication.getPrincipal();
        List<OrderDetailVO> orders = orderService.getOrderList(userId, status, page, pageSize);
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
}
