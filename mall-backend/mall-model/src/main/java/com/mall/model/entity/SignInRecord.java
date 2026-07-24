package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sign_in_record")
public class SignInRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer continuousDays;
    private Integer points;
    private String source;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
