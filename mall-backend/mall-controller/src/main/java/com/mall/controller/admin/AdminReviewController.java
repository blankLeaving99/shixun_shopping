package com.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.Review;
import com.mall.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "评价管理")
@RestController
@RequestMapping("/api/admin/review")
@RequiredArgsConstructor
public class AdminReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "分页查询评价列表")
    @GetMapping("/page")
    public Result<PageResult<Review>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long spuId,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) Integer auditStatus) {
        Page<Review> pageParam = new Page<>(page, pageSize);
        var wrapper = new LambdaQueryWrapper<Review>();
        wrapper.eq(spuId != null, Review::getSpuId, spuId)
                .eq(rating != null, Review::getRating, rating)
                .eq(auditStatus != null, Review::getAuditStatus, auditStatus)
                .orderByDesc(Review::getCreateTime);
        Page<Review> result = reviewService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "审核评价")
    @OperLog(module = "评价管理", operation = "审核评价")
    @PutMapping("/{id}/audit")
    public Result<Void> auditReview(@PathVariable Long id,
                                    @RequestBody Map<String, Object> params,
                                    Authentication authentication) {
        Boolean approved = (Boolean) params.get("approved");
        String remark = (String) params.getOrDefault("remark", "");
        Long auditorId = (Long) authentication.getPrincipal();
        reviewService.auditReview(id, approved, remark, auditorId);
        return Result.success();
    }

    @Operation(summary = "商家回复评价")
    @OperLog(module = "评价管理", operation = "回复评价")
    @PostMapping("/{id}/reply")
    public Result<Void> replyReview(@PathVariable Long id,
                                    @RequestBody Map<String, String> params) {
        String reply = params.get("reply");
        reviewService.replyReview(id, reply);
        return Result.success();
    }

    @Operation(summary = "评价统计数据")
    @GetMapping("/stats/{spuId}")
    public Result<Map<String, Object>> getReviewStats(@PathVariable Long spuId) {
        Map<String, Object> stats = reviewService.getReviewStats(spuId);
        return Result.success(stats);
    }

    @Operation(summary = "删除评价")
    @OperLog(module = "评价管理", operation = "删除评价")
    @DeleteMapping("/{id}")
    public Result<Void> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return Result.success();
    }
}
