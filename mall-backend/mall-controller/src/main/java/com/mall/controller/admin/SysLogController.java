package com.mall.controller.admin;

import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.SysOperationLog;
import com.mall.service.SysLogService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "操作日志")
@RestController
@RequestMapping("/api/admin/sys/log")
@RequiredArgsConstructor
public class SysLogController {

    private final SysLogService sysLogService;

    @Operation(summary = "分页查询操作日志")
    @GetMapping("/page")
    public Result<PageResult<SysOperationLog>> page(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "username", required = false) String username,
            @RequestParam(value = "module", required = false) String module) {
        Page<SysOperationLog> result = sysLogService.getPage(page, pageSize, username, module);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }
}
