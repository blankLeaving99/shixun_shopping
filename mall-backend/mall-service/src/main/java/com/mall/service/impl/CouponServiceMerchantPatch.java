package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.CouponMapper;
import com.mall.dao.mapper.UserCouponMapper;
import com.mall.model.entity.Coupon;
import com.mall.model.entity.UserCoupon;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 优惠券多商家补丁
 * <p>
 * 核心设计：
 * - shopId = 0 → 平台券，所有店铺商品通用
 * - shopId > 0 → 店铺券，仅对应店铺商品可用
 * <p>
 * 核心变更：
 * 1. getAvailableCoupons — 返回时标注券归属（平台/店铺）
 * 2. matchCoupons — 平台券按整单匹配，店铺券按店铺子订单匹配
 * 3. calculateDiscount — 店铺券只能抵扣对应店铺金额
 * 4. 拆单场景下的优惠券分配策略
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CouponServiceMerchantPatch {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    /**
     * 判断是否为平台券。
     */
    public boolean isPlatformCoupon(Coupon coupon) {
        return coupon.getShopId() == null || coupon.getShopId() == 0;
    }

    /**
     * 判断是否为店铺券。
     */
    public boolean isShopCoupon(Coupon coupon) {
        return coupon.getShopId() != null && coupon.getShopId() > 0;
    }

    /**
     * 获取可用优惠券列表（增强版），标注归属类型。
     * <p>
     * 返回的 Map 结构：
     * - "platformCoupons": 平台券列表
     * - "shopCoupons": 按 shopId 分组的店铺券列表
     */
    public Map<String, Object> getAvailableCouponsCategorized(Long userId) {
        LocalDateTime now = LocalDateTime.now();

        // 查询所有有效券
        List<Coupon> allAvailable = couponMapper.selectList(
                new LambdaQueryWrapper<Coupon>()
                        .eq(Coupon::getStatus, 1)
                        .gt(Coupon::getRemainCount, 0)
                        .le(Coupon::getStartTime, now)
                        .ge(Coupon::getEndTime, now));

        // 查询用户已领取的券（按 couponId 统计）
        Map<Long, Integer> receivedMap = new HashMap<>();
        if (userId != null) {
            List<UserCoupon> userCoupons = userCouponMapper.selectList(
                    new LambdaQueryWrapper<UserCoupon>()
                            .eq(UserCoupon::getUserId, userId));
            for (UserCoupon uc : userCoupons) {
                receivedMap.merge(uc.getCouponId(), 1, Integer::sum);
            }
        }

        List<Coupon> platformCoupons = new ArrayList<>();
        Map<Long, List<Coupon>> shopCouponsMap = new LinkedHashMap<>();

        for (Coupon coupon : allAvailable) {
            // 过滤已达到领取上限的
            Integer received = receivedMap.getOrDefault(coupon.getId(), 0);
            if (received >= coupon.getPerLimit()) {
                continue;
            }

            if (isPlatformCoupon(coupon)) {
                platformCoupons.add(coupon);
            } else {
                shopCouponsMap.computeIfAbsent(coupon.getShopId(), k -> new ArrayList<>())
                        .add(coupon);
            }
        }

        // 按最低消费排序
        platformCoupons.sort(Comparator.comparing(Coupon::getMinAmount));
        shopCouponsMap.values().forEach(list ->
                list.sort(Comparator.comparing(Coupon::getMinAmount)));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("platformCoupons", platformCoupons);
        result.put("shopCoupons", shopCouponsMap);
        return result;
    }

    /**
     * 拆单场景下的优惠券匹配：按店铺维度匹配可用券。
     * <p>
     * 返回结构：
     * - Key = "platform" → 平台券列表（按整单总额匹配）
     * - Key = shopId → 该店铺可用的店铺券列表（按店铺子订单金额匹配）
     */
    public Map<String, List<Map<String, Object>>> matchCouponsForSplitOrder(
            Long userId,
            BigDecimal totalOrderAmount,
            Map<Long, BigDecimal> shopAmounts) {

        LocalDateTime now = LocalDateTime.now();

        List<UserCoupon> userCoupons = userCouponMapper.selectList(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getStatus, 0)
                        .ge(UserCoupon::getExpireTime, now));

        List<Map<String, Object>> platformMatches = new ArrayList<>();
        Map<String, List<Map<String, Object>>> shopMatchesMap = new LinkedHashMap<>();

        for (UserCoupon uc : userCoupons) {
            Coupon coupon = couponMapper.selectById(uc.getCouponId());
            if (coupon == null || coupon.getStatus() != 1) {
                continue;
            }

            if (isPlatformCoupon(coupon)) {
                // 平台券：按总订单金额匹配
                if (totalOrderAmount.compareTo(coupon.getMinAmount()) >= 0) {
                    BigDecimal discount = calculateDiscountAmount(
                            coupon, totalOrderAmount);
                    platformMatches.add(buildCouponMatchInfo(uc, coupon, discount));
                }
            } else {
                // 店铺券：按对应店铺子订单金额匹配
                Long shopId = coupon.getShopId();
                BigDecimal shopAmount = shopAmounts.getOrDefault(shopId, BigDecimal.ZERO);

                if (shopAmount.compareTo(coupon.getMinAmount()) >= 0) {
                    BigDecimal discount = calculateDiscountAmount(coupon, shopAmount);
                    String shopKey = String.valueOf(shopId);
                    shopMatchesMap.computeIfAbsent(shopKey, k -> new ArrayList<>())
                            .add(buildCouponMatchInfo(uc, coupon, discount));
                }
            }
        }

        // 各列表按优惠金额降序
        platformMatches.sort((a, b) ->
                ((BigDecimal) b.get("discount")).compareTo((BigDecimal) a.get("discount")));
        shopMatchesMap.values().forEach(list ->
                list.sort((a, b) ->
                        ((BigDecimal) b.get("discount")).compareTo((BigDecimal) a.get("discount"))));

        Map<String, List<Map<String, Object>>> result = new LinkedHashMap<>();
        result.put("platform", platformMatches);
        result.putAll(shopMatchesMap);
        return result;
    }

    /**
     * 计算店铺券的优惠金额（限定范围为店铺子订单金额）。
     * <p>
     * 与原 calculateDiscount 的区别：
     * - 平台券 orderAmount = 整单总额
     * - 店铺券 orderAmount = 该店铺子订单金额
     */
    public BigDecimal calculateDiscountForShopCoupon(
            Long userId, Long userCouponId, BigDecimal shopOrderAmount) {

        UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon == null || userCoupon.getStatus() != 0) {
            throw new BusinessException(4002, "优惠券不可用");
        }
        if (userCoupon.getUserId() != null && !userCoupon.getUserId().equals(userId)) {
            throw new BusinessException(4002, "优惠券不属于当前用户");
        }

        if (LocalDateTime.now().isAfter(userCoupon.getExpireTime())) {
            throw new BusinessException(4002, "优惠券已过期");
        }

        Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
        if (coupon == null) {
            throw new BusinessException(4002, "优惠券不存在");
        }

        if (!isShopCoupon(coupon)) {
            throw new BusinessException(4003, "此优惠券不是店铺券");
        }

        if (shopOrderAmount.compareTo(coupon.getMinAmount()) < 0) {
            throw new BusinessException(4003,
                    "订单金额未达到店铺券最低使用金额 " + coupon.getMinAmount() + " 元");
        }

        return calculateDiscountAmount(coupon, shopOrderAmount);
    }

    /**
     * 根据券类型计算优惠金额。
     */
    private BigDecimal calculateDiscountAmount(Coupon coupon, BigDecimal orderAmount) {
        return switch (coupon.getType()) {
            case 1 -> // 满减
                    coupon.getDiscountValue().min(orderAmount);
            case 2 -> // 折扣（coupon.getDiscountValue() 存折扣百分比，如 85 表示 8.5 折）
                    orderAmount.multiply(BigDecimal.valueOf(100).subtract(coupon.getDiscountValue()))
                            .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            case 3 -> // 立减
                    coupon.getDiscountValue().min(orderAmount);
            default -> BigDecimal.ZERO;
        };
    }

    /**
     * 构建优惠券匹配信息 Map。
     */
    private Map<String, Object> buildCouponMatchInfo(
            UserCoupon uc, Coupon coupon, BigDecimal discount) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("userCouponId", uc.getId());
        info.put("couponId", coupon.getId());
        info.put("couponName", coupon.getName());
        info.put("type", coupon.getType());
        info.put("shopId", coupon.getShopId());
        info.put("isPlatform", isPlatformCoupon(coupon));
        info.put("discountValue", coupon.getDiscountValue());
        info.put("minAmount", coupon.getMinAmount());
        info.put("discount", discount);
        info.put("expireTime", uc.getExpireTime());
        return info;
    }

    /**
     * 获取店铺发放的优惠券列表。
     */
    public List<Coupon> getShopCoupons(Long shopId) {
        return couponMapper.selectList(
                new LambdaQueryWrapper<Coupon>()
                        .eq(Coupon::getShopId, shopId)
                        .eq(Coupon::getStatus, 1)
                        .orderByAsc(Coupon::getMinAmount));
    }

    /**
     * 获取平台发放的优惠券列表。
     */
    public List<Coupon> getPlatformCoupons() {
        return couponMapper.selectList(
                new LambdaQueryWrapper<Coupon>()
                        .eq(Coupon::getShopId, 0)
                        .eq(Coupon::getStatus, 1)
                        .orderByAsc(Coupon::getMinAmount));
    }
}
