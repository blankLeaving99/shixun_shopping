package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("price_history")
public class PriceHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long skuId;
    private BigDecimal price;
    private LocalDateTime recordTime;
}
