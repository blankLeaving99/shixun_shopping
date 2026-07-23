package com.mall.common.aspect;

import cn.hutool.json.JSONUtil;
import com.mall.common.annotation.OperLog;
import com.mall.common.util.IpUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private final JdbcTemplate jdbcTemplate;

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperLog operLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        int status = 1;
        String errorMsg = null;

        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            status = 0;
            errorMsg = e.getMessage();
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            saveLog(joinPoint, operLog, result, status, errorMsg, duration);
        }

        return result;
    }

    @Async
    public void saveLog(ProceedingJoinPoint joinPoint, OperLog operLog,
                        Object result, int status, String errorMsg, long duration) {
        try {
            HttpServletRequest request = getCurrentRequest();
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();

            String username = request.getHeader("X-Username");
            String module = operLog.module();
            String operation = operLog.operation();
            String methodStr = joinPoint.getTarget().getClass().getName() + "." + method.getName();
            String params = operLog.saveParams() ? JSONUtil.toJsonStr(joinPoint.getArgs()) : null;
            String resultStr = operLog.saveResult() ? JSONUtil.toJsonStr(result) : null;
            String ip = IpUtils.getClientIp(request);

            String sql = "INSERT INTO sys_operation_log (admin_id, username, module, operation, method, params, result, ip, duration, status, create_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

            jdbcTemplate.update(sql,
                    null,
                    username,
                    module,
                    operation,
                    methodStr,
                    truncate(params, 2000),
                    truncate(resultStr, 2000),
                    ip,
                    duration,
                    status
            );
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }
    }

    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String truncate(String str, int maxLength) {
        if (str == null) return null;
        return str.length() > maxLength ? str.substring(0, maxLength) : str;
    }
}
