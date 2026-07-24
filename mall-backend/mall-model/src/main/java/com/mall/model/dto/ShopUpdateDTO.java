package com.mall.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 店铺更新DTO
 */
@Data
public class ShopUpdateDTO {

    @NotNull(message = "店铺ID不能为空")
    private Long shopId;

    private String shopName;

    private String description;

    private String contactName;

    private String contactPhone;

    private String contactEmail;

    private String logo;

    private String address;
}