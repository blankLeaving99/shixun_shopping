package com.mall.controller.portal;

import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.common.util.CaptchaUtil;
import com.mall.common.util.JwtUtils;
import com.mall.model.dto.LoginDTO;
import com.mall.model.dto.PasswordUpdateDTO;
import com.mall.model.dto.RegisterDTO;
import com.mall.model.entity.User;
import com.mall.model.vo.LoginVO;
import com.mall.service.SmsService;
import com.mall.service.UserService;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "前台认证接口")
@RestController
@RequestMapping("/api/portal/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final StringRedisTemplate redisTemplate;
    private final SmsService smsService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO loginVO = userService.login(dto);
        return Result.success(loginVO);
    }

    @Operation(summary = "刷新Token")
    @PostMapping("/refresh")
    public Result<LoginVO> refreshToken(@RequestBody Map<String, String> params) {
        String refreshToken = params.get("refreshToken");
        LoginVO loginVO = userService.refreshToken(refreshToken);
        return Result.success(loginVO);
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(Authentication authentication) {
        if (authentication != null) {
            Long userId = (Long) authentication.getPrincipal();
            userService.logout(userId);
        }
        return Result.success();
    }

    @Operation(summary = "获取用户信息")
    @GetMapping("/info")
    public Result<User> getUserInfo(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User user = userService.getUserById(userId);
        user.setPassword(null);
        return Result.success(user);
    }

    @Operation(summary = "获取图形验证码")
    @GetMapping("/captcha")
    public Result<Map<String, String>> captcha(HttpServletRequest request) {
        Object[] captchaData = CaptchaUtil.generateCaptcha();
        String code = (String) captchaData[0];
        String base64 = Base64.getEncoder().encodeToString((byte[]) captchaData[1]);
        String captchaKey = "captcha:" + request.getSession().getId();
        redisTemplate.opsForValue().set(captchaKey, code.toLowerCase(), 5, TimeUnit.MINUTES);
        Map<String, String> data = new HashMap<>();
        data.put("image", "data:image/png;base64," + base64);
        data.put("key", request.getSession().getId());
        return Result.success(data);
    }

    @Operation(summary = "重置密码")
    @PostMapping("/password/reset")
    public Result<Void> resetPassword(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");
        String newPassword = params.get("newPassword");
        if (!smsService.verifyCode(phone, code, "reset")) {
            return Result.error(1003, "验证码错误或已过期");
        }
        User user = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null) {
            return Result.error(1001, "用户不存在");
        }
        user.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        userService.updateById(user);
        return Result.success();
    }

    @Operation(summary = "发送验证码")
    @PostMapping("/sms/send")
    public Result<Void> sendSms(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String type = params.getOrDefault("type", "login");
        if (phone == null || phone.length() != 11) {
            return Result.error(400, "手机号格式不正确");
        }
        smsService.sendSms(phone, null, type);
        return Result.success();
    }

    @Operation(summary = "验证码登录")
    @PostMapping("/login/sms")
    public Result<LoginVO> loginBySms(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");
        if (!smsService.verifyCode(phone, code, "login")) {
            return Result.error(1003, "验证码错误或已过期");
        }
        User user = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setUsername(phone);
            user.setNickname("用户" + phone.substring(7));
            user.setPassword(BCrypt.hashpw("123456", BCrypt.gensalt()));
            user.setStatus(1);
            userService.save(user);
        }
        String accessToken = jwtUtils.generateAccessToken(user.getId(), "USER");
        String refreshToken = jwtUtils.generateRefreshToken(user.getId());
        redisTemplate.opsForValue().set("token:" + user.getId(), accessToken, 2, TimeUnit.HOURS);

        LoginVO vo = new LoginVO();
        vo.setAccessToken(accessToken);
        vo.setRefreshToken(refreshToken);
        vo.setExpiresIn(7200L);
        vo.setUserId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        return Result.success(vo);
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(Authentication auth, @RequestBody PasswordUpdateDTO dto) {
        Long userId = (Long) auth.getPrincipal();
        userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return Result.success();
    }

    @Operation(summary = "获取幂等Token")
    @GetMapping("/idempotent-token")
    public Result<Map<String, String>> getIdempotentToken() {
        String token = IdUtil.fastSimpleUUID();
        redisTemplate.opsForValue().set("idempotent:token:" + token, token, 5, TimeUnit.MINUTES);
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        return Result.success(data);
    }
}
