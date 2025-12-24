package com.growlyt.common.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.growlyt.common.dto.ErrorResponse;
import com.growlyt.common.ratelimit.RateLimitService;
import com.growlyt.common.ratelimit.RateLimitService.RateLimitResult;
import com.growlyt.config.RateLimitProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;

/**
 * Filter for applying rate limits to incoming requests.
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;
    private final RateLimitProperties rateLimitProperties;
    private final ObjectMapper objectMapper;

    // Endpoints excluded from rate limiting
    private static final String[] EXCLUDED_PATHS = {
            "/actuator/health",
            "/actuator/prometheus",
            "/actuator/info",
            "/swagger-ui",
            "/v3/api-docs"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        if (!rateLimitProperties.isEnabled() || shouldSkip(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        String rateLimitKey = getRateLimitKey(request);
        String tier = getTier(request);

        RateLimitResult result = rateLimitService.checkRateLimit(rateLimitKey, tier);

        // Add rate limit headers
        response.setHeader("X-RateLimit-Limit", String.valueOf(result.limit()));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(result.remaining()));
        response.setHeader("X-RateLimit-Reset", String.valueOf(result.resetTimestamp()));

        if (!result.isAllowed()) {
            response.setHeader("Retry-After", String.valueOf(result.getRetryAfterSeconds()));
            writeRateLimitExceededResponse(response, result);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean shouldSkip(HttpServletRequest request) {
        String path = request.getRequestURI();
        for (String excluded : EXCLUDED_PATHS) {
            if (path.startsWith(excluded)) {
                return true;
            }
        }
        return false;
    }

    private String getRateLimitKey(HttpServletRequest request) {
        // Try to get user ID from authentication
        // For now, use IP address as key (will be enhanced with auth integration)
        String userId = request.getHeader("X-User-Id");
        if (userId != null && !userId.isBlank()) {
            return "user:" + userId;
        }

        // Fall back to IP address
        return "ip:" + getClientIp(request);
    }

    private String getTier(HttpServletRequest request) {
        // Try to get tier from authentication context
        // For now, return null for anonymous rate limiting
        String tier = request.getHeader("X-Subscription-Tier");
        return tier != null && !tier.isBlank() ? tier : null;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private void writeRateLimitExceededResponse(HttpServletResponse response, RateLimitResult result)
            throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .code("RATE_LIMITED")
                .message("Rate limit exceeded. Please retry after " + result.getRetryAfterSeconds() + " seconds.")
                .timestamp(Instant.now())
                .build();
        errorResponse.addFieldError("retryAfter", result.getRetryAfterSeconds() + " seconds", null);

        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}
