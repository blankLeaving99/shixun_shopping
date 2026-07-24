package com.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.Sku;
import com.mall.dao.mapper.SkuMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "SKU管理")
@RestController
@RequestMapping("/api/admin/sku")
@RequiredArgsConstructor
public class AdminSkuController {

    private final SkuMapper skuMapper;

    @Operation(summary = "分页查询SKU列表")
    @GetMapping("/page")
    public Result<PageResult<Sku>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long spuId,
            @RequestParam(required = false) String skuName,
            @RequestParam(required = false) Integer status) {
        Page<Sku> pageParam = new Page<>(page, pageSize);
        var wrapper = new LambdaQueryWrapper<Sku>();
        wrapper.eq(spuId != null, Sku::getSpuId, spuId)
                .like(skuName != null && !skuName.isEmpty(), Sku::getSkuName, skuName)
                .eq(status != null, Sku::getStatus, status)
                .orderByDesc(Sku::getCreateTime);
        Page<Sku> result = skuMapper.selectPage(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "获取SKU详情")
    @GetMapping("/{id}")
    public Result<Sku> detail(@PathVariable Long id) {
        return Result.success(skuMapper.selectById(id));
    }

    @Operation(summary = "创建SKU")
    @OperLog(module = "SKU管理", operation = "新增SKU")
    @PostMapping
    public Result<Void> create(@RequestBody Sku sku) {
        skuMapper.insert(sku);
        return Result.success();
    }

    @Operation(summary = "更新SKU")
    @OperLog(module = "SKU管理", operation = "修改SKU")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Sku sku) {
        sku.setId(id);
        skuMapper.updateById(sku);
        return Result.success();
    }

    @Operation(summary = "删除SKU")
    @OperLog(module = "SKU管理", operation = "删除SKU")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        skuMapper.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "更新SKU状态")
    @OperLog(module = "SKU管理", operation = "上下架SKU")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Sku sku = new Sku();
        sku.setId(id);
        sku.setStatus(status);
        skuMapper.updateById(sku);
        return Result.success();
    }

    @Operation(summary = "调整SKU库存")
    @OperLog(module = "SKU管理", operation = "调整库存")
    @PutMapping("/{id}/stock")
    public Result<Void> adjustStock(@PathVariable Long id, @RequestParam Integer stock) {
        Sku sku = skuMapper.selectById(id);
        if (sku == null) return Result.error(404, "SKU不存在");
        sku.setStock(stock);
        skuMapper.updateById(sku);
        return Result.success();
    }
}
