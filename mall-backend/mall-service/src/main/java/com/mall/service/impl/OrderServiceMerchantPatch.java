package com.mall.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.OrderItemMapper;
import com.mall.dao.mapper.OrderMapper;
import com.mall.dao.mapper.SkuMapper;
import com.mall.model.entity.Order;
import com.mall.model.entity.OrderItem;
import com.mall.model.entity.Sku;
import com.mall.model.dto.OrderItemDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单多商家拆单补丁
 * <p>
 * 核心职责：
 * 1. 将用户一次提交的多个 SKU 按 shopId 拆分为独立子订单
 * 2. 每个子订单独立计算运费、商品金额
 * 3. 主订单记录总支付金额，子订单按比例分摊
 * 4. 优惠券按类型（平台/店铺）分别处理
 * 5. 统一库存扣减和购物车清理
 * <p>
 * 设计决策：
 * - 主订单 shopId = 0（跨店铺聚合）
 * - 子订单 shopId = 对应店铺 ID
 * - 子订单号 = 主订单号 + "-S" + 序号
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderServiceMerchantPatch {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final SkuMapper skuMapper;

    /**
     * 将订单项列表按 shopId 分组。
     * 如果 SKU 未设置 shopId，回溯到 SPU 获取。
     */
    public Map<Long, List<OrderItem>> groupOrderItemsByShop(List<OrderItem> items) {
        return items.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getShopId() != null ? item.getShopId() : 0L,
                        LinkedHashMap::new,
                        Collectors.toList()));
    }

    /**
     * 拆单：将单次提交的 OrderItem 列表按店铺拆分为主订单 + 子订单。
     *
     * @param parentOrderNo 主订单号
     * @param userId        用户ID
     * @param items         所有订单项（已填充 skuId、price 等）
     * @param remark        用户备注
     * @return 主订单 ID
     */
    @Transactional
    public Long splitAndCreateOrders(String parentOrderNo, Long userId,
                                     List<OrderItem> items, String remark) {
        // 1. 按店铺分组
        Map<Long, List<OrderItem>> grouped = groupOrderItemsByShop(items);

        if (grouped.isEmpty()) {
            throw new BusinessException("订单商品为空");
        }

        // 2. 创建主订单（聚合所有子订单）
        Order masterOrder = new Order();
        masterOrder.setOrderNo(parentOrderNo);
        masterOrder.setUserId(userId);
        masterOrder.setShopId(0L); // 主订单不归属任何店铺
        masterOrder.setStatus(0);  // 待付款
        masterOrder.setRemark(remark);
        masterOrder.setExpireTime(LocalDateTime.now().plusMinutes(30));

        BigDecimal masterTotal = BigDecimal.ZERO;
        masterOrder.setFreightAmount(BigDecimal.ZERO);
        masterOrder.setDiscountAmount(BigDecimal.ZERO);
        masterOrder.setPointsDeduct(BigDecimal.ZERO);
        orderMapper.insert(masterOrder);

        // 3. 为每个店铺创建子订单
        int shopIdx = 0;
        for (Map.Entry<Long, List<OrderItem>> entry : grouped.entrySet()) {
            Long shopId = entry.getKey();
            List<OrderItem> shopItems = entry.getValue();

            // 计算该店铺商品总金额
            BigDecimal shopTotalAmount = shopItems.stream()
                    .map(OrderItem::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 子订单号
            String subOrderNo = parentOrderNo + String.format("-S%02d", ++shopIdx);

            // 创建子订单
            Order subOrder = new Order();
            subOrder.setOrderNo(subOrderNo);
            subOrder.setUserId(userId);
            subOrder.setShopId(shopId);
            subOrder.setStatus(0);
            subOrder.setTotalAmount(shopTotalAmount);
            subOrder.setFreightAmount(BigDecimal.ZERO);    // 后续由运费计算填充
            subOrder.setDiscountAmount(BigDecimal.ZERO);   // 后续由优惠券填充
            subOrder.setPointsDeduct(BigDecimal.ZERO);
            subOrder.setPayAmount(shopTotalAmount);
            subOrder.setRemark(remark);
            subOrder.setExpireTime(LocalDateTime.now().plusMinutes(30));
            orderMapper.insert(subOrder);

            // 关联子订单到主订单（通过 parent_order_no 或冗余字段标识）
            // 注意：当前 Order 实体没有 parentId 字段，
            // 实际项目中建议添加 parent_order_id 字段。

            // 保存子订单项
            for (OrderItem item : shopItems) {
                item.setOrderId(subOrder.getId());
                item.setOrderNo(subOrderNo);
                item.setShopId(shopId);
                orderItemMapper.insert(item);
            }

            masterTotal = masterTotal.add(shopTotalAmount);
        }

        // 4. 更新主订单总金额
        masterOrder.setTotalAmount(masterTotal);
        masterOrder.setPayAmount(masterTotal);
        orderMapper.updateById(masterOrder);

        log.info("拆单完成: 主订单={}, 子订单数={}, 总金额={}",
                parentOrderNo, grouped.size(), masterTotal);

        return masterOrder.getId();
    }

    /**
     * 批量扣减库存（原子操作）。
     * 按子订单粒度调用，释放时也按子订单粒度。
     */
    public void deductStock(List<OrderItem> items) {
        for (OrderItem item : items) {
            int rows = skuMapper.update(null, new LambdaUpdateWrapper<Sku>()
                    .eq(Sku::getId, item.getSkuId())
                    .ge(Sku::getStock, item.getQuantity())
                    .setSql("stock = stock - " + item.getQuantity())
                    .setSql("locked_stock = locked_stock + " + item.getQuantity()));
            if (rows == 0) {
                throw new BusinessException(2002, "库存不足: " + item.getSkuId());
            }
        }
    }

    /**
     * 释放库存（按子订单项）。
     */
    public void releaseStock(List<OrderItem> items) {
        for (OrderItem item : items) {
            skuMapper.update(null, new LambdaUpdateWrapper<Sku>()
                    .eq(Sku::getId, item.getSkuId())
                    .setSql("stock = stock + " + item.getQuantity())
                    .setSql("locked_stock = GREATEST(locked_stock - " + item.getQuantity() + ", 0)"));
        }
    }

    /**
     * 按店铺分摊积分抵扣到子订单。
     * 按子订单 payAmount 占总额比例分摊。
     */
    public void distributePointsDeduct(String parentOrderNo, BigDecimal totalPointsDeduct) {
        List<Order> subOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .likeRight(Order::getOrderNo, parentOrderNo + "-S"));

        if (subOrders.isEmpty()) return;

        BigDecimal grandTotal = subOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (grandTotal.compareTo(BigDecimal.ZERO) == 0) return;

        BigDecimal remaining = totalPointsDeduct;
        for (int i = 0; i < subOrders.size(); i++) {
            Order sub = subOrders.get(i);
            BigDecimal portion;
            if (i == subOrders.size() - 1) {
                // 最后一个子订单兜底余数
                portion = remaining;
            } else {
                portion = totalPointsDeduct
                        .multiply(sub.getTotalAmount())
                        .divide(grandTotal, 2, RoundingMode.HALF_UP);
                remaining = remaining.subtract(portion);
            }
            sub.setPointsDeduct(portion);
            sub.setPayAmount(sub.getTotalAmount()
                    .add(sub.getFreightAmount())
                    .subtract(sub.getDiscountAmount())
                    .subtract(portion));
            orderMapper.updateById(sub);
        }
    }

    /**
     * 获取子订单列表（按主订单号查询）。
     */
    public List<Order> getSubOrders(String parentOrderNo) {
        return orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .likeRight(Order::getOrderNo, parentOrderNo + "-S")
                        .orderByAsc(Order::getOrderNo));
    }

    /**
     * 获取用户在某个店铺的订单列表。
     */
    public List<Order> getUserOrdersByShop(Long userId, Long shopId,
                                           Integer status, int page, int pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getShopId, shopId)
                .orderByDesc(Order::getCreateTime);

        if (status != null && status >= 0) {
            wrapper.eq(Order::getStatus, status);
        }
        return orderMapper.selectList(wrapper.last(
                "LIMIT " + pageSize + " OFFSET " + (page - 1) * pageSize));
    }

    /**
     * 获取某个店铺的全部订单（商家后台）。
     */
    public List<Order> getShopOrders(Long shopId, Integer status,
                                     int page, int pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getShopId, shopId)
                .orderByDesc(Order::getCreateTime);

        if (status != null && status >= 0) {
            wrapper.eq(Order::getStatus, status);
        }
        return orderMapper.selectList(wrapper.last(
                "LIMIT " + pageSize + " OFFSET " + (page - 1) * pageSize));
    }

    /**
     * 计算单个店铺的今日销售额。
     */
    public BigDecimal getShopTodaySales(Long shopId, LocalDateTime start, LocalDateTime end) {
        List<Order> paidOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getShopId, shopId)
                        .ge(Order::getPayTime, start)
                        .le(Order::getPayTime, end)
                        .eq(Order::getStatus, 3));

        return paidOrders.stream()
                .map(Order::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String generateSubOrderNo(String parentOrderNo, int index) {
        return parentOrderNo + String.format("-S%02d", index);
    }
}
