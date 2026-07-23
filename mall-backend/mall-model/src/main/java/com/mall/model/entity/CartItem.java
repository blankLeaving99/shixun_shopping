package com.mall.model.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 购物车商品（Redis存储用）
 */
@Data
public class CartItem implements Serializable {

    private Long skuId;

    private Integer count;

    private Boolean selected;

    private Long addTime;
}
