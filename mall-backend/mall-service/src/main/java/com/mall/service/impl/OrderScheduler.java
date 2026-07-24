package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.dao.mapper.OrderItemMapper;
import com.mall.dao.mapper.OrderMapper;
import com.mall.dao.mapper.SkuMapper;
import com.mall.model.entity.Order;
import com.mall.model.entity.OrderItem;
import com.mall.model.entity.Sku;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderScheduler {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final SkuMapper skuMapper;

    /**
     * 每分钟扫描超时未支付订单，自动取消
     */
    @Scheduled(cron = "0 * * * * ?")
    @Transactional
    public void cancelExpiredOrders() {
        List<Order> expiredOrders = orderMapper.selectList(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 0)
                .lt(Order::getExpireTime, LocalDateTime.now())
        );

        for (Order order : expiredOrders) {
            log.info("自动取消超时订单: {}", order.getOrderNo());
            // Release locked stock
            List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
            for (OrderItem item : items) {
                Sku sku = skuMapper.selectById(item.getSkuId());
                if (sku != null) {
                    sku.setStock(sku.getStock() + item.getQuantity());
                    sku.setLockedStock(Math.max(0, sku.getLockedStock() - item.getQuantity()));
                    skuMapper.updateById(sku);
                }
            }
            // Update order status
            order.setStatus(4);
            orderMapper.updateById(order);
        }
    }

    /**
     * 每天凌晨扫描已发货超15天未确认收货的订单，自动确认
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void autoConfirmReceive() {
        LocalDateTime deadline = LocalDateTime.now().minusDays(15);
        List<Order> orders = orderMapper.selectList(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 2)
                .lt(Order::getDeliveryTime, deadline)
        );

        for (Order order : orders) {
            log.info("自动确认收货: {}", order.getOrderNo());
            order.setStatus(3);
            order.setReceiveTime(LocalDateTime.now());
            orderMapper.updateById(order);

            // Update SKU sales
            List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
            for (OrderItem item : items) {
                Sku sku = skuMapper.selectById(item.getSkuId());
                if (sku != null) {
                    sku.setSales(sku.getSales() + item.getQuantity());
                    skuMapper.updateById(sku);
                }
            }
        }
    }
}
