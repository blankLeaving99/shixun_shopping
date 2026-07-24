package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.dao.mapper.SysPermissionMapper;
import com.mall.model.entity.SysPermission;
import com.mall.service.SysPermissionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    @Override
    public List<Map<String, Object>> getPermissionTree() {
        List<SysPermission> all = this.list(new LambdaQueryWrapper<SysPermission>()
                .orderByAsc(SysPermission::getSort));
        return buildTree(all, 0L);
    }

    private List<Map<String, Object>> buildTree(List<SysPermission> all, Long parentId) {
        List<Map<String, Object>> tree = new ArrayList<>();
        for (SysPermission p : all) {
            if (parentId.equals(p.getParentId())) {
                Map<String, Object> node = new HashMap<>();
                node.put("id", p.getId());
                node.put("name", p.getName());
                node.put("code", p.getCode());
                node.put("type", p.getType());
                node.put("path", p.getPath());
                node.put("component", p.getComponent());
                node.put("icon", p.getIcon());
                node.put("sort", p.getSort());
                node.put("visible", p.getVisible());
                node.put("status", p.getStatus());
                List<Map<String, Object>> children = buildTree(all, p.getId());
                if (!children.isEmpty()) {
                    node.put("children", children);
                }
                tree.add(node);
            }
        }
        return tree;
    }
}
