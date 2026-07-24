package com.mall.model.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SeckillProductDTO {

    @NotNull
    private Long sessionId;

    @NotNull
    private Long spuId;

    @NotNull
    private Long skuId;

    @NotNull
    private BigDecimal seckillPrice;

    @NotNull
    private Integer seckillStock;

    private Integer limitCount = 1;
}
