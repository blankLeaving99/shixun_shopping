package com.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.model.entity.SysConfig;
import com.mall.service.SysConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
}
