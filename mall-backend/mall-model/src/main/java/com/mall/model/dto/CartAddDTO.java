package com.mall.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 添加购物车DTO
 */
@Data
public class CartAddDTO {

    @NotNull(message = "SKU ID不能为空")
    private Long skuId;

    @NotNull(message = "数量不能为空")
    private Integer count;
}
