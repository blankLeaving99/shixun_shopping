package com.mall.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.model.entity.Brand;
import com.mall.service.BrandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "品牌接口")
@RestController
@RequestMapping("/api/portal/brand")
@RequiredArgsConstructor
public class BrandController {

    private final BrandService brandService;

    @Operation(summary = "品牌列表")
    @GetMapping("/list")
    public Result<List<Brand>> list(@RequestParam(required = false) Long categoryId) {
        LambdaQueryWrapper<Brand> wrapper = new LambdaQueryWrapper<Brand>()
                .eq(Brand::getStatus, 1)
                .orderByAsc(Brand::getSort);
        return Result.success(brandService.list(wrapper));
    }

    @Operation(summary = "品牌详情")
    @GetMapping("/{id}")
    public Result<Brand> detail(@PathVariable Long id) {
        return Result.success(brandService.getById(id));
    }
}
