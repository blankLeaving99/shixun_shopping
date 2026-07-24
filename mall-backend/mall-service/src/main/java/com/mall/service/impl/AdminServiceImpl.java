package com.mall.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.constant.ErrorCode;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.SysAdminMapper;
import com.mall.model.dto.LoginDTO;
import com.mall.model.entity.SysAdmin;
import com.mall.model.entity.SysLoginLog;
import com.mall.model.vo.LoginVO;
import com.mall.common.util.JwtUtils;
import com.mall.service.AdminService;
import com.mall.service.SysLoginLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

import static com.mall.common.constant.RedisKey.TOKEN_PREFIX;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl extends ServiceImpl<SysAdminMapper, SysAdmin> implements AdminService {

    private final JwtUtils jwtUtils;
    private final StringRedisTemplate redisTemplate;
    private final SysLoginLogService loginLogService;
    private final jakarta.servlet.http.HttpServletRequest request;

    @Override
    public LoginVO login(LoginDTO dto) {
        SysAdmin admin = this.getOne(new LambdaQueryWrapper<SysAdmin>()
                .eq(SysAdmin::getUsername, dto.getUsername()));

        if (admin == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "管理员不存在");
        }

        if (admin.getStatus() == 0) {
            throw new BusinessException(ErrorCode.USER_DISABLED, "账号已被禁用");
        }

        String lockKey = "login:lock:admin:" + dto.getUsername();
        String failKey = "login:fail:admin:" + dto.getUsername();

        // 检查账号是否已锁定
        if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
            throw new BusinessException(1004, "账号已锁定，请30分钟后重试");
        }

        if (!BCrypt.checkpw(dto.getPassword(), admin.getPassword())) {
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

        String accessToken = jwtUtils.generateAccessToken(admin.getId(), "ADMIN");
        String refreshToken = jwtUtils.generateRefreshToken(admin.getId());

        redisTemplate.opsForValue().set(
                TOKEN_PREFIX + "admin:" + admin.getId(),
                accessToken,
                8, TimeUnit.HOURS
        );

        LoginVO vo = new LoginVO();
        vo.setAccessToken(accessToken);
        vo.setRefreshToken(refreshToken);
        vo.setExpiresIn(28800L);
        vo.setUserId(admin.getId());
        vo.setNickname(admin.getRealName());
        vo.setAvatar(admin.getAvatar());

        // 记录登录日志
        SysLoginLog log = new SysLoginLog();
        log.setUserId(admin.getId());
        log.setUsername(admin.getUsername());
        log.setLoginType(1); // 1=管理员
        log.setIp(request.getRemoteAddr());
        log.setStatus(1);
        log.setMessage("登录成功");
        loginLogService.save(log);

        return vo;
    }
}
