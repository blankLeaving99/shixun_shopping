package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_cancel")
public class UserCancel {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer status;
    private LocalDateTime cancelTime;
    private LocalDateTime expireTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
