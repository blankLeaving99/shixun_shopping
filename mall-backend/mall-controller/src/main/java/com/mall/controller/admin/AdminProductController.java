package com.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.Spu;
import com.mall.model.vo.ProductDetailVO;
import com.mall.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "商品管理")
@RestController
@RequestMapping("/api/admin/product")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    @Operation(summary = "分页查询商品列表")
    @GetMapping("/page")
    public Result<PageResult<Spu>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String spuName,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Integer status) {
        Page<Spu> pageParam = new Page<>(page, pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Spu>();
        wrapper.like(spuName != null && !spuName.isEmpty(), Spu::getSpuName, spuName)
                .eq(categoryId != null, Spu::getCategoryId, categoryId)
                .eq(brandId != null, Spu::getBrandId, brandId)
                .eq(status != null, Spu::getStatus, status)
                .orderByDesc(Spu::getCreateTime);
        Page<Spu> result = productService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "获取商品详情")
    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(@PathVariable Long id) {
        return Result.success(productService.getProductDetail(id));
    }

    @Operation(summary = "创建商品")
    @OperLog(module = "商品管理", operation = "新增商品")
    @PostMapping
    public Result<Void> create(@RequestBody Spu spu) {
        productService.save(spu);
        return Result.success();
    }

    @Operation(summary = "更新商品")
    @OperLog(module = "商品管理", operation = "修改商品")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Spu spu) {
        spu.setId(id);
        productService.updateById(spu);
        return Result.success();
    }

    @Operation(summary = "删除商品")
    @OperLog(module = "商品管理", operation = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "更新商品状态")
    @OperLog(module = "商品管理", operation = "上下架商品")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Spu spu = new Spu();
        spu.setId(id);
        spu.setStatus(status);
        productService.updateById(spu);
        return Result.success();
    }

    @Operation(summary = "导出商品列表")
    @GetMapping("/export")
    public Result<java.util.List<Spu>> export(
            @RequestParam(required = false) String spuName,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Integer status) {
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Spu>();
        wrapper.like(spuName != null && !spuName.isEmpty(), Spu::getSpuName, spuName)
                .eq(categoryId != null, Spu::getCategoryId, categoryId)
                .eq(brandId != null, Spu::getBrandId, brandId)
                .eq(status != null, Spu::getStatus, status)
                .orderByDesc(Spu::getCreateTime)
                .last("LIMIT 10000");
        return Result.success(productService.list(wrapper));
    }
}
