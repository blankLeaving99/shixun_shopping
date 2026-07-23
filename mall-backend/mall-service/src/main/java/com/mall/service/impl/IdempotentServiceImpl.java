package com.mall.service.impl;

import cn.hutool.core.util.IdUtil;
import com.mall.service.IdempotentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class IdempotentServiceImpl implements IdempotentService {

    private final StringRedisTemplate redisTemplate;

    private static final String IDEMPOTENT_PREFIX = "idempotent:";

    @Override
    public String getToken(String businessKey) {
        String token = IdUtil.fastSimpleUUID();
        redisTemplate.opsForValue().set(
                IDEMPOTENT_PREFIX + businessKey,
                token,
                30, TimeUnit.MINUTES
        );
        return token;
    }

    @Override
    public boolean checkToken(String businessKey, String token) {
        String key = IDEMPOTENT_PREFIX + businessKey;
        String storedToken = redisTemplate.opsForValue().get(key);

        if (token.equals(storedToken)) {
            redisTemplate.delete(key);
            return true;
        }
        return false;
    }
}
