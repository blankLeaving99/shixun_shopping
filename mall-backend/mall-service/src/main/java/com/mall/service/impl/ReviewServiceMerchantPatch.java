package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.ReviewMapper;
import com.mall.dao.mapper.SkuMapper;
import com.mall.dao.mapper.SpuMapper;
import com.mall.model.entity.Review;
import com.mall.model.entity.Sku;
import com.mall.model.entity.Spu;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 评价多商家补丁
 * <p>
 * 核心变更：
 * 1. addReview — 发表评价时自动回填 shopId（通过 SKU → Spu 链路）
 * 2. replyReview — 限定商家只能回复本店铺的评价
 * 3. deleteReview — 商家只能删除本店铺的评价
 * 4. getShopReviews — 商家后台：获取本店铺的全部评价
 * 5. getShopReviewStats — 商家后台：店铺维度评价统计
 * 6. getShopRatingOverview — 商家后台：店铺评分概览
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewServiceMerchantPatch {

    private final ReviewMapper reviewMapper;
    private final SkuMapper skuMapper;
    private final SpuMapper spuMapper;

    /**
     * 根据 SKU 反查 shopId。
     */
    public Long resolveShopId(Long skuId) {
        Sku sku = skuMapper.selectById(skuId);
        if (sku == null) return 0L;

        if (sku.getShopId() != null && sku.getShopId() > 0) {
            return sku.getShopId();
        }
        if (sku.getSpuId() != null) {
            Spu spu = spuMapper.selectById(sku.getSpuId());
            if (spu != null && spu.getShopId() != null) {
                return spu.getShopId();
            }
        }
        return 0L;
    }

    /**
     * 发表评价（增强版）：自动回填 shopId。
     */
    public void addReviewWithShop(Long userId, Review review) {
        Long shopId = resolveShopId(review.getSkuId());
        review.setShopId(shopId);
        review.setUserId(userId);
        review.setStatus(1);
        review.setAuditStatus(0);
        this.save(review);
    }

    private void save(Review review) {
        reviewMapper.insert(review);
    }

    /**
     * 商家回复评价（增强版）：校验店铺归属。
     */
    public void replyReviewByShop(Long reviewId, Long shopId, String reply) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        if (!isOwnedByShop(review, shopId)) {
            throw new BusinessException("无权回复此评价");
        }

        review.setReply(reply);
        review.setReplyTime(LocalDateTime.now());
        reviewMapper.updateById(review);
    }

    /**
     * 商家删除评价（增强版）：校验店铺归属。
     */
    public void deleteReviewByShop(Long reviewId, Long shopId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        if (!isOwnedByShop(review, shopId)) {
            throw new BusinessException("无权删除此评价");
        }

        review.setStatus(0);
        reviewMapper.updateById(review);
    }

    /**
     * 商家审核评价（增强版）：校验店铺归属。
     */
    public void auditReviewByShop(Long reviewId, Long shopId,
                                   boolean approved, String remark, Long auditorId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        if (!isOwnedByShop(review, shopId)) {
            throw new BusinessException("无权审核此评价");
        }
        if (review.getAuditStatus() != 0) {
            throw new BusinessException("该评价已审核");
        }

        review.setAuditStatus(approved ? 1 : 2);
        review.setAuditRemark(remark);
        review.setAuditTime(LocalDateTime.now());
        review.setAuditorId(auditorId);
        reviewMapper.updateById(review);
    }

    /**
     * 获取店铺的所有评价（商家后台）。
     * 支持按星级、审核状态筛选。
     */
    public Page<Review> getShopReviews(Long shopId, Integer rating,
                                       Integer auditStatus, int page, int pageSize) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<Review>()
                .eq(Review::getShopId, shopId)
                .eq(Review::getStatus, 1)
                .eq(rating != null, Review::getRating, rating)
                .eq(auditStatus != null, Review::getAuditStatus, auditStatus)
                .orderByDesc(Review::getCreateTime);

        return reviewMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    /**
     * 获取店铺评价统计。
     * 返回各星级数量、好评率、平均评分。
     */
    public Map<String, Object> getShopReviewStats(Long shopId) {
        Map<String, Object> stats = new LinkedHashMap<>();

        // 总评价数（审核通过）
        Long total = reviewMapper.selectCount(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getShopId, shopId)
                        .eq(Review::getStatus, 1)
                        .eq(Review::getAuditStatus, 1));
        stats.put("total", total);

        // 各星级数量
        long totalRatingSum = 0;
        for (int i = 1; i <= 5; i++) {
            Long count = reviewMapper.selectCount(
                    new LambdaQueryWrapper<Review>()
                            .eq(Review::getShopId, shopId)
                            .eq(Review::getStatus, 1)
                            .eq(Review::getAuditStatus, 1)
                            .eq(Review::getRating, i));
            stats.put("rating" + i, count);
            totalRatingSum += (long) i * count;
        }

        // 平均评分
        if (total > 0) {
            double avgRating = (double) totalRatingSum / total;
            stats.put("avgRating", Math.round(avgRating * 10.0) / 10.0);
        } else {
            stats.put("avgRating", 0.0);
        }

        // 好评率（4-5星）
        if (total > 0) {
            Long goodCount = reviewMapper.selectCount(
                    new LambdaQueryWrapper<Review>()
                            .eq(Review::getShopId, shopId)
                            .eq(Review::getStatus, 1)
                            .eq(Review::getAuditStatus, 1)
                            .ge(Review::getRating, 4));
            stats.put("goodRate", (double) goodCount / total * 100);
        } else {
            stats.put("goodRate", 0.0);
        }

        // 待审核数
        Long pendingCount = reviewMapper.selectCount(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getShopId, shopId)
                        .eq(Review::getStatus, 1)
                        .eq(Review::getAuditStatus, 0));
        stats.put("pendingCount", pendingCount);

        return stats;
    }

    /**
     * 商家评分概览（综合维度）。
     * 返回商品评分、物流评分、服务评分等（需 Review 实体扩展字段支持）。
     */
    public Map<String, Object> getShopRatingOverview(Long shopId) {
        // 获取该店铺所有 SPU 的评价
        List<Spu> shopProducts = spuMapper.selectList(
                new LambdaQueryWrapper<Spu>()
                        .eq(Spu::getShopId, shopId)
                        .select(Spu::getId));

        Set<Long> spuIds = shopProducts.stream()
                .map(Spu::getId)
                .collect(Collectors.toSet());

        if (spuIds.isEmpty()) {
            return Map.of("avgRating", 0.0, "totalReviews", 0, "responseRate", 0.0);
        }

        // 查询这些 SPU 下的所有已审核评价
        List<Review> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .in(Review::getSpuId, spuIds)
                        .eq(Review::getStatus, 1)
                        .eq(Review::getAuditStatus, 1));

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("totalReviews", reviews.size());

        if (reviews.isEmpty()) {
            overview.put("avgRating", 0.0);
            overview.put("responseRate", 0.0);
            return overview;
        }

        // 平均评分
        double avg = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        overview.put("avgRating", Math.round(avg * 10.0) / 10.0);

        // 商家回复率
        long repliedCount = reviews.stream()
                .filter(r -> r.getReply() != null && !r.getReply().isEmpty())
                .count();
        overview.put("responseRate",
                Math.round((double) repliedCount / reviews.size() * 10000.0) / 100.0);

        return overview;
    }

    /**
     * 判断评价是否属于指定店铺。
     */
    private boolean isOwnedByShop(Review review, Long shopId) {
        if (review.getShopId() != null && review.getShopId() > 0) {
            return shopId.equals(review.getShopId());
        }
        // shopId 为空时回溯到 SKU → Spu
        Long resolvedShopId = resolveShopId(review.getSkuId());
        return shopId.equals(resolvedShopId);
    }
}
