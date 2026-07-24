package com.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.GroupBuy;
import com.mall.service.GroupBuyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "团购管理")
@RestController
@RequestMapping("/api/admin/group-buy")
@RequiredArgsConstructor
public class AdminGroupBuyController {

    private final GroupBuyService groupBuyService;

    @Operation(summary = "分页查询团购活动列表")
    @GetMapping("/page")
    public Result<PageResult<GroupBuy>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        Page<GroupBuy> pageParam = new Page<>(page, pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<GroupBuy>();
        wrapper.like(name != null && !name.isEmpty(), GroupBuy::getName, name)
                .eq(status != null, GroupBuy::getStatus, status)
                .orderByDesc(GroupBuy::getCreateTime);
        Page<GroupBuy> result = groupBuyService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "创建拼团活动")
    @OperLog(module = "拼团管理", operation = "新增拼团活动")
    @PostMapping
    public Result<Void> create(@RequestBody GroupBuy groupBuy) {
        groupBuyService.save(groupBuy);
        return Result.success();
    }

    @Operation(summary = "修改拼团活动")
    @OperLog(module = "拼团管理", operation = "修改拼团活动")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody GroupBuy groupBuy) {
        groupBuy.setId(id);
        groupBuyService.updateById(groupBuy);
        return Result.success();
    }

    @Operation(summary = "删除拼团活动")
    @OperLog(module = "拼团管理", operation = "删除拼团活动")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        groupBuyService.removeById(id);
        return Result.success();
    }
}
