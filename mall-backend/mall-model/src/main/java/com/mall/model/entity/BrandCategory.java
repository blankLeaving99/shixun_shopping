package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("brand_category")
public class BrandCategory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long brandId;

    private Long categoryId;
}
