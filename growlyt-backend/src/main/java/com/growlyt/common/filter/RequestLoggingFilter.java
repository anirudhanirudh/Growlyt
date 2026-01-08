package com.growlyt.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

/**
 * Filter for request/response logging and trace ID propagation.
 * Adds correlation IDs to all requests for distributed tracing.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String REQUEST_ID_HEADER = "X-Request-Id";
    private static final String TRACE_ID_MDC_KEY = "traceId";
    private static final String REQUEST_ID_MDC_KEY = "requestId";

    // Endpoints to skip logging (health checks, metrics)
    private static final String[] SKIP_ENDPOINTS = {
            "/actuator/health",
            "/actuator/prometheus",
            "/actuator/info",
            "/favicon.ico"
    };

    // Endpoints that should not use response wrapper (streaming/SSE endpoints)
    private static final String[] NO_WRAP_ENDPOINTS = {
            "/assistant/chat/stream",
            "/stream"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Generate or extract trace ID
        String traceId = Optional.ofNullable(request.getHeader(TRACE_ID_HEADER))
                .orElseGet(() -> generateId());

        String requestId = Optional.ofNullable(request.getHeader(REQUEST_ID_HEADER))
                .orElseGet(() -> generateId());

        // Set MDC context for logging
        MDC.put(TRACE_ID_MDC_KEY, traceId);
        MDC.put(REQUEST_ID_MDC_KEY, requestId);

        // Set response headers
        response.setHeader(TRACE_ID_HEADER, traceId);
        response.setHeader(REQUEST_ID_HEADER, requestId);

        // Skip detailed logging for certain endpoints
        boolean skipLogging = shouldSkipLogging(request);

        long startTime = System.currentTimeMillis();

        try {
            if (!skipLogging) {
                logRequest(request);
            }

            // Skip wrapping for streaming/SSE endpoints
            boolean skipWrapping = shouldSkipWrapping(request);

            if (skipWrapping) {
                // Don't wrap response for SSE/streaming endpoints
                filterChain.doFilter(request, response);
                long duration = System.currentTimeMillis() - startTime;
                if (!skipLogging) {
                    log.info("Response: {} ({}ms) [streaming]", response.getStatus(), duration);
                }
            } else {
                // Wrap request/response for potential body logging
                ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
                ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

                filterChain.doFilter(wrappedRequest, wrappedResponse);

                // Copy response body back to original response
                wrappedResponse.copyBodyToResponse();

                long duration = System.currentTimeMillis() - startTime;

                if (!skipLogging) {
                    logResponse(wrappedResponse, duration);
                }
            }

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("Request failed after {}ms: {} {} - {}",
                    duration, request.getMethod(), request.getRequestURI(), e.getMessage());
            throw e;
        } finally {
            MDC.clear();
        }
    }

    private void logRequest(HttpServletRequest request) {
        String queryString = request.getQueryString();
        String path = queryString != null
                ? request.getRequestURI() + "?" + queryString
                : request.getRequestURI();

        log.info("Request: {} {} from {}",
                request.getMethod(),
                path,
                getClientIp(request));

        if (log.isDebugEnabled()) {
            log.debug("Request headers: Content-Type={}, Accept={}, User-Agent={}",
                    request.getContentType(),
                    request.getHeader("Accept"),
                    request.getHeader("User-Agent"));
        }
    }

    private void logResponse(ContentCachingResponseWrapper response, long duration) {
        int status = response.getStatus();

        if (status >= 500) {
            log.error("Response: {} ({}ms)", status, duration);
        } else if (status >= 400) {
            log.warn("Response: {} ({}ms)", status, duration);
        } else {
            log.info("Response: {} ({}ms)", status, duration);
        }
    }

    private boolean shouldSkipLogging(HttpServletRequest request) {
        String uri = request.getRequestURI();
        for (String skipEndpoint : SKIP_ENDPOINTS) {
            if (uri.startsWith(skipEndpoint)) {
                return true;
            }
        }
        return false;
    }

    private boolean shouldSkipWrapping(HttpServletRequest request) {
        String uri = request.getRequestURI();
        for (String noWrapEndpoint : NO_WRAP_ENDPOINTS) {
            if (uri.contains(noWrapEndpoint)) {
                return true;
            }
        }
        // Also check Accept header for SSE
        String accept = request.getHeader("Accept");
        if (accept != null && accept.contains("text/event-stream")) {
            return true;
        }
        return false;
    }

    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // If multiple IPs (X-Forwarded-For can contain multiple), take the first
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
