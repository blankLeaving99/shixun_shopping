package com.mall.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 购物车更新DTO
 */
@Data
public class CartUpdateDTO {

    @NotNull(message = "SKU ID不能为空")
    private Long skuId;

    private Integer count;

    private Boolean selected;
}
