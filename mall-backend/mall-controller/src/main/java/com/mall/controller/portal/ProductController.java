package com.mall.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.Category;
import com.mall.model.entity.Review;
import com.mall.model.entity.Spu;
import com.mall.model.vo.ProductDetailVO;
import com.mall.service.CategoryService;
import com.mall.service.ProductService;
import com.mall.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "商品接口")
@RestController
@RequestMapping("/api/portal/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;

    @Operation(summary = "获取商品列表")
    @GetMapping("/list")
    public Result<PageResult<Spu>> getProductList(
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "brandId", required = false) Long brandId,
            @RequestParam(value = "sort", required = false) String sort,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        LambdaQueryWrapper<Spu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Spu::getStatus, 2);
        if (categoryId != null) {
            // 获取所有子分类ID
            List<Long> categoryIds = getAllChildCategoryIds(categoryId);
            categoryIds.add(categoryId);
            wrapper.in(Spu::getCategoryId, categoryIds);
        }
        if (brandId != null) {
            wrapper.eq(Spu::getBrandId, brandId);
        }

        // 排序
        if ("price_asc".equals(sort)) {
            wrapper.orderByAsc(Spu::getPriceMin);
        } else if ("price_desc".equals(sort)) {
            wrapper.orderByDesc(Spu::getPriceMax);
        } else if ("sales_desc".equals(sort)) {
            wrapper.orderByDesc(Spu::getTotalSales);
        } else if ("new_desc".equals(sort)) {
            wrapper.orderByDesc(Spu::getCreateTime);
        } else {
            wrapper.orderByDesc(Spu::getSort);
        }

        Page<Spu> pageResult = productService.page(new Page<>(page, pageSize), wrapper);
        PageResult<Spu> result = new PageResult<>();
        result.setList(pageResult.getRecords());
        result.setTotal(pageResult.getTotal());
        return Result.success(result);
    }

    private List<Long> getAllChildCategoryIds(Long parentId) {
        List<Long> childIds = new ArrayList<>();
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getParentId, parentId);
        List<Category> children = categoryService.list(wrapper);
        for (Category child : children) {
            childIds.add(child.getId());
            childIds.addAll(getAllChildCategoryIds(child.getId()));
        }
        return childIds;
    }

    @Operation(summary = "获取商品详情")
    @GetMapping("/{id}")
    public Result<ProductDetailVO> getProductDetail(@PathVariable Long id) {
        ProductDetailVO detail = productService.getProductDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "搜索商品")
    @GetMapping("/search")
    public Result<PageResult<Spu>> searchProduct(
            @RequestParam(value = "keyword") String keyword,
            @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(value = "brandIds", required = false) List<Long> brandIds,
            @RequestParam(value = "sort", required = false) String sort,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        LambdaQueryWrapper<Spu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Spu::getStatus, 2)
               .like(Spu::getSpuName, keyword);

        if (minPrice != null) {
            wrapper.ge(Spu::getPriceMin, minPrice);
        }
        if (maxPrice != null) {
            wrapper.le(Spu::getPriceMax, maxPrice);
        }
        if (brandIds != null && !brandIds.isEmpty()) {
            wrapper.in(Spu::getBrandId, brandIds);
        }

        // 排序
        if ("price_asc".equals(sort)) {
            wrapper.orderByAsc(Spu::getPriceMin);
        } else if ("price_desc".equals(sort)) {
            wrapper.orderByDesc(Spu::getPriceMax);
        } else if ("sales_desc".equals(sort)) {
            wrapper.orderByDesc(Spu::getTotalSales);
        } else {
            wrapper.orderByDesc(Spu::getSort);
        }

        Page<Spu> pageResult = productService.page(new Page<>(page, pageSize), wrapper);
        PageResult<Spu> result = new PageResult<>();
        result.setList(pageResult.getRecords());
        result.setTotal(pageResult.getTotal());
        return Result.success(result);
    }

    @Operation(summary = "搜索建议")
    @GetMapping("/search/suggest")
    public Result<List<String>> searchSuggest(@RequestParam(value = "keyword") String keyword) {
        LambdaQueryWrapper<Spu> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Spu::getSpuName, keyword)
               .select(Spu::getSpuName)
               .last("LIMIT 10");
        List<String> suggestions = productService.list(wrapper).stream()
                .map(Spu::getSpuName)
                .collect(Collectors.toList());
        return Result.success(suggestions);
    }

    @Operation(summary = "热门搜索")
    @GetMapping("/search/hot")
    public Result<List<Spu>> getHotProducts() {
        LambdaQueryWrapper<Spu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Spu::getStatus, 2)
               .orderByDesc(Spu::getTotalSales)
               .last("LIMIT 10");
        List<Spu> hotProducts = productService.list(wrapper);
        return Result.success(hotProducts);
    }

    @Operation(summary = "商品评价")
    @GetMapping("/{id}/reviews")
    public Result<Map<String, Object>> productReviews(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer rating) {
        Page<Review> reviewPage = reviewService.getProductReviews(id, rating, page, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("list", reviewPage.getRecords());
        result.put("total", reviewPage.getTotal());
        result.put("stats", reviewService.getReviewStats(id));
        return Result.success(result);
    }

    @Operation(summary = "获取商品推荐")
    @GetMapping("/{id}/recommend")
    public Result<List<Spu>> recommend(@PathVariable Long id) {
        Spu spu = productService.getById(id);
        if (spu == null) {
            return Result.success(List.of());
        }
        LambdaQueryWrapper<Spu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Spu::getStatus, 2)
               .eq(Spu::getCategoryId, spu.getCategoryId())
               .ne(Spu::getId, id)
               .orderByDesc(Spu::getTotalSales)
               .last("LIMIT 10");
        List<Spu> recommend = productService.list(wrapper);
        return Result.success(recommend);
    }
}
