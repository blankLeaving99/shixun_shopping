package com.mall.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商品详情VO
 */
@Data
public class ProductDetailVO implements Serializable {

    private Long id;
    private String spuName;
    private String subTitle;
    private Long categoryId;
    private Long brandId;
    private String brandName;
    private List<String> mainImages;
    private String videoUrl;
    private String detailHtml;
    private String params;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private Integer totalSales;
    private List<SkuVO> skus;
    private List<String> specKeys;
}
