package com.mall.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final com.mall.common.util.JwtUtils jwtUtils;
    private final StringRedisTemplate redisTemplate;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);
        log.debug("JWT Filter: token={}", token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "null");

        if (StringUtils.hasText(token)) {
            try {
                Long userId = jwtUtils.getUserId(token);
                String role = jwtUtils.getRole(token);
                log.debug("JWT Filter: userId={}, role={}", userId, role);

                // 验证Token是否在Redis中
                String redisKey = "ADMIN".equals(role) ? "token:admin:" + userId : "token:" + userId;
                log.debug("JWT Filter: redisKey={}", redisKey);
                String storedToken = redisTemplate.opsForValue().get(redisKey);
                log.debug("JWT Filter: storedToken={}", storedToken != null ? "found" : "null");

                if (storedToken != null && storedToken.equals(token)) {
                    log.debug("JWT Filter: Setting authentication for ROLE_{}", role);
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userId,
                                    null,
                                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
                            );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    log.debug("JWT Filter: Token mismatch or not found in Redis");
                }
            } catch (Exception e) {
                log.error("JWT Auth Error: {}", e.getMessage(), e);
            }
        }

        filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
