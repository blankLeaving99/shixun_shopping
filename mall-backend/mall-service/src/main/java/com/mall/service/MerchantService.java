package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.MerchantMessage;
import com.mall.model.entity.Order;
import com.mall.model.vo.OrderDetailVO;
import com.mall.common.result.PageResult;

import java.util.Map;

public interface MerchantService extends IService<Order> {

    Map<String, Object> getDashboard(Long shopId);

    PageResult<OrderDetailVO> getOrderList(Long shopId, Integer status, Integer page, Integer pageSize);

    void shipOrder(Long shopId, Long orderId, String trackingCompany, String trackingNo);

    PageResult<MerchantMessage> getMessageList(Long shopId, Integer page, Integer pageSize);

    void readMessage(Long shopId, Long messageId);

    Integer getUnreadCount(Long shopId);
}