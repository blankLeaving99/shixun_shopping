package com.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.Agreement;
import com.mall.service.AgreementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "协议管理")
@RestController
@RequestMapping("/api/admin/agreement")
@RequiredArgsConstructor
public class AdminAgreementController {

    private final AgreementService agreementService;

    @Operation(summary = "分页查询协议列表")
    @GetMapping("/page")
    public Result<PageResult<Agreement>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        Page<Agreement> pageParam = new Page<>(page, pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Agreement>();
        wrapper.eq(type != null, Agreement::getType, type)
                .eq(status != null, Agreement::getStatus, status)
                .orderByDesc(Agreement::getCreateTime);
        Page<Agreement> result = agreementService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "创建协议")
    @OperLog(module = "协议管理", operation = "新增协议")
    @PostMapping
    public Result<Void> create(@RequestBody Agreement agreement) {
        agreementService.save(agreement);
        return Result.success();
    }

    @Operation(summary = "更新协议")
    @OperLog(module = "协议管理", operation = "修改协议")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Agreement agreement) {
        agreement.setId(id);
        agreementService.updateById(agreement);
        return Result.success();
    }

    @Operation(summary = "删除协议")
    @OperLog(module = "协议管理", operation = "删除协议")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        agreementService.removeById(id);
        return Result.success();
    }
}
