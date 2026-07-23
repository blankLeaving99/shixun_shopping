package com.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.Review;
import com.mall.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Review>();
        wrapper.eq(spuId != null, Review::getSpuId, spuId)
                .eq(rating != null, Review::getRating, rating)
                .eq(auditStatus != null, Review::getAuditStatus, auditStatus)
                .orderByDesc(Review::getCreateTime);
        Page<Review> result = reviewService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }
}
