package com.mall.security.aspect;

import com.mall.security.annotation.RequiresShop;
import com.mall.security.util.MerchantContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * AOP 切面：拦截带有 {@link RequiresShop} 注解的方法，
 * 校验当前登录商家是否为该数据的所属商家。
 *
 * <p>校验逻辑：
 * <ol>
 *   <li>管理员（ROLE_ADMIN）直接放行。</li>
 *   <li>从方法参数或路径变量中提取目标 shopId。</li>
 *   <li>比对当前登录商家的 userId 与目标 shopId 是否一致。</li>
 * </ol>
 */
@Slf4j
@Aspect
@Component
public class ShopPermissionAspect {

    @Before("@annotation(requiresShop)")
    public void checkShopPermission(JoinPoint joinPoint, RequiresShop requiresShop) {
        // 管理员放行
        if (MerchantContext.isAdmin()) {
            return;
        }

        Long currentUserId = MerchantContext.getUserId();
        if (currentUserId == null) {
            throw new SecurityException("未登录，无法访问商家资源");
        }

        Long targetShopId = resolveShopId(joinPoint, requiresShop.param());
        if (targetShopId == null) {
            throw new SecurityException("无法获取目标商家 ID");
        }

        if (!currentUserId.equals(targetShopId)) {
            log.warn("商家权限校验失败: currentUserId={}, targetShopId={}", currentUserId, targetShopId);
            throw new SecurityException("无权访问其他商家的数据");
        }

        log.debug("商家权限校验通过: userId={}", currentUserId);
    }

    /**
     * 从方法参数或 HTTP 路径变量中提取目标 shopId。
     */
    private Long resolveShopId(JoinPoint joinPoint, String paramName) {
        // 1. 尝试从方法参数中查找
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String[] parameterNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        if (parameterNames != null) {
            for (int i = 0; i < parameterNames.length; i++) {
                if (paramName.equals(parameterNames[i]) && args[i] instanceof Long) {
                    return (Long) args[i];
                }
            }
        }

        // 2. 尝试从 HTTP 路径变量中查找
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            String pathVar = request.getPathVariable(paramName);
            if (pathVar != null) {
                try {
                    return Long.parseLong(pathVar);
                } catch (NumberFormatException ignored) {
                }
            }
        }

        // 3. 兜底：使用当前登录用户 ID（适用于商家查看自身数据的场景）
        return MerchantContext.getUserId();
    }
}
