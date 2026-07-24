package com.mall.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 店铺申请DTO
 */
@Data
public class ShopApplyDTO {

    @NotBlank(message = "店铺名称不能为空")
    private String shopName;

    @NotBlank(message = "店铺描述不能为空")
    private String description;

    @NotBlank(message = "联系人姓名不能为空")
    private String contactName;

    @NotBlank(message = "联系人电话不能为空")
    private String contactPhone;

    private String contactEmail;

    @NotBlank(message = "营业执照不能为空")
    private String businessLicense;

    private String logo;

    private String address;
}