package com.growlyt.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration properties for rate limiting.
 */
@Data
@ConfigurationProperties(prefix = "growlyt.rate-limit")
public class RateLimitProperties {

    /**
     * Enable or disable rate limiting.
     */
    private boolean enabled = true;

    /**
     * Default rate limit (requests per window).
     */
    private int defaultLimit = 100;

    /**
     * Rate limit window in seconds.
     */
    private int windowSeconds = 60;

    /**
     * Rate limits by subscription tier.
     */
    private Map<String, TierLimit> tiers = new HashMap<>();

    /**
     * Rate limit for anonymous (unauthenticated) users.
     */
    private TierLimit anonymous = new TierLimit(20, 60);

    /**
     * Initialize default tier limits.
     */
    public RateLimitProperties() {
        tiers.put("STARTER", new TierLimit(100, 60));
        tiers.put("GROWTH", new TierLimit(500, 60));
        tiers.put("SCALE", new TierLimit(2000, 60));
        tiers.put("ENTERPRISE", new TierLimit(10000, 60));
        tiers.put("AGENCY", new TierLimit(10000, 60));
    }

    /**
     * Rate limit configuration for a tier.
     */
    @Data
    public static class TierLimit {
        private int requests;
        private int windowSeconds;

        public TierLimit() {
            this.requests = 100;
            this.windowSeconds = 60;
        }

        public TierLimit(int requests, int windowSeconds) {
            this.requests = requests;
            this.windowSeconds = windowSeconds;
        }
    }

    /**
     * Get tier limit configuration.
     */
    public TierLimit getTierLimit(String tier) {
        return tiers.getOrDefault(tier.toUpperCase(),
                new TierLimit(defaultLimit, windowSeconds));
    }
}
