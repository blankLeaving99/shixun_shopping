package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.SysPermission;

import java.util.List;
import java.util.Map;

public interface SysPermissionService extends IService<SysPermission> {

    List<Map<String, Object>> getPermissionTree();
}
