package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.common.result.PageResult;
import com.mall.dao.mapper.MerchantMessageMapper;
import com.mall.dao.mapper.OrderItemMapper;
import com.mall.dao.mapper.OrderMapper;
import com.mall.dao.mapper.OrderOperationMapper;
import com.mall.dao.mapper.ShippingInfoMapper;
import com.mall.model.entity.MerchantMessage;
import com.mall.model.entity.Order;
import com.mall.model.entity.OrderItem;
import com.mall.model.entity.OrderOperation;
import com.mall.model.entity.ShippingInfo;
import com.mall.model.vo.OrderDetailVO;
import com.mall.model.vo.OrderItemVO;
import com.mall.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MerchantServiceImpl extends ServiceImpl<OrderMapper, Order> implements MerchantService {

    private final OrderItemMapper orderItemMapper;
    private final OrderOperationMapper orderOperationMapper;
    private final ShippingInfoMapper shippingInfoMapper;
    private final MerchantMessageMapper merchantMessageMapper;

    @Override
    public Map<String, Object> getDashboard(Long shopId) {
        Map<String, Object> dashboard = new HashMap<>();

        // 今日订单数
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        long todayOrderCount = this.count(new LambdaQueryWrapper<Order>()
                .eq(Order::getShopId, shopId)
                .ge(Order::getCreateTime, todayStart)
                .le(Order::getCreateTime, todayEnd));
        dashboard.put("todayOrderCount", todayOrderCount);

        // 今日销售额
        List<Order> todayPaidOrders = this.list(new LambdaQueryWrapper<Order>()
                .eq(Order::getShopId, shopId)
                .ge(Order::getPayTime, todayStart)
                .le(Order::getPayTime, todayEnd)
                .eq(Order::getStatus, 3));
        BigDecimal todaySales = todayPaidOrders.stream()
                .map(Order::getPayAmount)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dashboard.put("todaySales", todaySales);

        // 待发货订单数
        long pendingShipmentCount = this.count(new LambdaQueryWrapper<Order>()
                .eq(Order::getShopId, shopId)
                .eq(Order::getStatus, 1));
        dashboard.put("pendingShipmentCount", pendingShipmentCount);

        // 待处理退款数
        long pendingRefundCount = this.count(new LambdaQueryWrapper<Order>()
                .eq(Order::getShopId, shopId)
                .eq(Order::getStatus, 5));
        dashboard.put("pendingRefundCount", pendingRefundCount);

        // 未读消息数
        long unreadMessageCount = merchantMessageMapper.selectCount(
                new LambdaQueryWrapper<MerchantMessage>()
                        .eq(MerchantMessage::getShopId, shopId)
                        .eq(MerchantMessage::getIsRead, 0));
        dashboard.put("unreadMessageCount", unreadMessageCount);

        // 总订单数
        long totalOrderCount = this.count(new LambdaQueryWrapper<Order>()
                .eq(Order::getShopId, shopId));
        dashboard.put("totalOrderCount", totalOrderCount);

        // 总销售额
        List<Order> allPaidOrders = this.list(new LambdaQueryWrapper<Order>()
                .eq(Order::getShopId, shopId)
                .eq(Order::getStatus, 3));
        BigDecimal totalSales = allPaidOrders.stream()
                .map(Order::getPayAmount)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dashboard.put("totalSales", totalSales);

        return dashboard;
    }

    @Override
    public PageResult<OrderDetailVO> getOrderList(Long shopId, Integer status, Integer page, Integer pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getShopId, shopId)
                .orderByDesc(Order::getCreateTime);

        if (status != null && status >= 0) {
            wrapper.eq(Order::getStatus, status);
        }

        Page<Order> pageResult = this.page(new Page<>(page, pageSize), wrapper);
        List<OrderDetailVO> list = pageResult.getRecords().stream()
                .map(this::convertToOrderDetailVO)
                .collect(Collectors.toList());

        return PageResult.of(list, pageResult.getTotal(), page, pageSize);
    }

    @Override
    @Transactional
    public void shipOrder(Long shopId, Long orderId, String trackingCompany, String trackingNo) {
        Order order = this.getById(orderId);
        if (order == null || !order.getShopId().equals(shopId)) {
            throw new BusinessException("订单不存在");
        }

        if (order.getStatus() != 1) {
            throw new BusinessException("订单状态异常，无法发货");
        }

        order.setStatus(2); // 待收货
        order.setDeliveryTime(LocalDateTime.now());
        this.updateById(order);

        // 保存物流信息
        ShippingInfo shipping = new ShippingInfo();
        shipping.setOrderId(orderId);
        shipping.setOrderNo(order.getOrderNo());
        shipping.setCompany(trackingCompany);
        shipping.setTrackingNo(trackingNo);
        shipping.setStatus(0);
        shippingInfoMapper.insert(shipping);

        // 记录操作日志
        OrderOperation opLog = new OrderOperation();
        opLog.setOrderId(orderId);
        opLog.setOrderNo(order.getOrderNo());
        opLog.setOperator("merchant");
        opLog.setOperation("发货");
        opLog.setRemark(trackingCompany + " " + trackingNo);
        orderOperationMapper.insert(opLog);

        // 发送发货通知给用户
        MerchantMessage message = new MerchantMessage();
        message.setShopId(shopId);
        message.setOrderId(orderId);
        message.setType("order_ship");
        message.setTitle("订单已发货");
        message.setContent("订单 " + order.getOrderNo() + " 已发货，物流单号：" + trackingNo);
        message.setIsRead(0);
        merchantMessageMapper.insert(message);
    }

    @Override
    public PageResult<MerchantMessage> getMessageList(Long shopId, Integer page, Integer pageSize) {
        LambdaQueryWrapper<MerchantMessage> wrapper = new LambdaQueryWrapper<MerchantMessage>()
                .eq(MerchantMessage::getShopId, shopId)
                .orderByDesc(MerchantMessage::getCreateTime);

        Page<MerchantMessage> pageResult = merchantMessageMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), page, pageSize);
    }

    @Override
    @Transactional
    public void readMessage(Long shopId, Long messageId) {
        MerchantMessage message = merchantMessageMapper.selectById(messageId);
        if (message == null || !message.getShopId().equals(shopId)) {
            throw new BusinessException("消息不存在");
        }

        if (message.getIsRead() == 0) {
            message.setIsRead(1);
            merchantMessageMapper.updateById(message);
        }
    }

    @Override
    public Integer getUnreadCount(Long shopId) {
        return Math.toIntExact(merchantMessageMapper.selectCount(
                new LambdaQueryWrapper<MerchantMessage>()
                        .eq(MerchantMessage::getShopId, shopId)
                        .eq(MerchantMessage::getIsRead, 0)));
    }

    private OrderDetailVO convertToOrderDetailVO(Order order) {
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

        // 获取订单项
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, order.getId()));
        vo.setItems(items.stream().map(this::convertToItemVO).collect(Collectors.toList()));

        return vo;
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