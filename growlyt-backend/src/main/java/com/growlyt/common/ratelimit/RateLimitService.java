package com.growlyt.common.ratelimit;

import com.growlyt.common.exception.RateLimitExceededException;
import com.growlyt.config.RateLimitProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

/**
 * Service for rate limiting using Redis sliding window algorithm.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final RateLimitProperties rateLimitProperties;

    private static final String RATE_LIMIT_KEY_PREFIX = "ratelimit:";

    // Lua script for atomic sliding window rate limiting
    private static final String SLIDING_WINDOW_SCRIPT = """
            local key = KEYS[1]
            local limit = tonumber(ARGV[1])
            local window = tonumber(ARGV[2])
            local now = tonumber(ARGV[3])

            -- Remove old entries outside the window
            redis.call('ZREMRANGEBYSCORE', key, 0, now - window * 1000)

            -- Count current requests in window
            local count = redis.call('ZCARD', key)

            if count < limit then
                -- Add current request
                redis.call('ZADD', key, now, now .. ':' .. math.random())
                redis.call('EXPIRE', key, window)
                return {1, limit - count - 1, window}
            else
                -- Rate limit exceeded, return TTL for retry
                local oldestScore = redis.call('ZRANGE', key, 0, 0, 'WITHSCORES')
                local retryAfter = 0
                if #oldestScore > 0 then
                    retryAfter = math.ceil((tonumber(oldestScore[2]) + window * 1000 - now) / 1000)
                end
                return {0, 0, retryAfter}
            end
            """;

    private final RedisScript<List> slidingWindowScript = RedisScript.of(SLIDING_WINDOW_SCRIPT, List.class);

    /**
     * Check if request is allowed for a specific key and tier.
     *
     * @param key  Unique identifier (e.g., userId, IP address)
     * @param tier Subscription tier for limit lookup
     * @return RateLimitResult with remaining requests and reset time
     */
    public RateLimitResult checkRateLimit(String key, String tier) {
        if (!rateLimitProperties.isEnabled()) {
            return RateLimitResult.allowed(Integer.MAX_VALUE, 0);
        }

        RateLimitProperties.TierLimit tierLimit = tier != null
                ? rateLimitProperties.getTierLimit(tier)
                : rateLimitProperties.getAnonymous();

        return executeRateLimit(key, tierLimit.getRequests(), tierLimit.getWindowSeconds());
    }

    /**
     * Check rate limit for anonymous user by IP.
     */
    public RateLimitResult checkAnonymousRateLimit(String ipAddress) {
        return checkRateLimit("anon:" + ipAddress, null);
    }

    /**
     * Check rate limit and throw exception if exceeded.
     */
    public void checkAndThrowIfExceeded(String key, String tier) {
        RateLimitResult result = checkRateLimit(key, tier);
        if (!result.isAllowed()) {
            throw new RateLimitExceededException(result.getRetryAfterSeconds());
        }
    }

    private RateLimitResult executeRateLimit(String key, int limit, int windowSeconds) {
        String redisKey = RATE_LIMIT_KEY_PREFIX + key;
        long now = System.currentTimeMillis();

        try {
            @SuppressWarnings("unchecked")
            List<Long> result = redisTemplate.execute(
                    slidingWindowScript,
                    Collections.singletonList(redisKey),
                    limit,
                    windowSeconds,
                    now
            );

            if (result != null && result.size() >= 3) {
                boolean allowed = result.get(0) == 1;
                int remaining = result.get(1).intValue();
                int retryAfter = result.get(2).intValue();

                return allowed
                        ? RateLimitResult.allowed(remaining, windowSeconds)
                        : RateLimitResult.exceeded(retryAfter);
            }
        } catch (Exception e) {
            log.error("Rate limit check failed for key {}: {}", key, e.getMessage());
            // Fail open - allow request if Redis is unavailable
            return RateLimitResult.allowed(limit, windowSeconds);
        }

        return RateLimitResult.allowed(limit, windowSeconds);
    }

    /**
     * Clear rate limit for a specific key (useful for testing or admin override).
     */
    public void clearRateLimit(String key) {
        String redisKey = RATE_LIMIT_KEY_PREFIX + key;
        redisTemplate.delete(redisKey);
    }

    /**
     * Get current rate limit status without consuming a request.
     */
    public RateLimitResult getRateLimitStatus(String key, String tier) {
        if (!rateLimitProperties.isEnabled()) {
            return RateLimitResult.allowed(Integer.MAX_VALUE, 0);
        }

        RateLimitProperties.TierLimit tierLimit = tier != null
                ? rateLimitProperties.getTierLimit(tier)
                : rateLimitProperties.getAnonymous();

        String redisKey = RATE_LIMIT_KEY_PREFIX + key;
        long now = System.currentTimeMillis();
        long windowStart = now - (tierLimit.getWindowSeconds() * 1000L);

        try {
            // Count requests in current window
            Long count = redisTemplate.opsForZSet().count(redisKey, windowStart, now);
            int currentCount = count != null ? count.intValue() : 0;
            int remaining = Math.max(0, tierLimit.getRequests() - currentCount);

            return RateLimitResult.allowed(remaining, tierLimit.getWindowSeconds());
        } catch (Exception e) {
            log.error("Rate limit status check failed for key {}: {}", key, e.getMessage());
            return RateLimitResult.allowed(tierLimit.getRequests(), tierLimit.getWindowSeconds());
        }
    }

    /**
     * Result of rate limit check.
     */
    public record RateLimitResult(
            boolean allowed,
            int remaining,
            int limit,
            int retryAfterSeconds,
            long resetTimestamp
    ) {
        public static RateLimitResult allowed(int remaining, int windowSeconds) {
            return new RateLimitResult(
                    true,
                    remaining,
                    remaining,
                    0,
                    System.currentTimeMillis() / 1000 + windowSeconds
            );
        }

        public static RateLimitResult exceeded(int retryAfterSeconds) {
            return new RateLimitResult(
                    false,
                    0,
                    0,
                    retryAfterSeconds,
                    System.currentTimeMillis() / 1000 + retryAfterSeconds
            );
        }

        public boolean isAllowed() {
            return allowed;
        }

        public int getRetryAfterSeconds() {
            return retryAfterSeconds;
        }
    }
}
