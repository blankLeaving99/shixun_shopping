package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_login_log")
public class SysLoginLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String username;

    private Integer loginType;

    private String ip;

    private String device;

    private String browser;

    private String os;

    private Integer status;

    private String message;

    private LocalDateTime loginTime;
}
