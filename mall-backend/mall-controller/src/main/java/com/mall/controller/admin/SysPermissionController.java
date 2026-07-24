package com.mall.controller.admin;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.SysPermission;
import com.mall.service.SysPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "系统权限")
@RestController
@RequestMapping("/api/admin/sys/permission")
@RequiredArgsConstructor
public class SysPermissionController {

    private final SysPermissionService sysPermissionService;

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
}
