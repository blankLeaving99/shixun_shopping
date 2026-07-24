package com.mall.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.GroupBuyMapper;
import com.mall.dao.mapper.GroupOrderMapper;
import com.mall.dao.mapper.OrderItemMapper;
import com.mall.dao.mapper.OrderMapper;
import com.mall.dao.mapper.SkuMapper;
import com.mall.dao.mapper.UserPointsMapper;
import com.mall.model.entity.GroupBuy;
import com.mall.model.entity.GroupOrder;
import com.mall.model.entity.Order;
import com.mall.model.entity.OrderItem;
import com.mall.model.entity.Sku;
import com.mall.model.entity.UserPoints;
import com.mall.service.GroupBuyService;
import com.mall.service.UserPointsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupBuyServiceImpl extends ServiceImpl<GroupBuyMapper, GroupBuy> implements GroupBuyService {

    private final GroupOrderMapper groupOrderMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final SkuMapper skuMapper;
    private final UserPointsService userPointsService;

    @Override
    @Transactional
    public GroupOrder joinGroup(Long userId, Long groupBuyId, Long orderId) {
        GroupBuy groupBuy = this.getById(groupBuyId);
        if (groupBuy == null || groupBuy.getStatus() != 1) {
            throw new BusinessException("团购活动不存在或已结束");
        }
        if (groupBuy.getCurrentGroups() >= groupBuy.getMaxGroups()) {
            throw new BusinessException("团购已达上限");
        }

        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId) || order.getStatus() != 0) {
            throw new BusinessException("订单不存在或状态异常");
        }

        String groupNo = "GB" + IdUtil.getSnowflakeNextIdStr();

        GroupOrder groupOrder = new GroupOrder();
        groupOrder.setGroupBuyId(groupBuyId);
        groupOrder.setOrderId(orderId);
        groupOrder.setUserId(userId);
        groupOrder.setGroupNo(groupNo);
        groupOrder.setIsLeader(1);
        groupOrder.setStatus(0);
        groupOrder.setExpireTime(LocalDateTime.now().plusHours(24));
        groupOrderMapper.insert(groupOrder);

        groupBuy.setCurrentGroups(groupBuy.getCurrentGroups() + 1);
        this.updateById(groupBuy);

        return groupOrder;
    }

    @Override
    @Transactional
    public GroupOrder joinExistingGroup(Long userId, Long groupBuyId, Long orderId, String groupNo) {
        GroupBuy groupBuy = this.getById(groupBuyId);
        if (groupBuy == null || groupBuy.getStatus() != 1) {
            throw new BusinessException("团购活动不存在或已结束");
        }

        List<GroupOrder> existingOrders = groupOrderMapper.selectList(
            new LambdaQueryWrapper<GroupOrder>()
                .eq(GroupOrder::getGroupNo, groupNo)
                .eq(GroupOrder::getStatus, 0));

        if (existingOrders.isEmpty()) {
            throw new BusinessException("该团购已不存在");
        }

        boolean alreadyJoined = existingOrders.stream()
            .anyMatch(o -> o.getUserId().equals(userId));
        if (alreadyJoined) {
            throw new BusinessException("您已参与该团购");
        }

        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId) || order.getStatus() != 0) {
            throw new BusinessException("订单不存在或状态异常");
        }

        GroupOrder groupOrder = new GroupOrder();
        groupOrder.setGroupBuyId(groupBuyId);
        groupOrder.setOrderId(orderId);
        groupOrder.setUserId(userId);
        groupOrder.setGroupNo(groupNo);
        groupOrder.setIsLeader(0);
        groupOrder.setStatus(0);
        groupOrder.setExpireTime(existingOrders.get(0).getExpireTime());
        groupOrderMapper.insert(groupOrder);

        checkAndCompleteGroup(groupNo);

        return groupOrder;
    }

    @Override
    public boolean hasOpenGroup(Long userId, Long groupBuyId) {
        long count = groupOrderMapper.selectCount(
            new LambdaQueryWrapper<GroupOrder>()
                .eq(GroupOrder::getGroupBuyId, groupBuyId)
                .eq(GroupOrder::getUserId, userId)
                .eq(GroupOrder::getStatus, 0));
        return count > 0;
    }

    @Override
    public List<GroupBuy> getActiveGroupBuys() {
        return this.list(new LambdaQueryWrapper<GroupBuy>()
            .eq(GroupBuy::getStatus, 1)
            .le(GroupBuy::getStartTime, LocalDateTime.now())
            .ge(GroupBuy::getEndTime, LocalDateTime.now()));
    }

    @Override
    public GroupBuy getGroupBuyDetail(Long groupBuyId) {
        return this.getById(groupBuyId);
    }

    @Override
    public List<GroupOrder> getGroupOrders(String groupNo) {
        return groupOrderMapper.selectList(
            new LambdaQueryWrapper<GroupOrder>()
                .eq(GroupOrder::getGroupNo, groupNo)
                .orderByAsc(GroupOrder::getCreateTime));
    }

    @Override
    @Transactional
    public void checkAndCompleteGroup(String groupNo) {
        List<GroupOrder> orders = getGroupOrders(groupNo);
        if (orders.isEmpty()) return;

        GroupBuy groupBuy = this.getById(orders.get(0).getGroupBuyId());
        if (groupBuy == null) return;

        int completedCount = (int) orders.stream()
            .filter(o -> o.getStatus() == 1)
            .count();

        if (completedCount >= groupBuy.getGroupCount()) {
            for (GroupOrder order : orders) {
                if (order.getStatus() == 0) {
                    order.setStatus(1);
                    groupOrderMapper.updateById(order);

                    Order mainOrder = orderMapper.selectById(order.getOrderId());
                    if (mainOrder != null) {
                        mainOrder.setStatus(1);
                        orderMapper.updateById(mainOrder);
                    }
                }
            }
            log.info("团购成团: groupNo={}, count={}", groupNo, completedCount);
        }
    }

    @Override
    @Transactional
    public void handleExpiredGroups() {
        List<GroupOrder> expired = groupOrderMapper.selectList(
            new LambdaQueryWrapper<GroupOrder>()
                .eq(GroupOrder::getStatus, 0)
                .le(GroupOrder::getExpireTime, LocalDateTime.now()));

        for (GroupOrder groupOrder : expired) {
            groupOrder.setStatus(2);
            groupOrderMapper.updateById(groupOrder);

            Order order = orderMapper.selectById(groupOrder.getOrderId());
            if (order != null && order.getStatus() == 0) {
                cancelOrderAndRefund(order);
            }
        }
    }

    @Override
    @Transactional
    public void handleUncompleted24hGroups() {
        List<GroupOrder> pending = groupOrderMapper.selectList(
            new LambdaQueryWrapper<GroupOrder>()
                .eq(GroupOrder::getStatus, 0)
                .le(GroupOrder::getCreateTime, LocalDateTime.now().minusHours(24)));

        for (GroupOrder groupOrder : pending) {
            groupOrder.setStatus(2);
            groupOrderMapper.updateById(groupOrder);

            Order order = orderMapper.selectById(groupOrder.getOrderId());
            if (order != null && order.getStatus() == 0) {
                cancelOrderAndRefund(order);
            }
        }
    }

    @Transactional
    private void cancelOrderAndRefund(Order order) {
        List<OrderItem> items = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()));

        for (OrderItem item : items) {
            skuMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Sku>()
                    .eq(Sku::getId, item.getSkuId())
                    .setSql("stock = stock + " + item.getQuantity())
                    .setSql("locked_stock = GREATEST(locked_stock - " + item.getQuantity() + ", 0)"));
        }

        if (order.getPointsDeduct() != null && order.getPointsDeduct().compareTo(BigDecimal.ZERO) > 0) {
            int refundPoints = order.getPointsDeduct().intValue() * 100;
            userPointsService.refundPoints(order.getUserId(), refundPoints, "group-buy-cancel", order.getId());
        }

        order.setStatus(4);
        orderMapper.updateById(order);

        log.info("团购未成团退款: orderNo={}", order.getOrderNo());
    }
}
