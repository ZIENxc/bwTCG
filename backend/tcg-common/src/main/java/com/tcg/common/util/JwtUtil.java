package com.tcg.common.util;

import com.tcg.common.exception.BusinessException;
import com.tcg.common.result.ResultCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * 提供Token生成、验证、解析等功能
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Slf4j
@Component
public class JwtUtil {

    /**
     * 密钥
     */
    private final SecretKey secretKey;

    /**
     * Token有效期（秒），默认7天
     */
    private final Long expireSeconds;

    /**
     * 构造方法，从配置文件读取密钥和有效期
     *
     * @param secret        JWT密钥
     * @param expireSeconds Token有效期（秒）
     */
    public JwtUtil(
            @Value("${tcg.jwt.secret:tcg-card-shop-jwt-secret-key-2024-default-secret}")
            String secret,
            @Value("${tcg.jwt.expire-seconds:604800}")
            Long expireSeconds) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireSeconds = expireSeconds;
    }

    /**
     * 生成用户Token
     *
     * @param userId   用户ID
     * @param nickname 用户昵称
     * @return JWT Token字符串
     */
    public String generateUserToken(Long userId, String nickname) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("nickname", nickname);
        claims.put("userType", "user");
        return generateToken(claims);
    }

    /**
     * 生成商家Token
     *
     * @param merchantId 商家ID
     * @param username   商家用户名
     * @return JWT Token字符串
     */
    public String generateMerchantToken(Long merchantId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("merchantId", merchantId);
        claims.put("username", username);
        claims.put("userType", "merchant");
        return generateToken(claims);
    }

    /**
     * 生成Token
     *
     * @param claims 载荷信息
     * @return JWT Token字符串
     */
    private String generateToken(Map<String, Object> claims) {
        long now = System.currentTimeMillis();
        long expiryTime = now + expireSeconds * 1000;

        return Jwts.builder()
                .claims(claims)
                .issuedAt(new Date(now))
                .expiration(new Date(expiryTime))
                .signWith(secretKey)
                .compact();
    }

    /**
     * 获取Token有效期（秒）
     *
     * @return 有效期（秒）
     */
    public Long getExpireSeconds() {
        return expireSeconds;
    }

    /**
     * 验证Token并解析Claims
     *
     * @param token JWT Token
     * @return Claims对象
     * @throws BusinessException Token无效或过期时抛出
     */
    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            log.warn("Token已过期: {}", e.getMessage());
            throw new BusinessException(ResultCode.UNAUTHORIZED, "登录已过期，请重新登录");
        } catch (MalformedJwtException | SignatureException | UnsupportedJwtException e) {
            log.warn("Token无效: {}", e.getMessage());
            throw new BusinessException(ResultCode.UNAUTHORIZED, "Token无效");
        } catch (Exception e) {
            log.error("Token解析异常", e);
            throw new BusinessException(ResultCode.UNAUTHORIZED, "Token解析失败");
        }
    }

    /**
     * 从Token中获取用户ID
     *
     * @param token JWT Token
     * @return 用户ID
     */
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return claims.get("userId", Long.class);
    }

    /**
     * 从Token中获取用户类型
     *
     * @param token JWT Token
     * @return 用户类型（user/merchant）
     */
    public String getUserType(String token) {
        Claims claims = parseToken(token);
        return claims.get("userType", String.class);
    }

    /**
     * 验证Token是否有效
     *
     * @param token JWT Token
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (BusinessException e) {
            return false;
        }
    }
}