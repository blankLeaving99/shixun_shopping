package com.mall.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.constant.ErrorCode;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.SysAdminMapper;
import com.mall.model.dto.LoginDTO;
import com.mall.model.entity.SysAdmin;
import com.mall.model.vo.LoginVO;
import com.mall.common.util.JwtUtils;
import com.mall.service.AdminService;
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

        if (!BCrypt.checkpw(dto.getPassword(), admin.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR, "密码错误");
        }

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
        return vo;
    }
}
