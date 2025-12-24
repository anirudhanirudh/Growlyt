package com.growlyt.module.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

/**
 * Service for JWT token generation and validation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtProperties jwtProperties;
    private SecretKey secretKey;

    /**
     * Get or create the secret key for signing tokens.
     */
    private SecretKey getSecretKey() {
        if (secretKey == null) {
            byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length < 32) {
                throw new IllegalStateException("JWT secret must be at least 256 bits (32 characters)");
            }
            secretKey = Keys.hmacShaKeyFor(keyBytes);
        }
        return secretKey;
    }

    /**
     * Generate an access token for a user.
     */
    public String generateAccessToken(UUID userId, String email, UUID organizationId,
                                       String roleName, List<String> permissions) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(jwtProperties.getAccessTokenExpiration());

        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("orgId", organizationId.toString())
                .claim("role", roleName)
                .claim("permissions", permissions)
                .claim("type", "access")
                .issuer(jwtProperties.getIssuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * Generate a refresh token.
     */
    public String generateRefreshToken(UUID userId, UUID sessionId, boolean rememberMe) {
        Instant now = Instant.now();
        long expiration = rememberMe ?
                jwtProperties.getExtendedRefreshTokenExpiration() :
                jwtProperties.getRefreshTokenExpiration();
        Instant expiry = now.plusMillis(expiration);

        return Jwts.builder()
                .subject(userId.toString())
                .claim("sessionId", sessionId.toString())
                .claim("type", "refresh")
                .issuer(jwtProperties.getIssuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * Validate and parse a JWT token.
     */
    public Claims validateToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            log.debug("JWT token expired: {}", e.getMessage());
            throw e;
        } catch (JwtException e) {
            log.debug("Invalid JWT token: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Extract user ID from token.
     */
    public UUID extractUserId(String token) {
        Claims claims = validateToken(token);
        return UUID.fromString(claims.getSubject());
    }

    /**
     * Extract session ID from refresh token.
     */
    public UUID extractSessionId(String token) {
        Claims claims = validateToken(token);
        String sessionId = claims.get("sessionId", String.class);
        return sessionId != null ? UUID.fromString(sessionId) : null;
    }

    /**
     * Extract organization ID from token.
     */
    public UUID extractOrganizationId(String token) {
        Claims claims = validateToken(token);
        String orgId = claims.get("orgId", String.class);
        return orgId != null ? UUID.fromString(orgId) : null;
    }

    /**
     * Check if token is an access token.
     */
    public boolean isAccessToken(String token) {
        Claims claims = validateToken(token);
        return "access".equals(claims.get("type", String.class));
    }

    /**
     * Check if token is a refresh token.
     */
    public boolean isRefreshToken(String token) {
        Claims claims = validateToken(token);
        return "refresh".equals(claims.get("type", String.class));
    }

    /**
     * Check if token is expired.
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = validateToken(token);
            return claims.getExpiration().before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }

    /**
     * Get access token expiration time in seconds.
     */
    public long getAccessTokenExpirationSeconds() {
        return jwtProperties.getAccessTokenExpiration() / 1000;
    }

    /**
     * Get refresh token expiration time based on remember me option.
     */
    public long getRefreshTokenExpirationMillis(boolean rememberMe) {
        return rememberMe ?
                jwtProperties.getExtendedRefreshTokenExpiration() :
                jwtProperties.getRefreshTokenExpiration();
    }
}
