package com.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.SysDept;
import com.mall.service.SysDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统部门")
@RestController
@RequestMapping("/api/admin/sys/dept")
@RequiredArgsConstructor
public class SysDeptController {

    private final SysDeptService sysDeptService;

    @Operation(summary = "获取部门列表")
    @GetMapping("/list")
    public Result<List<SysDept>> list() {
        List<SysDept> list = sysDeptService.list(new LambdaQueryWrapper<SysDept>()
                .orderByAsc(SysDept::getSort));
        return Result.success(list);
    }

    @Operation(summary = "创建部门")
    @OperLog(module = "部门管理", operation = "新增部门")
    @PostMapping
    public Result<Void> create(@RequestBody SysDept dept) {
        sysDeptService.createDept(dept);
        return Result.success();
    }

    @Operation(summary = "更新部门")
    @OperLog(module = "部门管理", operation = "修改部门")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysDept dept) {
        dept.setId(id);
        sysDeptService.updateDept(dept);
        return Result.success();
    }

    @Operation(summary = "删除部门")
    @OperLog(module = "部门管理", operation = "删除部门")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysDeptService.deleteDept(id);
        return Result.success();
    }
}
