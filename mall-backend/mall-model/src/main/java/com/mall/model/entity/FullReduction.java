package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("full_reduction")
public class FullReduction {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer scope;
    private String scopeIds;
    private String rules;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
