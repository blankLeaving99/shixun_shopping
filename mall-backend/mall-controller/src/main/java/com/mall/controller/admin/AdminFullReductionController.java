package com.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.FullReduction;
import com.mall.service.FullReductionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "满减管理")
@RestController
@RequestMapping("/api/admin/full-reduction")
@RequiredArgsConstructor
public class AdminFullReductionController {

    private final FullReductionService fullReductionService;

    @Operation(summary = "分页查询满减活动列表")
    @GetMapping("/page")
    public Result<PageResult<FullReduction>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        Page<FullReduction> pageParam = new Page<>(page, pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FullReduction>();
        wrapper.like(name != null && !name.isEmpty(), FullReduction::getName, name)
                .eq(status != null, FullReduction::getStatus, status)
                .orderByDesc(FullReduction::getCreateTime);
        Page<FullReduction> result = fullReductionService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "创建满减活动")
    @OperLog(module = "满减管理", operation = "新增满减活动")
    @PostMapping
    public Result<Void> create(@RequestBody FullReduction fullReduction) {
        fullReductionService.save(fullReduction);
        return Result.success();
    }

    @Operation(summary = "修改满减活动")
    @OperLog(module = "满减管理", operation = "修改满减活动")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody FullReduction fullReduction) {
        fullReduction.setId(id);
        fullReductionService.updateById(fullReduction);
        return Result.success();
    }

    @Operation(summary = "删除满减活动")
    @OperLog(module = "满减管理", operation = "删除满减活动")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        fullReductionService.removeById(id);
        return Result.success();
    }
}
