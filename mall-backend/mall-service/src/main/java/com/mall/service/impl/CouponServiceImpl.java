package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.constant.ErrorCode;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.CouponMapper;
import com.mall.dao.mapper.UserCouponMapper;
import com.mall.model.entity.Coupon;
import com.mall.model.entity.UserCoupon;
import com.mall.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {

    private final UserCouponMapper userCouponMapper;

    @Override
    public List<Coupon> getAvailableCoupons(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getStatus, 1)
                .gt(Coupon::getRemainCount, 0)
                .le(Coupon::getStartTime, now)
                .ge(Coupon::getEndTime, now)
                .orderByAsc(Coupon::getMinAmount);

        List<Coupon> allAvailable = this.list(wrapper);

        long receivedCount = userCouponMapper.selectCount(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .in(UserCoupon::getCouponId,
                                allAvailable.stream().map(Coupon::getId).collect(Collectors.toList()))
        );

        return allAvailable;
    }

    @Override
    @Transactional
    public UserCoupon receiveCoupon(Long userId, Long couponId) {
        Coupon coupon = this.getById(couponId);
        if (coupon == null) {
            throw new BusinessException(ErrorCode.COUPON_INVALID, "优惠券不存在");
        }

        if (coupon.getStatus() != 1) {
            throw new BusinessException(ErrorCode.COUPON_INVALID, "优惠券已失效");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            throw new BusinessException(ErrorCode.COUPON_INVALID, "不在领取时间范围内");
        }

        if (coupon.getRemainCount() <= 0) {
            throw new BusinessException(ErrorCode.COUPON_INVALID, "优惠券已领完");
        }

        long userReceived = userCouponMapper.selectCount(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getCouponId, couponId));
        if (userReceived >= coupon.getPerLimit()) {
            throw new BusinessException(ErrorCode.COUPON_INVALID, "已达到领取上限");
        }

        coupon.setRemainCount(coupon.getRemainCount() - 1);
        this.updateById(coupon);

        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0);
        userCoupon.setReceiveTime(now);
        userCoupon.setExpireTime(coupon.getEndTime());
        userCouponMapper.insert(userCoupon);

        return userCoupon;
    }

    @Override
    public List<UserCoupon> getUserCoupons(Long userId, Integer status) {
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId);
        if (status != null) {
            wrapper.eq(UserCoupon::getStatus, status);
        }
        wrapper.orderByDesc(UserCoupon::getReceiveTime);
        return userCouponMapper.selectList(wrapper);
    }

    @Override
    public BigDecimal calculateDiscount(Long userId, Long couponId, BigDecimal orderAmount) {
        UserCoupon userCoupon = userCouponMapper.selectOne(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getId, couponId)
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getStatus, 0));
        if (userCoupon == null) {
            throw new BusinessException(ErrorCode.COUPON_INVALID, "优惠券不可用");
        }

        if (LocalDateTime.now().isAfter(userCoupon.getExpireTime())) {
            userCoupon.setStatus(2);
            userCouponMapper.updateById(userCoupon);
            throw new BusinessException(ErrorCode.COUPON_INVALID, "优惠券已过期");
        }

        Coupon coupon = this.getById(userCoupon.getCouponId());
        if (coupon == null) {
            throw new BusinessException(ErrorCode.COUPON_INVALID, "优惠券不存在");
        }

        if (orderAmount.compareTo(coupon.getMinAmount()) < 0) {
            throw new BusinessException(ErrorCode.COUPON_INVALID,
                    "订单金额未达到最低使用金额" + coupon.getMinAmount() + "元");
        }

        return switch (coupon.getType()) {
            case 1 -> coupon.getDiscountValue().min(orderAmount);
            case 2 -> orderAmount.multiply(coupon.getDiscountValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            case 3 -> coupon.getDiscountValue().min(orderAmount);
            default -> BigDecimal.ZERO;
        };
    }
}
