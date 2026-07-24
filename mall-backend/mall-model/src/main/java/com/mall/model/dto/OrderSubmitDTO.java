package com.mall.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 提交订单DTO
 */
@Data
public class OrderSubmitDTO {

    @NotNull(message = "收货地址ID不能为空")
    private Long addressId;

    @NotNull(message = "购物车SKU列表不能为空")
    private List<Long> skuIds;

    private List<OrderItemDTO> skuItems;

    private Long couponId;

    private Boolean usePoints;

    private String remark;

    private Long shippingTemplateId;
}
