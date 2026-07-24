package com.mall.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.Review;
import com.mall.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "评价接口")
@RestController
@RequestMapping("/api/portal/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "发表评价")
    @PostMapping("/add")
    @OperLog(module = "评价", operation = "发表评价")
    public Result<Void> addReview(Authentication authentication, @RequestBody Map<String, Object> params) {
        Long userId = (Long) authentication.getPrincipal();
        Review review = new Review();
        review.setSpuId(Long.valueOf(params.get("spuId").toString()));
        review.setSkuId(Long.valueOf(params.get("skuId").toString()));
        review.setOrderId(Long.valueOf(params.get("orderId").toString()));
        review.setOrderNo((String) params.get("orderNo"));
        review.setRating(Integer.valueOf(params.get("rating").toString()));
        review.setContent((String) params.get("content"));
        review.setImages((String) params.get("images"));
        review.setIsAnonymous(params.get("isAnonymous") != null ? Integer.valueOf(params.get("isAnonymous").toString()) : 0);
        reviewService.addReview(userId, review);
        return Result.success();
    }

    @Operation(summary = "商品评价列表")
    @GetMapping("/product/{spuId}")
    public Result<PageResult<Review>> getProductReviews(
            @PathVariable Long spuId,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getSpuId, spuId)
               .eq(Review::getStatus, 1)
               .orderByDesc(Review::getCreateTime);
        Page<Review> pageResult = reviewService.page(new Page<>(page, pageSize), wrapper);
        PageResult<Review> result = new PageResult<>();
        result.setList(pageResult.getRecords());
        result.setTotal(pageResult.getTotal());
        return Result.success(result);
    }

    @Operation(summary = "我的评价列表")
    @GetMapping("/mine")
    public Result<PageResult<Review>> getMyReviews(
            Authentication authentication,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = (Long) authentication.getPrincipal();
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getUserId, userId)
               .orderByDesc(Review::getCreateTime);
        Page<Review> pageResult = reviewService.page(new Page<>(page, pageSize), wrapper);
        PageResult<Review> result = new PageResult<>();
        result.setList(pageResult.getRecords());
        result.setTotal(pageResult.getTotal());
        return Result.success(result);
    }

    @Operation(summary = "追评")
    @PostMapping("/append/{id}")
    public Result<Void> appendReview(@PathVariable Long id,
                                     @RequestBody Map<String, String> params,
                                     Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        String content = params.get("content");
        reviewService.appendReview(userId, id, content);
        return Result.success();
    }
}
