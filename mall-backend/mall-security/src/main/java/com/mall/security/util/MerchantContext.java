package com.mall.security.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 商家上下文工具类。
 * 从 Spring Security 的 SecurityContext 中提取当前登录商家信息。
 *
 * <p>JWT Filter 会将 userId 存入 Authentication.principal（Long），
 * role 存入 Authorities（ROLE_MERCHANT / ROLE_ADMIN）。
 * 本工具类在此基础上提供便捷方法。
 */
public final class MerchantContext {

    private MerchantContext() {
    }

    /**
     * 获取当前登录用户的 userId（principal）。
     *
     * @return userId，未登录时返回 null
     */
    public static Long getUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Long)) {
            return null;
        }
        return (Long) auth.getPrincipal();
    }

    /**
     * 判断当前用户是否拥有指定角色。
     */
    public static boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(g -> g.getAuthority().equals(role));
    }

    /**
     * 判断当前用户是否为商家（ROLE_MERCHANT）。
     */
    public static boolean isMerchant() {
        return hasRole("ROLE_MERCHANT");
    }

    /**
     * 判断当前用户是否为管理员（ROLE_ADMIN）。
     */
    public static boolean isAdmin() {
        return hasRole("ROLE_ADMIN");
    }
}
