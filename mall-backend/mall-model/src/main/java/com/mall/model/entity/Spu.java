package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonRawValue;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * SPU（标准产品单元）
 */
@Data
@TableName("spu")
public class Spu {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long shopId;

    private String spuName;

    private String subTitle;

    private Long categoryId;

    private Long brandId;

    @JsonRawValue
    private String mainImages;

    private String videoUrl;

    private String detailHtml;

    @JsonRawValue
    private String params;

    private BigDecimal priceMin;

    private BigDecimal priceMax;

    private Integer totalSales;

    private Integer status;

    private Integer isNew;

    private Integer isRecommend;

    private Integer sort;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
