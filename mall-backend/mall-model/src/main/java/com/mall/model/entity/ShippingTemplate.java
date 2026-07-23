package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("shipping_template")
public class ShippingTemplate {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Integer chargeType;

    private BigDecimal firstFee;

    private Integer firstCount;

    private BigDecimal addFee;

    private Integer addCount;

    private BigDecimal freeAmount;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
