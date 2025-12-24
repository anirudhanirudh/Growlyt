package com.growlyt.unit;

import com.growlyt.common.ratelimit.RateLimitService;
import com.growlyt.common.ratelimit.RateLimitService.RateLimitResult;
import com.growlyt.config.RateLimitProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Unit tests for RateLimitService.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("RateLimitService Unit Tests")
class RateLimitServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    private RateLimitProperties rateLimitProperties;
    private RateLimitService rateLimitService;

    @BeforeEach
    void setUp() {
        rateLimitProperties = new RateLimitProperties();
        rateLimitProperties.setEnabled(true);
        rateLimitService = new RateLimitService(redisTemplate, rateLimitProperties);
    }

    @Test
    @DisplayName("When rate limiting is disabled, should always allow requests")
    void whenDisabled_ShouldAllowAllRequests() {
        rateLimitProperties.setEnabled(false);

        RateLimitResult result = rateLimitService.checkRateLimit("test-key", "STARTER");

        assertThat(result.isAllowed()).isTrue();
        assertThat(result.remaining()).isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    @DisplayName("When Redis returns allowed, should return allowed result")
    @SuppressWarnings("unchecked")
    void whenRedisReturnsAllowed_ShouldReturnAllowedResult() {
        // Redis script returns [1, remaining, window] for allowed
        List<Long> redisResponse = List.of(1L, 99L, 60L);

        when(redisTemplate.execute(
                any(RedisScript.class),
                anyList(),
                any(),
                any(),
                any()
        )).thenReturn(redisResponse);

        RateLimitResult result = rateLimitService.checkRateLimit("test-key", "STARTER");

        assertThat(result.isAllowed()).isTrue();
        assertThat(result.remaining()).isEqualTo(99);
    }

    @Test
    @DisplayName("When Redis returns exceeded, should return exceeded result")
    @SuppressWarnings("unchecked")
    void whenRedisReturnsExceeded_ShouldReturnExceededResult() {
        // Redis returns [0, 0, retryAfter] for exceeded
        List<Long> redisResponse = List.of(0L, 0L, 30L);

        when(redisTemplate.execute(
                any(RedisScript.class),
                anyList(),
                any(),
                any(),
                any()
        )).thenReturn(redisResponse);

        RateLimitResult result = rateLimitService.checkRateLimit("test-key", "STARTER");

        assertThat(result.isAllowed()).isFalse();
        assertThat(result.remaining()).isEqualTo(0);
        assertThat(result.getRetryAfterSeconds()).isEqualTo(30);
    }

    @Test
    @DisplayName("When Redis fails, should fail open and allow request")
    @SuppressWarnings("unchecked")
    void whenRedisFails_ShouldFailOpenAndAllowRequest() {
        when(redisTemplate.execute(
                any(RedisScript.class),
                anyList(),
                any(),
                any(),
                any()
        )).thenThrow(new RuntimeException("Redis connection failed"));

        RateLimitResult result = rateLimitService.checkRateLimit("test-key", "STARTER");

        assertThat(result.isAllowed()).isTrue();
    }

    @Test
    @DisplayName("When Redis returns null, should fail open and allow request")
    @SuppressWarnings("unchecked")
    void whenRedisReturnsNull_ShouldFailOpenAndAllowRequest() {
        when(redisTemplate.execute(
                any(RedisScript.class),
                anyList(),
                any(),
                any(),
                any()
        )).thenReturn(null);

        RateLimitResult result = rateLimitService.checkRateLimit("test-key", "STARTER");

        assertThat(result.isAllowed()).isTrue();
    }

    @Test
    @DisplayName("When Redis returns incomplete response, should fail open and allow request")
    @SuppressWarnings("unchecked")
    void whenRedisReturnsIncompleteResponse_ShouldFailOpenAndAllowRequest() {
        // Only 2 elements instead of 3
        List<Long> redisResponse = List.of(1L, 99L);

        when(redisTemplate.execute(
                any(RedisScript.class),
                anyList(),
                any(),
                any(),
                any()
        )).thenReturn(redisResponse);

        RateLimitResult result = rateLimitService.checkRateLimit("test-key", "STARTER");

        assertThat(result.isAllowed()).isTrue();
    }

    @Test
    @DisplayName("Should apply correct tier limits")
    void shouldApplyCorrectTierLimits() {
        RateLimitProperties.TierLimit starterLimit = rateLimitProperties.getTierLimit("STARTER");
        RateLimitProperties.TierLimit enterpriseLimit = rateLimitProperties.getTierLimit("ENTERPRISE");

        assertThat(starterLimit.getRequests()).isEqualTo(100);
        assertThat(enterpriseLimit.getRequests()).isEqualTo(10000);
    }

    @Test
    @DisplayName("Anonymous rate limit should use default anonymous tier")
    void anonymousRateLimit_ShouldUseAnonymousTier() {
        RateLimitProperties.TierLimit anonymousLimit = rateLimitProperties.getAnonymous();

        assertThat(anonymousLimit.getRequests()).isEqualTo(20);
        assertThat(anonymousLimit.getWindowSeconds()).isEqualTo(60);
    }

    @Test
    @DisplayName("Unknown tier should return default tier limits")
    void unknownTier_ShouldReturnDefaultLimits() {
        RateLimitProperties.TierLimit unknownLimit = rateLimitProperties.getTierLimit("UNKNOWN_TIER");
        RateLimitProperties.TierLimit starterLimit = rateLimitProperties.getTierLimit("STARTER");

        // Unknown tiers should default to STARTER
        assertThat(unknownLimit.getRequests()).isEqualTo(starterLimit.getRequests());
    }
}
