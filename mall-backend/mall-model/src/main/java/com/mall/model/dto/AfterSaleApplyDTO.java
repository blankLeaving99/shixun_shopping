package com.mall.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 申请售后DTO
 */
@Data
public class AfterSaleApplyDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "售后类型不能为空")
    private Integer type; // 1仅退款 2退货退款 3换货

    private String reason;

    private String description;

    private String images;

    private BigDecimal refundAmount;
}
