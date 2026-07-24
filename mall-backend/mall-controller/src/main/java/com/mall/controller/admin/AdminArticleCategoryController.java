package com.mall.controller.admin;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.ArticleCategory;
import com.mall.service.ArticleCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "文章分类管理")
@RestController
@RequestMapping("/api/admin/article-category")
@RequiredArgsConstructor
public class AdminArticleCategoryController {

    private final ArticleCategoryService articleCategoryService;

    @Operation(summary = "文章分类列表")
    @GetMapping
    public Result<List<ArticleCategory>> list() {
        return Result.success(articleCategoryService.list());
    }

    @Operation(summary = "新增文章分类")
    @OperLog(module = "文章分类管理", operation = "新增文章分类")
    @PostMapping
    public Result<Void> create(@RequestBody ArticleCategory category) {
        articleCategoryService.save(category);
        return Result.success();
    }

    @Operation(summary = "修改文章分类")
    @OperLog(module = "文章分类管理", operation = "修改文章分类")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ArticleCategory category) {
        category.setId(id);
        articleCategoryService.updateById(category);
        return Result.success();
    }

    @Operation(summary = "删除文章分类")
    @OperLog(module = "文章分类管理", operation = "删除文章分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        articleCategoryService.removeById(id);
        return Result.success();
    }
}
