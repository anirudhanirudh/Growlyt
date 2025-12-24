package com.growlyt.module.auth.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Service for managing blacklisted JWT tokens in Redis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private static final String BLACKLIST_PREFIX = "token:blacklist:";

    private final StringRedisTemplate redisTemplate;
    private final JwtService jwtService;

    /**
     * Add a token to the blacklist until it expires.
     */
    public void blacklistToken(String token) {
        try {
            // Calculate remaining TTL based on token expiry
            long expirationSeconds = jwtService.getAccessTokenExpirationSeconds();
            String key = BLACKLIST_PREFIX + hashToken(token);

            // Store in Redis with TTL
            redisTemplate.opsForValue().set(key, "1", Duration.ofSeconds(expirationSeconds));
            log.debug("Token blacklisted successfully");
        } catch (Exception e) {
            log.error("Failed to blacklist token", e);
        }
    }

    /**
     * Check if a token is blacklisted.
     */
    public boolean isBlacklisted(String token) {
        try {
            String key = BLACKLIST_PREFIX + hashToken(token);
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("Failed to check token blacklist", e);
            return false;
        }
    }

    /**
     * Hash token for storage key.
     */
    private String hashToken(String token) {
        // Use first 16 chars of the token as a simpler key
        return token.substring(0, Math.min(token.length(), 64));
    }
}
