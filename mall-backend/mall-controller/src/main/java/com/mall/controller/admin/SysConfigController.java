package com.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.SysConfig;
import com.mall.service.SysConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "系统配置")
@RestController
@RequestMapping("/api/admin/sys/config")
@RequiredArgsConstructor
public class SysConfigController {

    private final SysConfigService sysConfigService;

    @Operation(summary = "获取配置列表")
    @GetMapping("/list")
    public Result<List<SysConfig>> list() {
        List<SysConfig> list = sysConfigService.list(new LambdaQueryWrapper<SysConfig>()
                .orderByDesc(SysConfig::getCreateTime));
        return Result.success(list);
    }

    @Operation(summary = "更新配置值")
    @OperLog(module = "系统配置", operation = "修改配置")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysConfig config) {
        config.setId(id);
        sysConfigService.updateById(config);
        return Result.success();
    }

    @Operation(summary = "批量更新配置值")
    @OperLog(module = "系统配置", operation = "批量修改配置")
    @PutMapping("/batch")
    public Result<Void> batchUpdate(@RequestBody List<SysConfig> configs) {
        sysConfigService.updateBatchById(configs);
        return Result.success();
    }
}
