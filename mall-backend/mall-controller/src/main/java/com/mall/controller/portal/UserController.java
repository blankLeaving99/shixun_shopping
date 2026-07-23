package com.mall.controller.portal;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.dto.PasswordUpdateDTO;
import com.mall.model.dto.UserInfoUpdateDTO;
import com.mall.model.entity.User;
import com.mall.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户信息接口")
@RestController
@RequestMapping("/api/portal/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "获取用户信息")
    @GetMapping("/info")
    public Result<User> getUserInfo(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User user = userService.getUserById(userId);
        user.setPassword(null);
        return Result.success(user);
    }

    @Operation(summary = "修改用户信息")
    @PutMapping("/info")
    @OperLog(module = "用户管理", operation = "修改个人信息")
    public Result<Void> updateUserInfo(Authentication authentication,
                                       @RequestBody UserInfoUpdateDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        userService.updateUserInfo(userId, dto);
        return Result.success();
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    @OperLog(module = "用户管理", operation = "修改密码")
    public Result<Void> updatePassword(Authentication authentication,
                                       @Valid @RequestBody PasswordUpdateDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return Result.success();
    }
}
