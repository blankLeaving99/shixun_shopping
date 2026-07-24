package com.mall.controller.admin;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.Category;
import com.mall.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "商品分类")
@RestController
@RequestMapping("/api/admin/category")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "获取分类树")
    @GetMapping("/tree")
    public Result<List<Category>> tree() {
        List<Category> all = categoryService.list();
        Map<Long, List<Category>> grouped = all.stream()
                .collect(Collectors.groupingBy(Category::getParentId));
        return Result.success(grouped.getOrDefault(0L, new ArrayList<>()));
    }

    @Operation(summary = "创建分类")
    @OperLog(module = "分类管理", operation = "新增分类")
    @PostMapping
    public Result<Void> create(@RequestBody Category category) {
        categoryService.save(category);
        return Result.success();
    }

    @Operation(summary = "更新分类")
    @OperLog(module = "分类管理", operation = "修改分类")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryService.updateById(category);
        return Result.success();
    }

    @Operation(summary = "删除分类")
    @OperLog(module = "分类管理", operation = "删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.success();
    }
}
