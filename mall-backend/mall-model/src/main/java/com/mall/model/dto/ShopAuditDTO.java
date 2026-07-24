package com.mall.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 店铺审核DTO
 */
@Data
public class ShopAuditDTO {

    @NotNull(message = "店铺ID不能为空")
    private Long shopId;

    @NotNull(message = "审核状态不能为空")
    private Integer auditStatus;

    private String auditComments;
}