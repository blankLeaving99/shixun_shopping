package com.mall.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单商品项VO
 */
@Data
public class OrderItemVO implements Serializable {

    private Long skuId;
    private Long spuId;
    private String skuName;
    private String skuImage;
    private String skuSpecs;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal totalPrice;
}
