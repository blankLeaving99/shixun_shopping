package com.mall.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.Spu;
import com.mall.model.vo.ProductDetailVO;
import com.mall.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "商品接口")
@RestController
@RequestMapping("/api/portal/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "获取商品列表")
    @GetMapping("/list")
    public Result<PageResult<Spu>> getProductList(
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "brandId", required = false) Long brandId,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        LambdaQueryWrapper<Spu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Spu::getStatus, 2);
        if (categoryId != null) {
            wrapper.eq(Spu::getCategoryId, categoryId);
        }
        if (brandId != null) {
            wrapper.eq(Spu::getBrandId, brandId);
        }
        wrapper.orderByDesc(Spu::getSort);
        Page<Spu> pageResult = productService.page(new Page<>(page, pageSize), wrapper);
        PageResult<Spu> result = new PageResult<>();
        result.setList(pageResult.getRecords());
        result.setTotal(pageResult.getTotal());
        return Result.success(result);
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
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        LambdaQueryWrapper<Spu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Spu::getStatus, 2)
               .like(Spu::getSpuName, keyword)
               .orderByDesc(Spu::getSort);
        Page<Spu> pageResult = productService.page(new Page<>(page, pageSize), wrapper);
        PageResult<Spu> result = new PageResult<>();
        result.setList(pageResult.getRecords());
        result.setTotal(pageResult.getTotal());
        return Result.success(result);
    }

    @Operation(summary = "搜索建议")
    @GetMapping("/suggest")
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
    @GetMapping("/hot")
    public Result<List<Spu>> getHotProducts() {
        LambdaQueryWrapper<Spu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Spu::getStatus, 2)
               .orderByDesc(Spu::getTotalSales)
               .last("LIMIT 10");
        List<Spu> hotProducts = productService.list(wrapper);
        return Result.success(hotProducts);
    }
}
