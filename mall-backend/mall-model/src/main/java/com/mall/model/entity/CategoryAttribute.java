package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("category_attribute")
public class CategoryAttribute {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long categoryId;
    private String attrName;
    private String attrValues;
    private Integer sort;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
