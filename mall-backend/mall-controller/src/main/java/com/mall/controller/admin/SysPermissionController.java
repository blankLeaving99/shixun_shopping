package com.mall.controller.admin;

import com.mall.common.result.Result;
import com.mall.model.entity.SysPermission;
import com.mall.service.SysPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统权限")
@RestController
@RequestMapping("/api/admin/sys/permission")
@RequiredArgsConstructor
public class SysPermissionController {

    private final SysPermissionService sysPermissionService;

    @Operation(summary = "获取权限树")
    @GetMapping("/tree")
    public Result<List<SysPermission>> tree() {
        return Result.success(sysPermissionService.getPermissionTree());
    }
}
