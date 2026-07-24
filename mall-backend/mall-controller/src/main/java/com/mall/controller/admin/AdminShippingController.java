package com.mall.controller.admin;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.ShippingTemplate;
import com.mall.service.ShippingTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "运费模板管理")
@RestController
@RequestMapping("/api/admin/shipping")
@RequiredArgsConstructor
public class AdminShippingController {

    private final ShippingTemplateService shippingService;

    @Operation(summary = "运费模板列表")
    @GetMapping("/page")
    public Result<PageResult<ShippingTemplate>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(shippingService.getPage(page, pageSize));
    }

    @Operation(summary = "新增运费模板")
    @OperLog(module = "运费模板管理", operation = "新增运费模板")
    @PostMapping
    public Result<Void> create(@RequestBody ShippingTemplate template) {
        shippingService.createTemplate(template);
        return Result.success();
    }

    @Operation(summary = "修改运费模板")
    @OperLog(module = "运费模板管理", operation = "修改运费模板")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ShippingTemplate template) {
        template.setId(id);
        shippingService.updateTemplate(template);
        return Result.success();
    }

    @Operation(summary = "删除运费模板")
    @OperLog(module = "运费模板管理", operation = "删除运费模板")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        shippingService.deleteTemplate(id);
        return Result.success();
    }
}
