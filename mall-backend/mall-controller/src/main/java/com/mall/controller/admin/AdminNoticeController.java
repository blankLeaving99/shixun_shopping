package com.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.Notice;
import com.mall.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "公告管理")
@RestController
@RequestMapping("/api/admin/notice")
@RequiredArgsConstructor
public class AdminNoticeController {

    private final NoticeService noticeService;

    @Operation(summary = "分页查询公告列表")
    @GetMapping("/page")
    public Result<PageResult<Notice>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        Page<Notice> pageParam = new Page<>(page, pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Notice>();
        wrapper.like(title != null && !title.isEmpty(), Notice::getTitle, title)
                .eq(type != null, Notice::getType, type)
                .eq(status != null, Notice::getStatus, status)
                .orderByDesc(Notice::getCreateTime);
        Page<Notice> result = noticeService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "创建公告")
    @OperLog(module = "公告管理", operation = "新增公告")
    @PostMapping
    public Result<Void> create(@RequestBody Notice notice) {
        noticeService.save(notice);
        return Result.success();
    }

    @Operation(summary = "更新公告")
    @OperLog(module = "公告管理", operation = "修改公告")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Notice notice) {
        notice.setId(id);
        noticeService.updateById(notice);
        return Result.success();
    }

    @Operation(summary = "删除公告")
    @OperLog(module = "公告管理", operation = "删除公告")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.removeById(id);
        return Result.success();
    }
}
