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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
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

        // Build per-user received count map
        Map<Long, Integer> receivedMap = new HashMap<>();
        if (userId != null) {
            List<UserCoupon> userCoupons = userCouponMapper.selectList(
                new LambdaQueryWrapper<UserCoupon>()
                    .eq(UserCoupon::getUserId, userId));
            for (UserCoupon uc : userCoupons) {
                receivedMap.merge(uc.getCouponId(), 1, Integer::sum);
            }
        }

        // Filter out coupons where user has reached the per-user limit
        final Map<Long, Integer> finalReceivedMap = receivedMap;
        return allAvailable.stream().filter(coupon -> {
            Integer received = finalReceivedMap.getOrDefault(coupon.getId(), 0);
            return received < coupon.getPerLimit();
        }).collect(Collectors.toList());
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

        // Use conditional update to prevent race condition on remainCount
        boolean updated = baseMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Coupon>()
                        .eq(Coupon::getId, couponId)
                        .gt(Coupon::getRemainCount, 0)
                        .setSql("remain_count = remain_count - 1")) > 0;
        if (!updated) {
            throw new BusinessException(ErrorCode.COUPON_INVALID, "优惠券已领完");
        }

        long userReceived = userCouponMapper.selectCount(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getCouponId, couponId));
        if (userReceived >= coupon.getPerLimit()) {
            // Roll back remainCount since the user can't actually receive
            baseMapper.update(null,
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Coupon>()
                            .eq(Coupon::getId, couponId)
                            .setSql("remain_count = remain_count + 1"));
            throw new BusinessException(ErrorCode.COUPON_INVALID, "已达到领取上限");
        }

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

    @Override
    public List<Map<String, Object>> matchCoupons(Long userId, BigDecimal orderAmount, List<Long> skuIds) {
        LocalDateTime now = LocalDateTime.now();

        // 查找用户所有未使用且未过期的优惠券
        List<UserCoupon> userCoupons = userCouponMapper.selectList(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, 0)
                .ge(UserCoupon::getExpireTime, now)
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (UserCoupon uc : userCoupons) {
            Coupon coupon = this.getById(uc.getCouponId());
            if (coupon == null || coupon.getStatus() != 1) {
                continue;
            }

            // 检查最低消费金额
            if (orderAmount.compareTo(coupon.getMinAmount()) < 0) {
                continue;
            }

            // 检查优惠券适用范围（scope: 0=全场, 1=指定分类, 2=指定商品）
            if (coupon.getScope() != null && coupon.getScope() != 0) {
                if (skuIds == null || skuIds.isEmpty()) {
                    continue;
                }
                // TODO: 验证skuIds是否在适用范围内，此处简化为全场可用
            }

            // 计算优惠金额
            BigDecimal discount = BigDecimal.ZERO;
            switch (coupon.getType()) {
                case 1: // 满减
                    discount = coupon.getDiscountValue().min(orderAmount);
                    break;
                case 2: // 折扣
                    discount = orderAmount.multiply(
                        BigDecimal.valueOf(100).subtract(coupon.getDiscountValue())
                    ).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                    break;
                case 3: // 立减
                    discount = coupon.getDiscountValue().min(orderAmount);
                    break;
            }

            Map<String, Object> couponInfo = new LinkedHashMap<>();
            couponInfo.put("userCouponId", uc.getId());
            couponInfo.put("couponId", coupon.getId());
            couponInfo.put("couponName", coupon.getName());
            couponInfo.put("type", coupon.getType());
            couponInfo.put("discountValue", coupon.getDiscountValue());
            couponInfo.put("minAmount", coupon.getMinAmount());
            couponInfo.put("discount", discount);
            couponInfo.put("expireTime", uc.getExpireTime());
            result.add(couponInfo);
        }

        // 按优惠金额降序排列
        result.sort((a, b) -> ((BigDecimal) b.get("discount")).compareTo((BigDecimal) a.get("discount")));
        return result;
    }

    @Override
    @Transactional
    public void scanExpiredCoupons() {
        LocalDateTime now = LocalDateTime.now();
        List<UserCoupon> expiredCoupons = userCouponMapper.selectList(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getStatus, 0)
                .lt(UserCoupon::getExpireTime, now)
        );

        for (UserCoupon uc : expiredCoupons) {
            uc.setStatus(2); // 标记为已过期
            userCouponMapper.updateById(uc);
        }

        if (!expiredCoupons.isEmpty()) {
            log.info("扫描过期优惠券，共处理{}条", expiredCoupons.size());
        }
    }

    @Override
    @Transactional
    public void useCoupon(Long userCouponId, Long orderId) {
        UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon == null || userCoupon.getStatus() != 0) {
            throw new BusinessException(4002, "优惠券不可用");
        }
        userCoupon.setStatus(1);
        userCoupon.setOrderId(orderId);
        userCoupon.setUseTime(LocalDateTime.now());
        userCouponMapper.updateById(userCoupon);
    }

    @Override
    @Transactional
    public void releaseCoupon(Long userCouponId) {
        UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon == null) return;
        userCoupon.setStatus(0);
        userCoupon.setOrderId(null);
        userCoupon.setUseTime(null);
        userCouponMapper.updateById(userCoupon);
    }

    @Override
    @Transactional
    public void grantToUser(Long couponId, Long userId) {
        Coupon coupon = this.getById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            throw new BusinessException(4004, "优惠券不存在或已禁用");
        }
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0);
        userCoupon.setReceiveTime(LocalDateTime.now());
        if (coupon.getStartTime() != null) {
            userCoupon.setExpireTime(coupon.getEndTime());
        } else {
            // 默认30天有效期
            userCoupon.setExpireTime(LocalDateTime.now().plusDays(30));
        }
        userCouponMapper.insert(userCoupon);
    }

    @Override
    public Map<String, Object> getCouponStats(Long couponId) {
        long totalIssued = userCouponMapper.selectCount(
            new LambdaQueryWrapper<UserCoupon>().eq(UserCoupon::getCouponId, couponId));
        long totalUsed = userCouponMapper.selectCount(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getCouponId, couponId)
                .eq(UserCoupon::getStatus, 1));
        long totalExpired = userCouponMapper.selectCount(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getCouponId, couponId)
                .eq(UserCoupon::getStatus, 2));
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalIssued", totalIssued);
        stats.put("totalUsed", totalUsed);
        stats.put("totalExpired", totalExpired);
        stats.put("totalPending", totalIssued - totalUsed - totalExpired);
        return stats;
    }
}
