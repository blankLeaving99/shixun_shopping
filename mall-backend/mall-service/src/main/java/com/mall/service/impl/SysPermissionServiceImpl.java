package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.dao.mapper.SysPermissionMapper;
import com.mall.model.entity.SysPermission;
import com.mall.service.SysPermissionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    @Override
    public List<SysPermission> getPermissionTree() {
        List<SysPermission> all = this.list(new LambdaQueryWrapper<SysPermission>()
                .orderByAsc(SysPermission::getSort));

        Map<Long, List<SysPermission>> grouped = all.stream()
                .collect(Collectors.groupingBy(SysPermission::getParentId));

        return grouped.getOrDefault(0L, new ArrayList<>());
    }
}
