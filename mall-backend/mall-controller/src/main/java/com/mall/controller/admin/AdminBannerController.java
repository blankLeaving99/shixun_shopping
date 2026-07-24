package com.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.Banner;
import com.mall.service.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "轮播图管理")
@RestController
@RequestMapping("/api/admin/banner")
@RequiredArgsConstructor
public class AdminBannerController {

    private final BannerService bannerService;

    @Operation(summary = "分页查询轮播图列表")
    @GetMapping("/page")
    public Result<PageResult<Banner>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {
        Page<Banner> pageParam = new Page<>(page, pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Banner>();
        wrapper.like(title != null && !title.isEmpty(), Banner::getTitle, title)
                .eq(status != null, Banner::getStatus, status)
                .orderByAsc(Banner::getSort);
        Page<Banner> result = bannerService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "创建轮播图")
    @OperLog(module = "轮播图管理", operation = "新增轮播图")
    @PostMapping
    public Result<Void> create(@RequestBody Banner banner) {
        bannerService.save(banner);
        return Result.success();
    }

    @Operation(summary = "更新轮播图")
    @OperLog(module = "轮播图管理", operation = "修改轮播图")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Banner banner) {
        banner.setId(id);
        bannerService.updateById(banner);
        return Result.success();
    }

    @Operation(summary = "删除轮播图")
    @OperLog(module = "轮播图管理", operation = "删除轮播图")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bannerService.removeById(id);
        return Result.success();
    }
}
