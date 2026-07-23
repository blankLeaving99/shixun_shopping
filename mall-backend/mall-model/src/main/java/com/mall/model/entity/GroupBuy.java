package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("group_buy")
public class GroupBuy {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Long spuId;
    private Long skuId;
    private BigDecimal groupPrice;
    private Integer groupCount;
    private Integer timeLimit;
    private Integer maxGroups;
    private Integer currentGroups;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
