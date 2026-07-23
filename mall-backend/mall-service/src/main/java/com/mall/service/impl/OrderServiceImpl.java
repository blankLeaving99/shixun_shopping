package com.mall.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.OrderItemMapper;
import com.mall.dao.mapper.OrderMapper;
import com.mall.dao.mapper.SkuMapper;
import com.mall.dao.mapper.UserAddressMapper;
import com.mall.model.dto.OrderSubmitDTO;
import com.mall.model.entity.*;
import com.mall.model.vo.OrderDetailVO;
import com.mall.model.vo.OrderItemVO;
import com.mall.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final OrderItemMapper orderItemMapper;
    private final SkuMapper skuMapper;
    private final UserAddressMapper userAddressMapper;

    @Override
    @Transactional
    public OrderDetailVO submitOrder(Long userId, OrderSubmitDTO dto) {
        // 1. 获取收货地址
        UserAddress address = userAddressMapper.selectById(dto.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }

        // 2. 获取购物车中的商品（这里简化处理，实际应该从购物车Service获取）
        // 假设skuIds是从购物车选中的商品

        // 3. 计算订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new java.util.ArrayList<>();

        for (Long skuId : dto.getSkuIds()) {
            Sku sku = skuMapper.selectById(skuId);
            if (sku == null || sku.getStatus() != 1) {
                throw new BusinessException("商品不存在或已下架");
            }
            if (sku.getStock() <= 0) {
                throw new BusinessException("商品库存不足");
            }

            // 扣减库存
            sku.setStock(sku.getStock() - 1);
            sku.setLockedStock(sku.getLockedStock() + 1);
            skuMapper.updateById(sku);

            OrderItem item = new OrderItem();
            item.setSkuId(skuId);
            item.setSpuId(sku.getSpuId());
            item.setSkuName(sku.getSkuName());
            item.setSkuImage(sku.getImage());
            item.setSkuSpecs(sku.getSpecs());
            item.setPrice(sku.getPrice());
            item.setQuantity(1);
            item.setTotalPrice(sku.getPrice());
            orderItems.add(item);

            totalAmount = totalAmount.add(sku.getPrice());
        }

        // 4. 生成订单号
        String orderNo = generateOrderNo(userId);

        // 5. 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setStatus(0); // 待付款
        order.setTotalAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPointsDeduct(BigDecimal.ZERO);
        order.setPayAmount(totalAmount);
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity()
                + address.getDistrict() + address.getDetailAddress());
        order.setRemark(dto.getRemark());
        order.setExpireTime(LocalDateTime.now().plusMinutes(30));
        this.save(order);

        // 6. 保存订单项
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            item.setOrderNo(orderNo);
            orderItemMapper.insert(item);
        }

        // 7. 返回订单详情
        return getOrderDetail(userId, orderNo);
    }

    @Override
    public List<OrderDetailVO> getOrderList(Long userId, Integer status, Integer page, Integer pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);

        List<Order> orders = this.list(wrapper);

        return orders.stream().map(order -> {
            OrderDetailVO vo = new OrderDetailVO();
            vo.setId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setStatus(order.getStatus());
            vo.setStatusText(getStatusText(order.getStatus()));
            vo.setTotalAmount(order.getTotalAmount());
            vo.setFreightAmount(order.getFreightAmount());
            vo.setDiscountAmount(order.getDiscountAmount());
            vo.setPointsDeduct(order.getPointsDeduct());
            vo.setPayAmount(order.getPayAmount());
            vo.setPayTime(order.getPayTime());
            vo.setReceiverName(order.getReceiverName());
            vo.setReceiverPhone(order.getReceiverPhone());
            vo.setReceiverAddress(order.getReceiverAddress());
            vo.setCreateTime(order.getCreateTime());
            vo.setExpireTime(order.getExpireTime());

            // 获取订单项
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>()
                            .eq(OrderItem::getOrderId, order.getId()));
            vo.setItems(items.stream().map(this::convertToItemVO).collect(Collectors.toList()));

            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public OrderDetailVO getOrderDetail(Long userId, String orderNo) {
        Order order = this.getOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getOrderNo, orderNo));

        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        OrderDetailVO vo = new OrderDetailVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setStatus(order.getStatus());
        vo.setStatusText(getStatusText(order.getStatus()));
        vo.setTotalAmount(order.getTotalAmount());
        vo.setFreightAmount(order.getFreightAmount());
        vo.setDiscountAmount(order.getDiscountAmount());
        vo.setPointsDeduct(order.getPointsDeduct());
        vo.setPayAmount(order.getPayAmount());
        vo.setPayType(order.getPayType());
        vo.setPayTime(order.getPayTime());
        vo.setReceiverName(order.getReceiverName());
        vo.setReceiverPhone(order.getReceiverPhone());
        vo.setReceiverAddress(order.getReceiverAddress());
        vo.setRemark(order.getRemark());
        vo.setCreateTime(order.getCreateTime());
        vo.setExpireTime(order.getExpireTime());

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, order.getId()));
        vo.setItems(items.stream().map(this::convertToItemVO).collect(Collectors.toList()));

        return vo;
    }

    @Override
    @Transactional
    public void cancelOrder(Long userId, String orderNo) {
        Order order = this.getOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getOrderNo, orderNo));

        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态异常，无法取消");
        }

        // 释放库存
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, order.getId()));

        for (OrderItem item : items) {
            Sku sku = skuMapper.selectById(item.getSkuId());
            if (sku != null) {
                sku.setStock(sku.getStock() + item.getQuantity());
                sku.setLockedStock(sku.getLockedStock() - item.getQuantity());
                skuMapper.updateById(sku);
            }
        }

        // 更新订单状态
        order.setStatus(4); // 已取消
        this.updateById(order);
    }

    @Override
    @Transactional
    public void confirmReceive(Long userId, String orderNo) {
        Order order = this.getOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getOrderNo, orderNo));

        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (order.getStatus() != 2) {
            throw new BusinessException("订单状态异常");
        }

        // 释放锁定库存（已成交）
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, order.getId()));

        for (OrderItem item : items) {
            Sku sku = skuMapper.selectById(item.getSkuId());
            if (sku != null) {
                sku.setLockedStock(sku.getLockedStock() - item.getQuantity());
                sku.setSales(sku.getSales() + item.getQuantity());
                skuMapper.updateById(sku);
            }
        }

        // 更新订单状态
        order.setStatus(3); // 已完成
        order.setReceiveTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    public BigDecimal getTodaySales(LocalDateTime start, LocalDateTime end) {
        List<Order> paidOrders = this.list(new LambdaQueryWrapper<Order>()
                .ge(Order::getPayTime, start)
                .le(Order::getPayTime, end)
                .eq(Order::getStatus, 3));
        return paidOrders.stream()
                .map(Order::getPayAmount)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String generateOrderNo(Long userId) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String userIdSuffix = String.format("%04d", userId % 10000);
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return timestamp + userIdSuffix + random;
    }

    private String getStatusText(Integer status) {
        return switch (status) {
            case 0 -> "待付款";
            case 1 -> "待发货";
            case 2 -> "待收货";
            case 3 -> "已完成";
            case 4 -> "已取消";
            case 5 -> "退款中";
            default -> "未知";
        };
    }

    private OrderItemVO convertToItemVO(OrderItem item) {
        OrderItemVO vo = new OrderItemVO();
        vo.setSkuId(item.getSkuId());
        vo.setSpuId(item.getSpuId());
        vo.setSkuName(item.getSkuName());
        vo.setSkuImage(item.getSkuImage());
        vo.setSkuSpecs(item.getSkuSpecs());
        vo.setPrice(item.getPrice());
        vo.setQuantity(item.getQuantity());
        vo.setTotalPrice(item.getTotalPrice());
        return vo;
    }
}
