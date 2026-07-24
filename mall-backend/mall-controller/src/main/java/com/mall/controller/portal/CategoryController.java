package com.mall.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.model.entity.Category;
import com.mall.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "分类接口")
@RestController
@RequestMapping("/api/portal/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "获取分类树")
    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> getCategoryTree() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1).orderByAsc(Category::getSort);
        List<Category> allCategories = categoryService.list(wrapper);

        // 构建树形结构
        Map<Long, List<Category>> parentMap = allCategories.stream()
                .collect(Collectors.groupingBy(Category::getParentId));

        List<Map<String, Object>> tree = buildTree(parentMap, 0L);
        return Result.success(tree);
    }

    @Operation(summary = "获取分类详情")
    @GetMapping("/{id}")
    public Result<Category> getCategoryDetail(@PathVariable Long id) {
        return Result.success(categoryService.getById(id));
    }

    private List<Map<String, Object>> buildTree(Map<Long, List<Category>> parentMap, Long parentId) {
        List<Category> children = parentMap.getOrDefault(parentId, new ArrayList<>());
        return children.stream().map(category -> {
            Map<String, Object> node = new java.util.HashMap<>();
            node.put("id", category.getId());
            node.put("name", category.getName());
            node.put("icon", category.getIcon());
            node.put("level", category.getLevel());
            List<Map<String, Object>> childNodes = buildTree(parentMap, category.getId());
            if (!childNodes.isEmpty()) {
                node.put("children", childNodes);
            }
            return node;
        }).collect(Collectors.toList());
    }
}
