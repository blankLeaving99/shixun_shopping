package com.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.dao.mapper.SysRolePermissionMapper;
import com.mall.model.entity.SysRole;
import com.mall.model.entity.SysRolePermission;
import com.mall.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "系统角色")
@RestController
@RequestMapping("/api/admin/sys/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;
    private final SysRolePermissionMapper sysRolePermissionMapper;

    @Operation(summary = "分页查询角色列表")
    @GetMapping("/page")
    public Result<PageResult<SysRole>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        Page<SysRole> pageParam = new Page<>(page, pageSize);
        var wrapper = new LambdaQueryWrapper<SysRole>();
        wrapper.like(name != null && !name.isEmpty(), SysRole::getName, name)
                .eq(status != null, SysRole::getStatus, status)
                .orderByDesc(SysRole::getCreateTime);
        Page<SysRole> result = sysRoleService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "创建角色")
    @OperLog(module = "角色管理", operation = "新增角色")
    @PostMapping
    public Result<Void> create(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return Result.success();
    }

    @Operation(summary = "更新角色")
    @OperLog(module = "角色管理", operation = "修改角色")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysRole role) {
        role.setId(id);
        sysRoleService.updateById(role);
        return Result.success();
    }

    @Operation(summary = "删除角色")
    @OperLog(module = "角色管理", operation = "删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysRoleService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "获取角色已分配的权限ID列表")
    @GetMapping("/{roleId}/permissions")
    public Result<List<Long>> getRolePermissions(@PathVariable Long roleId) {
        List<SysRolePermission> list = sysRolePermissionMapper.selectList(
                new LambdaQueryWrapper<SysRolePermission>()
                        .eq(SysRolePermission::getRoleId, roleId));
        List<Long> ids = list.stream().map(SysRolePermission::getPermissionId).collect(Collectors.toList());
        return Result.success(ids);
    }

    @Operation(summary = "分配角色权限")
    @OperLog(module = "角色管理", operation = "分配权限")
    @PutMapping("/{roleId}/permissions")
    public Result<Void> assignPermissions(@PathVariable Long roleId, @RequestBody List<Long> permissionIds) {
        sysRolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, roleId));
        for (Long pid : permissionIds) {
            SysRolePermission rp = new SysRolePermission();
            rp.setRoleId(roleId);
            rp.setPermissionId(pid);
            sysRolePermissionMapper.insert(rp);
        }
        return Result.success();
    }
}
