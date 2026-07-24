package com.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.Brand;
import com.mall.model.entity.BrandCategory;
import com.mall.dao.mapper.BrandCategoryMapper;
import com.mall.service.BrandService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "品牌管理")
@RestController
@RequestMapping("/api/admin/brand")
@RequiredArgsConstructor
public class AdminBrandController {

    private final BrandService brandService;
    private final BrandCategoryMapper brandCategoryMapper;

    @Operation(summary = "分页查询品牌列表")
    @GetMapping("/page")
    public Result<PageResult<Brand>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        Page<Brand> pageParam = new Page<>(page, pageSize);
        var wrapper = new LambdaQueryWrapper<Brand>();
        wrapper.like(name != null && !name.isEmpty(), Brand::getName, name)
                .eq(status != null, Brand::getStatus, status)
                .orderByAsc(Brand::getSort);
        Page<Brand> result = brandService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "创建品牌")
    @OperLog(module = "品牌管理", operation = "新增品牌")
    @PostMapping
    public Result<Void> create(@RequestBody Brand brand) {
        brandService.save(brand);
        return Result.success();
    }

    @Operation(summary = "更新品牌")
    @OperLog(module = "品牌管理", operation = "修改品牌")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Brand brand) {
        brand.setId(id);
        brandService.updateById(brand);
        return Result.success();
    }

    @Operation(summary = "删除品牌")
    @OperLog(module = "品牌管理", operation = "删除品牌")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        brandService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "获取品牌关联的分类ID列表")
    @GetMapping("/{id}/categories")
    public Result<List<Long>> getBrandCategories(@PathVariable Long id) {
        List<Long> categoryIds = brandCategoryMapper.selectCategoryIdsByBrandId(id);
        return Result.success(categoryIds);
    }

    @Operation(summary = "保存品牌关联的分类")
    @OperLog(module = "品牌管理", operation = "保存品牌分类关联")
    @PutMapping("/{id}/categories")
    public Result<Void> saveBrandCategories(@PathVariable Long id, @RequestBody List<Long> categoryIds) {
        brandCategoryMapper.delete(new LambdaQueryWrapper<BrandCategory>()
            .eq(BrandCategory::getBrandId, id));
        for (Long categoryId : categoryIds) {
            BrandCategory bc = new BrandCategory();
            bc.setBrandId(id);
            bc.setCategoryId(categoryId);
            brandCategoryMapper.insert(bc);
        }
        return Result.success();
    }
}
