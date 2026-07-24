package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.Coupon;
import com.mall.model.entity.UserCoupon;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface CouponService extends IService<Coupon> {

    List<Coupon> getAvailableCoupons(Long userId);

    UserCoupon receiveCoupon(Long userId, Long couponId);

    List<UserCoupon> getUserCoupons(Long userId, Integer status);

    BigDecimal calculateDiscount(Long userId, Long couponId, BigDecimal orderAmount);

    List<Map<String, Object>> matchCoupons(Long userId, BigDecimal orderAmount, List<Long> skuIds);

    void scanExpiredCoupons();

    void useCoupon(Long userCouponId, Long orderId);

    void releaseCoupon(Long userCouponId);

    void grantToUser(Long couponId, Long userId);

    Map<String, Object> getCouponStats(Long couponId);
}
