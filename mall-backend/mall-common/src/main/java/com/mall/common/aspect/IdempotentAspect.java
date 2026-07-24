package com.mall.common.aspect;

import com.mall.common.annotation.Idempotent;
import com.mall.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.TimeUnit;

/**
 * 幂等切面 - 校验幂等Token防止重复提交
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class IdempotentAspect {

    private final StringRedisTemplate redisTemplate;

    private static final String IDEMPOTENT_PREFIX = "idempotent:token:";

    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BusinessException("请求上下文异常");
        }

        HttpServletRequest request = attributes.getRequest();
        String token = request.getHeader("Idempotent-Token");
        if (token == null || token.isEmpty()) {
            throw new BusinessException(400, "缺少幂等Token");
        }

        // 校验Token并删除（一次性使用）
        String key = IDEMPOTENT_PREFIX + token;
        String stored = redisTemplate.opsForValue().get(key);
        if (stored == null) {
            throw new BusinessException(429, "Token已过期或无效");
        }
        redisTemplate.delete(key);

        return joinPoint.proceed();
    }
}
