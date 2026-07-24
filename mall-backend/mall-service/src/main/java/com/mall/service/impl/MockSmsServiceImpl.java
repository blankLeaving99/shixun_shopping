package com.mall.service.impl;

import com.mall.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class MockSmsServiceImpl implements SmsService {

    private final StringRedisTemplate redisTemplate;
    private final Random random = new Random();

    public MockSmsServiceImpl(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void sendSms(String phone, String code, String type) {
        if (code == null || code.isEmpty()) {
            code = String.format("%06d", random.nextInt(1000000));
        }
        String key = "sms:" + type + ":" + phone;
        redisTemplate.opsForValue().set(key, code, 5, TimeUnit.MINUTES);
        log.info("[Mock SMS] 发送验证码到 {}: {} (type: {})", phone, code, type);
    }

    @Override
    public boolean verifyCode(String phone, String code, String type) {
        String key = "sms:" + type + ":" + phone;
        String stored = redisTemplate.opsForValue().get(key);
        if (code != null && code.equals(stored)) {
            redisTemplate.delete(key);
            return true;
        }
        return false;
    }
}
