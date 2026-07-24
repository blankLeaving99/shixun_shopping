package com.mall.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.constant.ErrorCode;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.UserMapper;
import com.mall.model.dto.LoginDTO;
import com.mall.model.dto.RegisterDTO;
import com.mall.model.dto.UserInfoUpdateDTO;
import com.mall.model.entity.User;
import com.mall.model.entity.SysLoginLog;
import com.mall.model.vo.LoginVO;
import com.mall.service.SmsService;
import com.mall.service.SysLoginLogService;
import com.mall.service.UserService;
import com.mall.common.util.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

import static com.mall.common.constant.RedisKey.TOKEN_PREFIX;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtils jwtUtils;
    private final StringRedisTemplate redisTemplate;
    private final SmsService smsService;
    private final SysLoginLogService loginLogService;
    private final HttpServletRequest request;

    @Override
    public LoginVO login(LoginDTO dto) {
        // 根据用户名或手机号查找用户
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null) {
            user = this.getOne(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, dto.getUsername()));
        }

        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.USER_DISABLED, "账号已被禁用");
        }

        String lockKey = "login:lock:" + dto.getUsername();
        String failKey = "login:fail:" + dto.getUsername();

        // 检查账号是否已锁定
        if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
            throw new BusinessException(1004, "账号已锁定，请30分钟后重试");
        }

        // 校验密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            // 密码错误，递增失败次数
            Long failCount = redisTemplate.opsForValue().increment(failKey);
            redisTemplate.expire(failKey, 30, TimeUnit.MINUTES);

            if (failCount != null && failCount >= 5) {
                // 连续错误5次，锁定账号30分钟
                redisTemplate.opsForValue().set(lockKey, "1", 30, TimeUnit.MINUTES);
                redisTemplate.delete(failKey);
                throw new BusinessException(1004, "连续错误5次，账号已锁定30分钟");
            }
            throw new BusinessException(ErrorCode.PASSWORD_ERROR,
                    "密码错误，还剩" + (5 - failCount) + "次机会");
        }

        // 密码正确，清除失败计数和锁定
        redisTemplate.delete(failKey);
        redisTemplate.delete(lockKey);

        // 生成Token
        String accessToken = jwtUtils.generateAccessToken(user.getId(), "USER");
        String refreshToken = jwtUtils.generateRefreshToken(user.getId());

        // 存入Redis
        redisTemplate.opsForValue().set(
                TOKEN_PREFIX + user.getId(),
                accessToken,
                2, TimeUnit.HOURS
        );

        // 构建返回结果
        LoginVO vo = new LoginVO();
        vo.setAccessToken(accessToken);
        vo.setRefreshToken(refreshToken);
        vo.setExpiresIn(7200L);
        vo.setUserId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());

        // 检查密码是否超过90天未修改
        boolean forceChange = false;
        if (user.getPasswordUpdateTime() == null) {
            forceChange = true;
        } else if (java.time.Duration.between(user.getPasswordUpdateTime(), java.time.LocalDateTime.now()).toDays() > 90) {
            forceChange = true;
        }
        vo.setForceChangePassword(forceChange);

        // 记录登录日志
        SysLoginLog log = new SysLoginLog();
        log.setUserId(user.getId());
        log.setUsername(user.getUsername());
        log.setLoginType(0); // 0=用户
        log.setIp(request.getRemoteAddr());
        log.setStatus(1);
        log.setMessage("登录成功");
        loginLogService.save(log);

        return vo;
    }

    @Override
    public LoginVO refreshToken(String refreshToken) {
        try {
            Long userId = jwtUtils.getUserId(refreshToken);
            String type = jwtUtils.getRole(refreshToken);

            String redisKey = TOKEN_PREFIX + userId;
            String storedToken = redisTemplate.opsForValue().get(redisKey);

            String newAccessToken = jwtUtils.generateAccessToken(userId, "USER");
            String newRefreshToken = jwtUtils.generateRefreshToken(userId);

            redisTemplate.opsForValue().set(redisKey, newAccessToken, 2, TimeUnit.HOURS);

            User user = this.getById(userId);
            LoginVO vo = new LoginVO();
            vo.setAccessToken(newAccessToken);
            vo.setRefreshToken(newRefreshToken);
            vo.setExpiresIn(7200L);
            vo.setUserId(userId);
            vo.setNickname(user != null ? user.getNickname() : null);
            vo.setAvatar(user != null ? user.getAvatar() : null);
            return vo;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Token无效或已过期");
        }
    }

    @Override
    public void logout(Long userId) {
        redisTemplate.delete(TOKEN_PREFIX + userId);
    }

    @Override
    public void register(RegisterDTO dto) {
        // 校验短信验证码
        if (dto.getCode() == null || dto.getCode().isEmpty()) {
            throw new BusinessException(1003, "验证码不能为空");
        }
        if (!smsService.verifyCode(dto.getPhone(), dto.getCode(), "register")) {
            throw new BusinessException(1003, "验证码错误或已过期");
        }

        // 检查用户名是否已存在
        Long count = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getPhone()));
        if (count > 0) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS, "用户名已存在");
        }

        // 检查手机号是否已注册
        count = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, dto.getPhone()));
        if (count > 0) {
            throw new BusinessException(ErrorCode.PHONE_EXISTS, "手机号已注册");
        }

        // 创建用户
        User user = new User();
        user.setUsername(dto.getPhone());
        user.setPhone(dto.getPhone());
        user.setPassword(BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt()));
        String phone = dto.getPhone();
        user.setNickname("用户" + phone.substring(Math.max(0, phone.length() - 4)));
        user.setStatus(1);
        user.setLevel(1);
        user.setPoints(0);
        this.save(user);
    }

    @Override
    public User getUserById(Long id) {
        return this.getById(id);
    }

    @Override
    public void updateUserInfo(Long userId, UserInfoUpdateDTO dto) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        User update = new User();
        update.setId(userId);
        if (dto.getNickname() != null) update.setNickname(dto.getNickname());
        if (dto.getAvatar() != null) update.setAvatar(dto.getAvatar());
        if (dto.getGender() != null) update.setGender(dto.getGender());
        if (dto.getBirthday() != null) update.setBirthday(dto.getBirthday());
        if (dto.getEmail() != null) update.setEmail(dto.getEmail());

        this.updateById(update);
    }

    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        // 校验旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR, "旧密码错误");
        }

        // 更新新密码
        User update = new User();
        update.setId(userId);
        update.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        update.setPasswordUpdateTime(java.time.LocalDateTime.now());
        this.updateById(update);

        // 清除Token，强制重新登录
        redisTemplate.delete(TOKEN_PREFIX + userId);
    }
}
