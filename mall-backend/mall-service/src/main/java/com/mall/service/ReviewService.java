package com.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.Review;

import java.util.Map;

public interface ReviewService extends IService<Review> {

    /**
     * 发表评价
     */
    void addReview(Long userId, Review review);

    /**
     * 获取商品评价列表（只返回审核通过的）
     */
    Page<Review> getProductReviews(Long spuId, Integer rating, Integer page, Integer pageSize);

    /**
     * 获取商品评价统计
     */
    Map<String, Object> getReviewStats(Long spuId);

    /**
     * 追评
     */
    void appendReview(Long userId, Long reviewId, String content);

    /**
     * 商家回复
     */
    void replyReview(Long reviewId, String reply);

    /**
     * 审核评价
     */
    void auditReview(Long reviewId, boolean approved, String remark, Long auditorId);

    /**
     * 删除评价
     */
    void deleteReview(Long reviewId);
}
