package com.mall.controller.admin;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.dao.mapper.SysAdminRoleMapper;
import com.mall.dao.mapper.SysRoleMapper;
import com.mall.model.entity.SysAdmin;
import com.mall.model.entity.SysAdminRole;
import com.mall.model.entity.SysRole;
import com.mall.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "系统管理员")
@RestController
@RequestMapping("/api/admin/sys/admin")
@RequiredArgsConstructor
public class SysAdminController {

    private final AdminService adminService;
    private final SysAdminRoleMapper sysAdminRoleMapper;
    private final SysRoleMapper sysRoleMapper;

    @Operation(summary = "分页查询管理员列表")
    @GetMapping("/page")
    public Result<PageResult<SysAdmin>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status) {
        Page<SysAdmin> pageParam = new Page<>(page, pageSize);
        var wrapper = new LambdaQueryWrapper<SysAdmin>();
        wrapper.like(username != null && !username.isEmpty(), SysAdmin::getUsername, username)
                .like(phone != null && !phone.isEmpty(), SysAdmin::getPhone, phone)
                .eq(status != null, SysAdmin::getStatus, status)
                .orderByDesc(SysAdmin::getCreateTime);
        Page<SysAdmin> result = adminService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "创建管理员")
    @OperLog(module = "管理员管理", operation = "新增管理员")
    @PostMapping
    public Result<Void> create(@RequestBody SysAdmin admin) {
        admin.setPassword(BCrypt.hashpw(admin.getPassword(), BCrypt.gensalt()));
        adminService.save(admin);
        return Result.success();
    }

    @Operation(summary = "更新管理员")
    @OperLog(module = "管理员管理", operation = "修改管理员")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysAdmin admin) {
        admin.setId(id);
        if (admin.getPassword() != null && !admin.getPassword().isEmpty()) {
            admin.setPassword(BCrypt.hashpw(admin.getPassword(), BCrypt.gensalt()));
        } else {
            admin.setPassword(null);
        }
        adminService.updateById(admin);
        return Result.success();
    }

    @Operation(summary = "删除管理员")
    @OperLog(module = "管理员管理", operation = "删除管理员")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "获取管理员已分配的角色ID列表")
    @GetMapping("/{id}/roles")
    public Result<List<Long>> getAdminRoles(@PathVariable Long id) {
        List<SysAdminRole> list = sysAdminRoleMapper.selectList(
                new LambdaQueryWrapper<SysAdminRole>()
                        .eq(SysAdminRole::getAdminId, id));
        List<Long> roleIds = list.stream().map(SysAdminRole::getRoleId).collect(Collectors.toList());
        return Result.success(roleIds);
    }

    @Operation(summary = "分配管理员角色")
    @OperLog(module = "管理员管理", operation = "分配角色")
    @PutMapping("/{id}/roles")
    public Result<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        sysAdminRoleMapper.delete(new LambdaQueryWrapper<SysAdminRole>()
                .eq(SysAdminRole::getAdminId, id));
        for (Long roleId : roleIds) {
            SysAdminRole ar = new SysAdminRole();
            ar.setAdminId(id);
            ar.setRoleId(roleId);
            sysAdminRoleMapper.insert(ar);
        }
        return Result.success();
    }

    @Operation(summary = "获取所有角色列表(用于分配)")
    @GetMapping("/roles")
    public Result<List<SysRole>> listAllRoles() {
        List<SysRole> roles = sysRoleMapper.selectList(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getStatus, 1)
                        .orderByAsc(SysRole::getId));
        return Result.success(roles);
    }
}
