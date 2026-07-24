package com.mall.model.dto;

import lombok.Data;

/**
 * 店铺查询DTO
 */
@Data
public class ShopQueryDTO {

    private String keyword;

    private Integer status;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}