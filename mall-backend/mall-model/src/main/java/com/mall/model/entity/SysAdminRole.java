package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_admin_role")
public class SysAdminRole {

    private Long adminId;

    private Long roleId;
}
