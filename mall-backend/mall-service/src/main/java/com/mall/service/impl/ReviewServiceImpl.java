package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.ReviewMapper;
import com.mall.model.entity.Review;
import com.mall.service.ReviewService;
import com.mall.service.SensitiveWordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    private final SensitiveWordService sensitiveWordService;

    @Override
    public void addReview(Long userId, Review review) {
        // 检查是否已评价
        Long count = this.count(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, review.getOrderId())
                .eq(Review::getSkuId, review.getSkuId())
                .eq(Review::getUserId, userId));
        if (count > 0) {
            throw new BusinessException("您已评价过该商品");
        }

        // 敏感词过滤
        if (review.getContent() != null && sensitiveWordService.containsSensitive(review.getContent())) {
            throw new BusinessException("评价内容包含敏感词，请修改后重试");
        }

        review.setUserId(userId);
        review.setStatus(1);
        review.setAuditStatus(0); // 待审核
        this.save(review);
    }

    @Override
    public Page<Review> getProductReviews(Long spuId, Integer rating, Integer page, Integer pageSize) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<Review>()
                .eq(Review::getSpuId, spuId)
                .eq(Review::getStatus, 1)
                .eq(Review::getAuditStatus, 1) // 只返回审核通过的
                .eq(rating != null, Review::getRating, rating)
                .orderByDesc(Review::getCreateTime);
        return this.page(new Page<>(page, pageSize), wrapper);
    }

    @Override
    public Map<String, Object> getReviewStats(Long spuId) {
        Map<String, Object> stats = new HashMap<>();

        // 总评价数（只统计审核通过的）
        Long total = this.count(new LambdaQueryWrapper<Review>()
                .eq(Review::getSpuId, spuId)
                .eq(Review::getStatus, 1)
                .eq(Review::getAuditStatus, 1));
        stats.put("total", total);

        // 各星级数量
        for (int i = 1; i <= 5; i++) {
            Long count = this.count(new LambdaQueryWrapper<Review>()
                    .eq(Review::getSpuId, spuId)
                    .eq(Review::getStatus, 1)
                    .eq(Review::getAuditStatus, 1)
                    .eq(Review::getRating, i));
            stats.put("rating" + i, count);
        }

        // 好评率（4-5星）
        if (total > 0) {
            Long goodCount = this.count(new LambdaQueryWrapper<Review>()
                    .eq(Review::getSpuId, spuId)
                    .eq(Review::getStatus, 1)
                    .eq(Review::getAuditStatus, 1)
                    .ge(Review::getRating, 4));
            stats.put("goodRate", (double) goodCount / total * 100);
        } else {
            stats.put("goodRate", 0.0);
        }

        return stats;
    }

    @Override
    public void appendReview(Long userId, Long reviewId, String content) {
        Review review = this.getById(reviewId);
        if (review == null || !review.getUserId().equals(userId)) {
            throw new BusinessException("评价不存在");
        }
        if (review.getAppendContent() != null) {
            throw new BusinessException("已追评");
        }
        // 15天内可追评
        if (review.getCreateTime().plusDays(15).isBefore(LocalDateTime.now())) {
            throw new BusinessException("已超过追评期限");
        }

        // 敏感词过滤
        if (content != null && sensitiveWordService.containsSensitive(content)) {
            throw new BusinessException("追评内容包含敏感词，请修改后重试");
        }

        review.setAppendContent(content);
        review.setAppendTime(LocalDateTime.now());
        this.updateById(review);
    }

    @Override
    public void replyReview(Long reviewId, String reply) {
        Review review = this.getById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }

        review.setReply(reply);
        review.setReplyTime(LocalDateTime.now());
        this.updateById(review);
    }

    @Override
    public void auditReview(Long reviewId, boolean approved, String remark, Long auditorId) {
        Review review = this.getById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        if (review.getAuditStatus() != 0) {
            throw new BusinessException("该评价已审核");
        }

        review.setAuditStatus(approved ? 1 : 2);
        review.setAuditRemark(remark);
        review.setAuditTime(LocalDateTime.now());
        review.setAuditorId(auditorId);
        this.updateById(review);
    }

    @Override
    public void deleteReview(Long reviewId) {
        Review review = this.getById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        // 逻辑删除
        review.setStatus(0);
        this.updateById(review);
    }
}
