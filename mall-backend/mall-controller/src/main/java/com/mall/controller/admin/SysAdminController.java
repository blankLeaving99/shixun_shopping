package com.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.SysAdmin;
import com.mall.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "系统管理员")
@RestController
@RequestMapping("/api/admin/sys/admin")
@RequiredArgsConstructor
public class SysAdminController {

    private final AdminService adminService;

    @Operation(summary = "分页查询管理员列表")
    @GetMapping("/page")
    public Result<PageResult<SysAdmin>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status) {
        Page<SysAdmin> pageParam = new Page<>(page, pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysAdmin>();
        wrapper.like(username != null && !username.isEmpty(), SysAdmin::getUsername, username)
                .like(phone != null && !phone.isEmpty(), SysAdmin::getPhone, phone)
                .eq(status != null, SysAdmin::getStatus, status)
                .orderByDesc(SysAdmin::getCreateTime);
        Page<SysAdmin> result = adminService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "创建管理员")
    @PostMapping
    public Result<Void> create(@RequestBody SysAdmin admin) {
        adminService.save(admin);
        return Result.success();
    }

    @Operation(summary = "更新管理员")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysAdmin admin) {
        admin.setId(id);
        adminService.updateById(admin);
        return Result.success();
    }

    @Operation(summary = "删除管理员")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminService.removeById(id);
        return Result.success();
    }
}
