package com.mall.controller.admin;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.common.util.JwtUtils;
import com.mall.model.dto.LoginDTO;
import com.mall.model.entity.SysAdmin;
import com.mall.model.vo.LoginVO;
import com.mall.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "后台认证接口")
@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminService adminService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "管理员登录")
    @OperLog(module = "管理员登录", operation = "管理员登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO loginVO = adminService.login(dto);
        return Result.success(loginVO);
    }

    @Operation(summary = "获取当前登录管理员信息")
    @GetMapping("/info")
    public Result<SysAdmin> getInfo(@RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserId(token);
        SysAdmin admin = adminService.getById(userId);
        if (admin != null) {
            admin.setPassword(null);
        }
        return Result.success(admin);
    }
}
