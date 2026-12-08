package com.thanhnguyen.authservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Component
public class RevokedTokenCacheService {

    private static final String KEY_PREFIX = "revoked:jti:";
    private final StringRedisTemplate redisTemplate;

    public RevokedTokenCacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void revokeJti(String jti, Instant expiresAt) {
        if (jti == null || jti.isBlank() || expiresAt == null) {
            log.info("No jti or expiresAt provided");
            return;
        }
        try {
            long ttlSeconds = Duration.between(Instant.now(), expiresAt).getSeconds();
            if (ttlSeconds > 0) {
                redisTemplate.opsForValue().set(KEY_PREFIX + jti, "1", Duration.ofSeconds(ttlSeconds));
            }
        } catch (Exception ex) {
            log.error("Failed to write revoked jti={} to Redis", jti, ex);
            throw ex;
        }
    }
}
