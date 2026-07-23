package com.mall.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 购物车商品VO
 */
@Data
public class CartItemVO implements Serializable {

    private Long skuId;

    private Long spuId;

    private String spuName;

    private String skuName;

    private String image;

    private String specs;

    private BigDecimal price;

    private Integer stock;

    private Integer count;

    private Boolean selected;

    private Boolean valid;
}
