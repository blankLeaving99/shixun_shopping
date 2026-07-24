package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.dto.OrderSubmitDTO;
import com.mall.model.entity.Order;
import com.mall.model.vo.OrderDetailVO;

import com.mall.common.result.PageResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderService extends IService<Order> {

    OrderDetailVO submitOrder(Long userId, OrderSubmitDTO dto);

    PageResult<OrderDetailVO> getOrderList(Long userId, Integer status, Integer page, Integer pageSize);

    OrderDetailVO getOrderDetail(Long userId, String orderNo);

    void cancelOrder(Long userId, String orderNo);

    void confirmReceive(Long userId, String orderNo);

    void deleteOrder(Long userId, String orderNo);

    void rebuy(Long userId, String orderNo);

    BigDecimal getTodaySales(LocalDateTime start, LocalDateTime end);

    void updateOrderPrice(Long orderId, BigDecimal newPrice, String reason);

    void batchDeliver(List<Long> orderIds, String trackingCompany, String trackingNo);

    void refundOrder(Long userId, String orderNo, String reason);
}
