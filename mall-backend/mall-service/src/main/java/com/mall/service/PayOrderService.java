package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.PayOrder;

public interface PayOrderService extends IService<PayOrder> {

    PayOrder createPayOrder(Long orderId, Long userId, java.math.BigDecimal amount, String channel);

    void handlePaySuccess(String payOrderNo, String transactionId);

    PayOrder getByPayOrderNo(String payOrderNo);

    PayOrder getByOrderId(Long orderId);
}
