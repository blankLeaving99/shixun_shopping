package com.mall.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.dao.mapper.ShippingInfoMapper;
import com.mall.model.entity.Order;
import com.mall.model.entity.ShippingInfo;
import com.mall.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "物流查询")
@RestController
@RequestMapping("/api/portal/logistics")
@RequiredArgsConstructor
public class LogisticsController {

    private final ShippingInfoMapper shippingInfoMapper;
    private final OrderService orderService;

    @Operation(summary = "查询物流信息")
    @GetMapping("/{orderNo}")
    public Result<ShippingInfo> query(Authentication auth, @PathVariable String orderNo) {
        Long userId = (Long) auth.getPrincipal();
        // 验证订单属于当前用户
        Order order = orderService.getOne(new LambdaQueryWrapper<Order>()
            .eq(Order::getOrderNo, orderNo)
            .eq(Order::getUserId, userId));
        if (order == null) {
            return Result.error(3001, "订单不存在");
        }
        ShippingInfo info = shippingInfoMapper.selectOne(
            new LambdaQueryWrapper<ShippingInfo>()
                .eq(ShippingInfo::getOrderNo, orderNo));
        return Result.success(info);
    }
}
