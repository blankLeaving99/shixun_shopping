package com.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.Coupon;
import com.mall.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "优惠券管理")
@RestController
@RequestMapping("/api/admin/coupon")
@RequiredArgsConstructor
public class AdminCouponController {

    private final CouponService couponService;

    @Operation(summary = "分页查询优惠券列表")
    @GetMapping("/page")
    public Result<PageResult<Coupon>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        Page<Coupon> pageParam = new Page<>(page, pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Coupon>();
        wrapper.like(name != null && !name.isEmpty(), Coupon::getName, name)
                .eq(type != null, Coupon::getType, type)
                .eq(status != null, Coupon::getStatus, status)
                .orderByDesc(Coupon::getCreateTime);
        Page<Coupon> result = couponService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "创建优惠券")
    @OperLog(module = "优惠券管理", operation = "新增优惠券")
    @PostMapping
    public Result<Void> create(@RequestBody Coupon coupon) {
        couponService.save(coupon);
        return Result.success();
    }

    @Operation(summary = "编辑优惠券")
    @OperLog(module = "优惠券管理", operation = "修改优惠券")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Coupon coupon) {
        coupon.setId(id);
        couponService.updateById(coupon);
        return Result.success();
    }

    @Operation(summary = "启用/停用优惠券")
    @OperLog(module = "优惠券管理", operation = "启用/停用优惠券")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Coupon coupon = new Coupon();
        coupon.setId(id);
        coupon.setStatus(status);
        couponService.updateById(coupon);
        return Result.success();
    }

    @Operation(summary = "删除优惠券")
    @OperLog(module = "优惠券管理", operation = "删除优惠券")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        couponService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "发放优惠券给指定用户")
    @PostMapping("/{id}/grant")
    public Result<Void> grantCoupon(@PathVariable Long id, @RequestParam Long userId) {
        couponService.grantToUser(id, userId);
        return Result.success();
    }

    @Operation(summary = "优惠券统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.success(couponService.getCouponStats(null));
    }
}
