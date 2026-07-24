package com.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.dao.mapper.SysAdminRoleMapper;
import com.mall.dao.mapper.SysRolePermissionMapper;
import com.mall.model.entity.SysAdminRole;
import com.mall.model.entity.SysPermission;
import com.mall.model.entity.SysRolePermission;
import com.mall.service.SysPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "系统权限")
@RestController
@RequestMapping("/api/admin/sys/permission")
@RequiredArgsConstructor
public class SysPermissionController {

    private final SysPermissionService sysPermissionService;
    private final SysAdminRoleMapper sysAdminRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;

    @Operation(summary = "获取权限树")
    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> tree() {
        return Result.success(sysPermissionService.getPermissionTree());
    }

    @Operation(summary = "新增权限")
    @OperLog(module = "权限管理", operation = "新增权限")
    @PostMapping
    public Result<Void> create(@RequestBody SysPermission permission) {
        sysPermissionService.save(permission);
        return Result.success();
    }

    @Operation(summary = "更新权限")
    @OperLog(module = "权限管理", operation = "修改权限")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysPermission permission) {
        permission.setId(id);
        sysPermissionService.updateById(permission);
        return Result.success();
    }

    @Operation(summary = "删除权限")
    @OperLog(module = "权限管理", operation = "删除权限")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysPermissionService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "获取当前用户按钮权限")
    @GetMapping("/buttons")
    public Result<List<String>> getButtonPermissions(Authentication auth) {
        Long adminId = (Long) auth.getPrincipal();

        List<Long> roleIds = sysAdminRoleMapper.selectList(
                new LambdaQueryWrapper<SysAdminRole>()
                        .eq(SysAdminRole::getAdminId, adminId))
                .stream().map(SysAdminRole::getRoleId).collect(Collectors.toList());

        if (roleIds.isEmpty()) return Result.success(List.of());

        List<Long> permissionIds = sysRolePermissionMapper.selectList(
                new LambdaQueryWrapper<SysRolePermission>()
                        .in(SysRolePermission::getRoleId, roleIds))
                .stream().map(SysRolePermission::getPermissionId).collect(Collectors.toList());

        if (permissionIds.isEmpty()) return Result.success(List.of());

        List<String> buttons = sysPermissionService.listByIds(permissionIds).stream()
                .filter(p -> p.getType() != null && p.getType() == 3)
                .map(SysPermission::getCode)
                .collect(Collectors.toList());

        return Result.success(buttons);
    }
}
