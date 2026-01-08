package com.growlyt.module.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * JWT authentication filter that validates tokens and sets security context.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;

    /**
     * Don't filter async dispatches - the security context is already set from initial request.
     */
    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return true;
    }

    /**
     * Don't filter error dispatches.
     */
    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return true;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        log.debug("JwtAuthenticationFilter processing: {} {}", request.getMethod(), request.getRequestURI());
        try {
            String token = extractToken(request);
            log.debug("Token extracted: {}", token != null ? "yes (length=" + token.length() + ")" : "no");

            if (token != null) {
                // Check if token is blacklisted
                if (tokenBlacklistService.isBlacklisted(token)) {
                    log.debug("Token is blacklisted");
                    sendUnauthorizedError(response, "Token has been revoked");
                    return;
                }

                // Validate token
                Claims claims = jwtService.validateToken(token);

                // Verify it's an access token
                String tokenType = claims.get("type", String.class);
                if (!"access".equals(tokenType)) {
                    log.debug("Invalid token type: {}", tokenType);
                    sendUnauthorizedError(response, "Invalid token type");
                    return;
                }

                // Build user principal
                UUID userId = UUID.fromString(claims.getSubject());
                String email = claims.get("email", String.class);
                UUID organizationId = UUID.fromString(claims.get("orgId", String.class));
                String role = claims.get("role", String.class);

                @SuppressWarnings("unchecked")
                List<String> permissions = claims.get("permissions", List.class);

                UserPrincipal principal = UserPrincipal.builder()
                        .userId(userId)
                        .email(email)
                        .organizationId(organizationId)
                        .role(role)
                        .permissions(permissions)
                        .build();

                // Set authentication in security context
                JwtAuthenticationToken authentication = new JwtAuthenticationToken(
                        principal, token, principal.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.debug("Authentication set for user: {} on {} {}", principal.getEmail(), request.getMethod(), request.getRequestURI());

                // Add to MDC for logging
                MDC.put("userId", userId.toString());
                MDC.put("organizationId", organizationId.toString());
                MDC.put("email", email);
            }

            log.debug("Passing request to filter chain for: {} {}", request.getMethod(), request.getRequestURI());
            filterChain.doFilter(request, response);
            log.debug("Filter chain completed for: {} {} - response status: {}", request.getMethod(), request.getRequestURI(), response.getStatus());

        } catch (ExpiredJwtException e) {
            log.debug("JWT token expired: {}", e.getMessage());
            sendUnauthorizedError(response, "Token has expired");
        } catch (JwtException e) {
            log.debug("Invalid JWT token: {}", e.getMessage());
            sendUnauthorizedError(response, "Invalid token");
        } finally {
            // Clear MDC
            MDC.remove("userId");
            MDC.remove("organizationId");
            MDC.remove("email");
        }
    }

    /**
     * Extract JWT token from Authorization header.
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /**
     * Send unauthorized error response.
     */
    private void sendUnauthorizedError(HttpServletResponse response, String message) throws IOException {
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write("""
            {
                "code": "UNAUTHORIZED",
                "message": "%s",
                "details": [],
                "timestamp": "%s"
            }
            """.formatted(message, java.time.Instant.now().toString()));
    }
}
