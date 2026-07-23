package com.mall.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * SKU VO
 */
@Data
public class SkuVO implements Serializable {

    private Long id;
    private String skuName;
    private String specs;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer sales;
    private String image;
}
