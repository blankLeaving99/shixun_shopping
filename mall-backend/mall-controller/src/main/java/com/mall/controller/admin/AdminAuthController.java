package com.mall.controller.admin;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.common.util.CaptchaUtil;
import com.mall.common.util.JwtUtils;
import com.mall.model.dto.LoginDTO;
import com.mall.model.entity.SysAdmin;
import com.mall.model.vo.LoginVO;
import com.mall.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Tag(name = "后台认证接口")
@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminService adminService;
    private final JwtUtils jwtUtils;
    private final StringRedisTemplate redisTemplate;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Operation(summary = "管理员登录")
    @OperLog(module = "管理员登录", operation = "管理员登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        if (dto.getCaptcha() != null && !dto.getCaptcha().isEmpty()) {
            String captchaKey = "admin:captcha:" + request.getSession().getId();
            String expectedCode = redisTemplate.opsForValue().get(captchaKey);
            if (expectedCode == null || !expectedCode.equalsIgnoreCase(dto.getCaptcha())) {
                return Result.error(1003, "验证码错误或已过期");
            }
            redisTemplate.delete(captchaKey);
        }
        LoginVO loginVO = adminService.login(dto);
        return Result.success(loginVO);
    }

    @Operation(summary = "获取图形验证码")
    @GetMapping("/captcha")
    public Result<Map<String, String>> captcha(HttpServletRequest request) {
        Object[] captchaData = CaptchaUtil.generateCaptcha();
        String code = (String) captchaData[0];
        String base64 = Base64.getEncoder().encodeToString((byte[]) captchaData[1]);
        String captchaKey = "admin:captcha:" + request.getSession().getId();
        redisTemplate.opsForValue().set(captchaKey, code.toLowerCase(), 5, TimeUnit.MINUTES);
        Map<String, String> data = new HashMap<>();
        data.put("image", "data:image/png;base64," + base64);
        data.put("key", request.getSession().getId());
        return Result.success(data);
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

    @Operation(summary = "管理员退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        try {
            Long userId = jwtUtils.getUserId(token);
            redisTemplate.delete("token:" + userId);
        } catch (Exception ignored) {
        }
        return Result.success();
    }

    @Operation(summary = "管理员修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestHeader("Authorization") String authorization,
                                        @RequestBody java.util.Map<String, String> params) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtils.getUserId(token);
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        if (oldPassword == null || newPassword == null || oldPassword.isEmpty() || newPassword.isEmpty()) {
            return Result.error(400, "旧密码和新密码不能为空");
        }
        SysAdmin admin = adminService.getById(userId);
        if (admin == null) {
            return Result.error(404, "管理员不存在");
        }
        if (!passwordEncoder.matches(oldPassword, admin.getPassword())) {
            return Result.error(400, "旧密码错误");
        }
        admin.setPassword(passwordEncoder.encode(newPassword));
        adminService.updateById(admin);
        return Result.success();
    }
}
