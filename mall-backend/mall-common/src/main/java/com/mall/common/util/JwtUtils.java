package com.mall.common.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtils {

    @Value("${jwt.secret:mall-secret-key-must-be-at-least-256-bits-long}")
    private String secret;

    @Value("${jwt.access-token-expire:7200000}")
    private long accessTokenExpire;

    @Value("${jwt.refresh-token-expire:604800000}")
    private long refreshTokenExpire;

    public String generateAccessToken(Long userId, String role) {
        return JWT.create()
                .withSubject(String.valueOf(userId))
                .withClaim("role", role)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + accessTokenExpire))
                .sign(Algorithm.HMAC256(secret));
    }

    public String generateRefreshToken(Long userId) {
        return JWT.create()
                .withSubject(String.valueOf(userId))
                .withClaim("type", "refresh")
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + refreshTokenExpire))
                .sign(Algorithm.HMAC256(secret));
    }

    public DecodedJWT verify(String token) {
        return JWT.require(Algorithm.HMAC256(secret))
                .build()
                .verify(token);
    }

    public Long getUserId(String token) {
        DecodedJWT jwt = verify(token);
        return Long.parseLong(jwt.getSubject());
    }

    public String getRole(String token) {
        DecodedJWT jwt = verify(token);
        return jwt.getClaim("role").asString();
    }
}
