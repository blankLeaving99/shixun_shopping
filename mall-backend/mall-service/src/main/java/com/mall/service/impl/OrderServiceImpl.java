package com.mall.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.common.result.PageResult;
import com.mall.dao.mapper.OrderItemMapper;
import com.mall.dao.mapper.OrderMapper;
import com.mall.dao.mapper.OrderOperationMapper;
import com.mall.dao.mapper.ShippingInfoMapper;
import com.mall.dao.mapper.SkuMapper;
import com.mall.dao.mapper.UserAddressMapper;
import com.mall.model.dto.OrderItemDTO;
import com.mall.model.dto.OrderSubmitDTO;
import com.mall.model.entity.*;
import com.mall.model.vo.OrderDetailVO;
import com.mall.model.vo.OrderItemVO;
import com.mall.service.CartService;
import com.mall.service.CouponService;
import com.mall.service.MessageService;
import com.mall.service.OrderService;
import com.mall.service.ShippingService;
import com.mall.service.UserPointsService;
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
    private final CartService cartService;
    private final OrderOperationMapper orderOperationMapper;
    private final ShippingInfoMapper shippingInfoMapper;
    private final CouponService couponService;
    private final UserPointsService userPointsService;
    private final ShippingService shippingService;
    private final MessageService messageService;

    @Override
    @Transactional
    public OrderDetailVO submitOrder(Long userId, OrderSubmitDTO dto) {
        // 1. 获取收货地址
        UserAddress address = userAddressMapper.selectById(dto.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }

        // 2. 构建SKU项列表
        List<OrderItemDTO> skuItems = dto.getSkuItems();
        if (skuItems == null || skuItems.isEmpty()) {
            // 兼容旧接口：从skuIds构建，每个数量为1
            skuItems = new java.util.ArrayList<>();
            for (Long skuId : dto.getSkuIds()) {
                OrderItemDTO itemDTO = new OrderItemDTO();
                itemDTO.setSkuId(skuId);
                itemDTO.setCount(1);
                skuItems.add(itemDTO);
            }
        }

        // 3. 计算订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new java.util.ArrayList<>();

        for (OrderItemDTO skuItem : skuItems) {
            Long skuId = skuItem.getSkuId();
            int count = skuItem.getCount();

            Sku sku = skuMapper.selectById(skuId);
            if (sku == null || sku.getStatus() != 1) {
                throw new BusinessException("商品不存在或已下架");
            }

            // 扣减库存（原子操作：条件更新 stock >= count 才扣减）
            int rows = skuMapper.update(null, new LambdaUpdateWrapper<Sku>()
                    .eq(Sku::getId, skuId)
                    .ge(Sku::getStock, count)
                    .setSql("stock = stock - " + count)
                    .setSql("locked_stock = locked_stock + " + count));
            if (rows == 0) {
                throw new BusinessException(2002, "库存不足");
            }

            OrderItem item = new OrderItem();
            item.setSkuId(skuId);
            item.setSpuId(sku.getSpuId());
            item.setSkuName(sku.getSkuName());
            item.setSkuImage(sku.getImage());
            item.setSkuSpecs(sku.getSpecs());
            item.setPrice(sku.getPrice());
            item.setQuantity(count);
            item.setTotalPrice(sku.getPrice().multiply(BigDecimal.valueOf(count)));
            orderItems.add(item);

            totalAmount = totalAmount.add(item.getTotalPrice());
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

        // 记录使用的优惠券ID
        if (dto.getCouponId() != null && dto.getCouponId() > 0) {
            order.setCouponId(dto.getCouponId());
        }
        this.save(order);

        // 6. 保存订单项
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            item.setOrderNo(orderNo);
            orderItemMapper.insert(item);
        }

        // 7. 清理购物车
        for (OrderItemDTO item : skuItems) {
            cartService.removeCart(userId, List.of(item.getSkuId()));
        }

        // 8. 计算运费
        BigDecimal freightAmount = BigDecimal.ZERO;
        if (dto.getShippingTemplateId() != null && dto.getShippingTemplateId() > 0) {
            int totalQuantity = orderItems.stream().mapToInt(OrderItem::getQuantity).sum();
            freightAmount = shippingService.calculateShipping(
                dto.getShippingTemplateId(),
                address.getProvince(),
                totalQuantity,
                0,
                0,
                totalAmount
            );
        }
        order.setFreightAmount(freightAmount);

        // 9. 使用优惠券抵扣
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (dto.getCouponId() != null && dto.getCouponId() > 0) {
            discountAmount = couponService.calculateDiscount(userId, dto.getCouponId(), totalAmount);
            couponService.useCoupon(dto.getCouponId(), order.getId());
            order.setDiscountAmount(discountAmount);
        }

        // 10. 积分抵扣（100积分 = 1元）
        BigDecimal pointsDeduct = BigDecimal.ZERO;
        if (Boolean.TRUE.equals(dto.getUsePoints())) {
            UserPoints userPoints = userPointsService.getUserPoints(userId);
            if (userPoints != null && userPoints.getPoints() > 0) {
                BigDecimal afterDiscount = totalAmount.subtract(discountAmount);
                int maxDeductPoints = userPoints.getPoints();
                int maxDeductYuan = maxDeductPoints / 100;
                int deductYuan = Math.min(maxDeductYuan, afterDiscount.intValue());
                if (deductYuan > 0) {
                    int deductPoints = deductYuan * 100;
                    userPointsService.deductPoints(userId, deductPoints, "order", order.getId());
                    pointsDeduct = BigDecimal.valueOf(deductYuan);
                }
            }
            order.setPointsDeduct(pointsDeduct);
        }

        // 11. 重新计算实付金额
        order.setPayAmount(totalAmount.add(freightAmount).subtract(discountAmount).subtract(pointsDeduct));
        this.updateById(order);

        // 12. 发送新订单通知给管理员
        messageService.notifyNewOrder(orderNo, order.getPayAmount().toString());

        // 13. 返回订单详情
        return getOrderDetail(userId, orderNo);
    }

    @Override
    public PageResult<OrderDetailVO> getOrderList(Long userId, Integer status, Integer page, Integer pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreateTime);
        if (status != null && status >= 0) {
            wrapper.eq(Order::getStatus, status);
        }
        Page<Order> pageResult = this.page(new Page<>(page, pageSize), wrapper);
        List<OrderDetailVO> list = pageResult.getRecords().stream().map(order -> {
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
        return PageResult.of(list, pageResult.getTotal(), page, pageSize);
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

        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new BusinessException("订单状态异常，无法取消");
        }

        // 释放库存
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, order.getId()));

        for (OrderItem item : items) {
            // 释放库存（原子操作）
            skuMapper.update(null, new LambdaUpdateWrapper<Sku>()
                    .eq(Sku::getId, item.getSkuId())
                    .setSql("stock = stock + " + item.getQuantity())
                    .setSql("locked_stock = GREATEST(locked_stock - " + item.getQuantity() + ", 0)"));
        }

        // 退回优惠券
        if (order.getCouponId() != null && order.getCouponId() > 0) {
            couponService.releaseCoupon(order.getCouponId());
        }

        // 退回积分
        if (order.getPointsDeduct() != null && order.getPointsDeduct().compareTo(BigDecimal.ZERO) > 0) {
            int refundPoints = order.getPointsDeduct().intValue() * 100;
            userPointsService.refundPoints(order.getUserId(), refundPoints, "order-cancel", order.getId());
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
            // 释放锁定库存并增加销量（原子操作）
            skuMapper.update(null, new LambdaUpdateWrapper<Sku>()
                    .eq(Sku::getId, item.getSkuId())
                    .setSql("locked_stock = GREATEST(locked_stock - " + item.getQuantity() + ", 0)")
                    .setSql("sales = sales + " + item.getQuantity()));
        }

        // 更新订单状态
        order.setStatus(3); // 已完成
        order.setReceiveTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    @Transactional
    public void deleteOrder(Long userId, String orderNo) {
        Order order = this.getOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getOrderNo, orderNo));

        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 只有已完成(3)或已取消(4)的订单才能删除
        if (order.getStatus() != 3 && order.getStatus() != 4) {
            throw new BusinessException("当前订单状态不允许删除");
        }

        // 逻辑删除
        order.setDeleted(1);
        this.updateById(order);
    }

    @Override
    @Transactional
    public void rebuy(Long userId, String orderNo) {
        Order order = this.getOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getOrderNo, orderNo));

        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 获取订单项
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, order.getId()));

        if (items.isEmpty()) {
            throw new BusinessException("订单商品为空");
        }

        // 将每个商品加入购物车
        for (OrderItem item : items) {
            Sku sku = skuMapper.selectById(item.getSkuId());
            if (sku == null || sku.getStatus() != 1) {
                // 商品已下架，跳过
                continue;
            }
            cartService.addCart(userId, item.getSkuId(), item.getQuantity());
        }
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

    @Override
    @Transactional
    public void updateOrderPrice(Long orderId, BigDecimal newPrice, String reason) {
        Order order = this.getById(orderId);
        if (order == null) throw new BusinessException(3001, "订单不存在");
        if (order.getStatus() != 0) throw new BusinessException(3002, "只能修改待付款订单");

        BigDecimal oldPrice = order.getPayAmount();
        order.setPayAmount(newPrice);
        order.setTotalAmount(newPrice.subtract(order.getFreightAmount()).add(order.getDiscountAmount()).add(order.getPointsDeduct()));
        this.updateById(order);

        OrderOperation opLog = new OrderOperation();
        opLog.setOrderId(orderId);
        opLog.setOrderNo(order.getOrderNo());
        opLog.setOperator("admin");
        opLog.setOperation("修改价格");
        opLog.setRemark("原价: " + oldPrice + ", 新价: " + newPrice + ", 原因: " + reason);
        orderOperationMapper.insert(opLog);
    }

    @Override
    @Transactional
    public void batchDeliver(List<Long> orderIds, String trackingCompany, String trackingNo) {
        for (Long orderId : orderIds) {
            Order order = this.getById(orderId);
            if (order == null || order.getStatus() != 1) continue;

            order.setStatus(2);
            order.setDeliveryTime(LocalDateTime.now());
            this.updateById(order);

            ShippingInfo shipping = new ShippingInfo();
            shipping.setOrderId(orderId);
            shipping.setOrderNo(order.getOrderNo());
            shipping.setCompany(trackingCompany);
            shipping.setTrackingNo(trackingNo);
            shipping.setStatus(0);
            shippingInfoMapper.insert(shipping);

            OrderOperation opLog = new OrderOperation();
            opLog.setOrderId(orderId);
            opLog.setOrderNo(order.getOrderNo());
            opLog.setOperator("admin");
            opLog.setOperation("批量发货");
            opLog.setRemark(trackingCompany + " " + trackingNo);
            orderOperationMapper.insert(opLog);
        }
    }

    @Override
    @Transactional
    public void refundOrder(Long userId, String orderNo, String reason) {
        Order order = this.getOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getOrderNo, orderNo));

        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new BusinessException("当前订单状态不允许退款");
        }

        // 释放库存
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, order.getId()));

        for (OrderItem item : items) {
            skuMapper.update(null, new LambdaUpdateWrapper<Sku>()
                    .eq(Sku::getId, item.getSkuId())
                    .setSql("stock = stock + " + item.getQuantity())
                    .setSql("locked_stock = GREATEST(locked_stock - " + item.getQuantity() + ", 0)"));
        }

        // 退回优惠券
        if (order.getCouponId() != null && order.getCouponId() > 0) {
            couponService.releaseCoupon(order.getCouponId());
        }

        // 退回积分
        if (order.getPointsDeduct() != null && order.getPointsDeduct().compareTo(BigDecimal.ZERO) > 0) {
            int refundPoints = order.getPointsDeduct().intValue() * 100;
            userPointsService.refundPoints(order.getUserId(), refundPoints, "order-refund", order.getId());
        }

        order.setStatus(5); // 退款中
        this.updateById(order);

        OrderOperation opLog = new OrderOperation();
        opLog.setOrderId(order.getId());
        opLog.setOrderNo(order.getOrderNo());
        opLog.setOperator("user");
        opLog.setOperation("申请退款");
        opLog.setRemark(reason);
        orderOperationMapper.insert(opLog);
    }

    private String generateOrderNo(Long userId) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String userIdSuffix = String.format("%04d", userId % 10000);
        String random = String.format("%06d", (int) (Math.random() * 1000000));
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
