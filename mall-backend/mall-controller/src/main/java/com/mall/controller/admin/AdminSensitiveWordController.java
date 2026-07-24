package com.mall.controller.admin;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.SensitiveWord;
import com.mall.service.SensitiveWordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "敏感词管理")
@RestController
@RequestMapping("/api/admin/sensitive-word")
@RequiredArgsConstructor
public class AdminSensitiveWordController {

    private final SensitiveWordService sensitiveWordService;

    @Operation(summary = "分页查询敏感词列表")
    @GetMapping("/page")
    public Result<PageResult<SensitiveWord>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(sensitiveWordService.getPage(page, pageSize));
    }

    @Operation(summary = "添加敏感词")
    @OperLog(module = "敏感词管理", operation = "新增敏感词")
    @PostMapping
    public Result<Void> add(@RequestBody SensitiveWord word) {
        sensitiveWordService.addWord(word);
        return Result.success();
    }

    @Operation(summary = "更新敏感词")
    @OperLog(module = "敏感词管理", operation = "修改敏感词")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SensitiveWord word) {
        word.setId(id);
        sensitiveWordService.updateWord(word);
        return Result.success();
    }

    @Operation(summary = "删除敏感词")
    @OperLog(module = "敏感词管理", operation = "删除敏感词")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sensitiveWordService.deleteWord(id);
        return Result.success();
    }
}
