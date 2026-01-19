package com.growlyt.module.competitor.service.crawler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Rate limiter for crawler to respect robots.txt crawl-delay and prevent overloading servers.
 * Uses Redis for distributed rate limiting with fallback to in-memory.
 */
@Service
@Slf4j
public class CrawlRateLimiter {

    private final StringRedisTemplate redisTemplate;

    // In-memory fallback when Redis unavailable
    private final ConcurrentHashMap<String, TokenBucket> localBuckets = new ConcurrentHashMap<>();

    // Default settings
    private static final int DEFAULT_DELAY_MS = 1000; // 1 second
    private static final int MAX_CONCURRENT_DOMAINS = 10;
    private static final int GLOBAL_MAX_REQUESTS_PER_SECOND = 5;

    // Redis keys
    private static final String RATE_LIMIT_PREFIX = "crawler:ratelimit:";
    private static final String LAST_REQUEST_PREFIX = "crawler:lastrequest:";
    private static final String ACTIVE_DOMAINS_KEY = "crawler:activedomains";

    public CrawlRateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Acquire permission to make a request to a domain.
     * Blocks until the request can be made or timeout is reached.
     *
     * @param domain The domain to request
     * @param crawlDelayMs The crawl delay in milliseconds (from robots.txt or default)
     * @param timeoutMs Maximum time to wait
     * @return true if permission granted, false if timeout
     */
    public boolean acquire(String domain, int crawlDelayMs, long timeoutMs) {
        int delay = Math.max(crawlDelayMs, DEFAULT_DELAY_MS);
        long deadline = System.currentTimeMillis() + timeoutMs;

        while (System.currentTimeMillis() < deadline) {
            // Check global rate limit
            if (!checkGlobalRateLimit()) {
                sleep(100);
                continue;
            }

            // Check domain-specific rate limit
            if (tryAcquireForDomain(domain, delay)) {
                log.debug("Acquired crawl permit for domain: {}", domain);
                return true;
            }

            // Wait and retry
            sleep(Math.min(100, deadline - System.currentTimeMillis()));
        }

        log.warn("Timeout waiting for crawl permit for domain: {}", domain);
        return false;
    }

    /**
     * Try to acquire a permit for a specific domain.
     */
    private boolean tryAcquireForDomain(String domain, int delayMs) {
        try {
            // Try Redis first
            if (redisTemplate != null) {
                return tryAcquireRedis(domain, delayMs);
            }
        } catch (Exception e) {
            log.debug("Redis unavailable, using local rate limiter: {}", e.getMessage());
        }

        // Fallback to local
        return tryAcquireLocal(domain, delayMs);
    }

    /**
     * Redis-based rate limiting.
     */
    private boolean tryAcquireRedis(String domain, int delayMs) {
        String lastRequestKey = LAST_REQUEST_PREFIX + domain;

        try {
            // Check last request time
            String lastRequestStr = redisTemplate.opsForValue().get(lastRequestKey);
            long now = System.currentTimeMillis();

            if (lastRequestStr != null) {
                long lastRequest = Long.parseLong(lastRequestStr);
                long elapsed = now - lastRequest;

                if (elapsed < delayMs) {
                    return false;
                }
            }

            // Set new last request time
            redisTemplate.opsForValue().set(lastRequestKey, String.valueOf(now),
                    Duration.ofMinutes(5));

            return true;
        } catch (Exception e) {
            log.warn("Redis rate limit error: {}", e.getMessage());
            return tryAcquireLocal(domain, delayMs);
        }
    }

    /**
     * Local in-memory rate limiting.
     */
    private boolean tryAcquireLocal(String domain, int delayMs) {
        TokenBucket bucket = localBuckets.computeIfAbsent(domain,
                k -> new TokenBucket(1, delayMs));

        return bucket.tryAcquire();
    }

    /**
     * Check global rate limit across all domains.
     */
    private boolean checkGlobalRateLimit() {
        try {
            if (redisTemplate != null) {
                String globalKey = RATE_LIMIT_PREFIX + "global";
                Long count = redisTemplate.opsForValue().increment(globalKey);

                if (count == 1) {
                    redisTemplate.expire(globalKey, Duration.ofSeconds(1));
                }

                return count <= GLOBAL_MAX_REQUESTS_PER_SECOND;
            }
        } catch (Exception e) {
            log.debug("Redis unavailable for global rate limit");
        }

        // Local fallback - less accurate but functional
        return true;
    }

    /**
     * Register a domain as actively being crawled.
     *
     * @param domain The domain being crawled
     * @return true if can proceed, false if too many active domains
     */
    public boolean registerActiveDomain(String domain) {
        try {
            if (redisTemplate != null) {
                Long count = redisTemplate.opsForSet().size(ACTIVE_DOMAINS_KEY);
                if (count != null && count >= MAX_CONCURRENT_DOMAINS) {
                    // Check if this domain is already active
                    Boolean isMember = redisTemplate.opsForSet().isMember(ACTIVE_DOMAINS_KEY, domain);
                    if (Boolean.TRUE.equals(isMember)) {
                        return true;
                    }
                    return false;
                }

                redisTemplate.opsForSet().add(ACTIVE_DOMAINS_KEY, domain);
                redisTemplate.expire(ACTIVE_DOMAINS_KEY, Duration.ofHours(1));
                return true;
            }
        } catch (Exception e) {
            log.debug("Redis unavailable for active domain tracking");
        }

        // Local fallback
        return localBuckets.size() < MAX_CONCURRENT_DOMAINS ||
               localBuckets.containsKey(domain);
    }

    /**
     * Unregister a domain when crawl completes.
     */
    public void unregisterActiveDomain(String domain) {
        try {
            if (redisTemplate != null) {
                redisTemplate.opsForSet().remove(ACTIVE_DOMAINS_KEY, domain);
            }
        } catch (Exception e) {
            log.debug("Redis unavailable for domain unregistration");
        }

        localBuckets.remove(domain);
    }

    /**
     * Get the number of currently active domains.
     */
    public int getActiveDomainCount() {
        try {
            if (redisTemplate != null) {
                Long count = redisTemplate.opsForSet().size(ACTIVE_DOMAINS_KEY);
                return count != null ? count.intValue() : 0;
            }
        } catch (Exception e) {
            log.debug("Redis unavailable");
        }

        return localBuckets.size();
    }

    private void sleep(long ms) {
        try {
            TimeUnit.MILLISECONDS.sleep(Math.max(0, ms));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Simple token bucket for local rate limiting.
     */
    private static class TokenBucket {
        private final int capacity;
        private final long refillIntervalMs;
        private final AtomicLong lastRefillTime;
        private final AtomicLong tokens;

        TokenBucket(int capacity, long refillIntervalMs) {
            this.capacity = capacity;
            this.refillIntervalMs = refillIntervalMs;
            this.lastRefillTime = new AtomicLong(System.currentTimeMillis());
            this.tokens = new AtomicLong(capacity);
        }

        synchronized boolean tryAcquire() {
            refill();
            if (tokens.get() > 0) {
                tokens.decrementAndGet();
                return true;
            }
            return false;
        }

        private void refill() {
            long now = System.currentTimeMillis();
            long elapsed = now - lastRefillTime.get();

            if (elapsed >= refillIntervalMs) {
                long tokensToAdd = elapsed / refillIntervalMs;
                tokens.set(Math.min(capacity, tokens.get() + tokensToAdd));
                lastRefillTime.set(now);
            }
        }
    }
}
