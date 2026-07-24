package com.mall.controller.admin;

import com.mall.common.result.Result;
import com.mall.model.entity.ShippingTemplate;
import com.mall.model.entity.ShippingRegion;
import com.mall.dao.mapper.ShippingRegionMapper;
import com.mall.service.ShippingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "运费管理")
@RestController
@RequestMapping("/api/admin/shipping")
@RequiredArgsConstructor
public class ShippingController {

    private final ShippingService shippingService;
    private final ShippingRegionMapper shippingRegionMapper;

    @Operation(summary = "获取运费模板列表")
    @GetMapping("/template/list")
    public Result<List<ShippingTemplate>> templateList() {
        return Result.success(shippingService.getAllTemplates());
    }

    @Operation(summary = "获取运费模板详情")
    @GetMapping("/template/{id}")
    public Result<ShippingTemplate> templateDetail(@PathVariable Long id) {
        return Result.success(shippingService.getTemplateDetail(id));
    }

    @Operation(summary = "保存运费模板")
    @PostMapping("/template/save")
    public Result<Void> saveTemplate(@RequestBody ShippingTemplate template) {
        shippingService.saveOrUpdate(template);
        return Result.success();
    }

    @Operation(summary = "删除运费模板")
    @DeleteMapping("/template/{id}")
    public Result<Void> deleteTemplate(@PathVariable Long id) {
        shippingService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "获取模板地区配置")
    @GetMapping("/template/{id}/regions")
    public Result<List<ShippingRegion>> templateRegions(@PathVariable Long id) {
        return Result.success(shippingService.getTemplateRegions(id));
    }

    @Operation(summary = "保存模板地区配置")
    @PostMapping("/template/{id}/regions/save")
    public Result<Void> saveTemplateRegions(@PathVariable Long id,
                                             @RequestBody List<ShippingRegion> regions) {
        // 先删除旧配置
        shippingRegionMapper.delete(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ShippingRegion>()
                .eq(ShippingRegion::getTemplateId, id));
        // 插入新配置
        for (ShippingRegion region : regions) {
            region.setId(null);
            region.setTemplateId(id);
            shippingRegionMapper.insert(region);
        }
        return Result.success();
    }
}
