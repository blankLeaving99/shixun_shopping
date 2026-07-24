package com.mall.controller.portal;

import com.mall.common.result.Result;
import com.mall.model.entity.Coupon;
import com.mall.model.entity.UserCoupon;
import com.mall.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Tag(name = "优惠券接口")
@RestController
@RequestMapping("/api/portal/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @Operation(summary = "可领取优惠券列表")
    @GetMapping("/available")
    public Result<List<Coupon>> getAvailableCoupons(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(couponService.getAvailableCoupons(userId));
    }

    @Operation(summary = "领取优惠券")
    @PostMapping("/receive/{id}")
    public Result<UserCoupon> receiveCoupon(Authentication authentication,
                                            @PathVariable Long id) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(couponService.receiveCoupon(userId, id));
    }

    @Operation(summary = "我的优惠券")
    @GetMapping("/mine")
    public Result<List<UserCoupon>> getMyCoupons(Authentication authentication,
                                                 @RequestParam(required = false) Integer status) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(couponService.getUserCoupons(userId, status));
    }

    @Operation(summary = "匹配可用优惠券")
    @GetMapping("/match")
    public Result<List<Map<String, Object>>> matchCoupons(
            Authentication authentication,
            @RequestParam BigDecimal orderAmount,
            @RequestParam List<Long> skuIds) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(couponService.matchCoupons(userId, orderAmount, skuIds));
    }
}
