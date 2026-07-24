package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.OrderMapper;
import com.mall.dao.mapper.PayOrderMapper;
import com.mall.model.entity.Order;
import com.mall.model.entity.PayOrder;
import com.mall.service.PayOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class PayOrderServiceImpl extends ServiceImpl<PayOrderMapper, PayOrder> implements PayOrderService {

    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public PayOrder createPayOrder(Long orderId, Long userId, BigDecimal amount, String channel) {
        // 检查是否已有支付单
        PayOrder existing = this.getOne(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getOrderId, orderId)
                .eq(PayOrder::getPayStatus, 0));
        if (existing != null) {
            return existing;
        }

        PayOrder payOrder = new PayOrder();
        payOrder.setPayOrderNo(generatePayOrderNo());
        payOrder.setOrderId(orderId);
        payOrder.setUserId(userId);
        payOrder.setPayChannel(channel);
        payOrder.setPayAmount(amount);
        payOrder.setPayStatus(0);
        payOrder.setExpireTime(LocalDateTime.now().plusMinutes(30));
        this.save(payOrder);
        return payOrder;
    }

    @Override
    @Transactional
    public void handlePaySuccess(String payOrderNo, String transactionId) {
        PayOrder payOrder = this.getOne(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getPayOrderNo, payOrderNo));
        if (payOrder == null) {
            throw new BusinessException("支付单不存在");
        }
        if (payOrder.getPayStatus() != 0) {
            throw new BusinessException("支付单状态异常");
        }

        // 更新支付单
        payOrder.setPayStatus(1);
        payOrder.setPayTime(LocalDateTime.now());
        payOrder.setTransactionId(transactionId);
        this.updateById(payOrder);

        // 更新订单状态
        Order order = orderMapper.selectById(payOrder.getOrderId());
        if (order != null) {
            order.setStatus(1); // 待发货
            order.setPayTime(LocalDateTime.now());
            // 根据支付渠道设置 payType
            Integer payType = resolvePayType(payOrder.getPayChannel());
            order.setPayType(payType);
            orderMapper.updateById(order);
        }
    }

    @Override
    public PayOrder getByPayOrderNo(String payOrderNo) {
        return this.getOne(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getPayOrderNo, payOrderNo));
    }

    @Override
    public PayOrder getByOrderId(Long orderId) {
        return this.getOne(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getOrderId, orderId));
    }

    private String generatePayOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", ThreadLocalRandom.current().nextInt(1000000));
        return "PAY" + timestamp + random;
    }

    private Integer resolvePayType(String channel) {
        if (channel == null) return 0;
        return switch (channel.toLowerCase()) {
            case "wechat", "wxpay" -> 1;
            case "alipay" -> 2;
            default -> 0;
        };
    }
}
