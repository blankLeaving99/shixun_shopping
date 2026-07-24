package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("shipping_region")
public class ShippingRegion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long templateId;
    private Integer regionType;
    private String regions;
    private BigDecimal extraFee;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
