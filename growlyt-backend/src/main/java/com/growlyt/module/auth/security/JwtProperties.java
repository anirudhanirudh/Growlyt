package com.growlyt.module.auth.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for JWT tokens.
 */
@Data
@Component
@ConfigurationProperties(prefix = "growlyt.jwt")
public class JwtProperties {

    /**
     * Secret key for signing JWT tokens.
     * Must be at least 256 bits (32 characters) for HS256.
     */
    private String secret;

    /**
     * Access token expiration time in milliseconds.
     * Default: 15 minutes (900000ms)
     */
    private long accessTokenExpiration = 900000;

    /**
     * Refresh token expiration time in milliseconds.
     * Default: 7 days (604800000ms)
     */
    private long refreshTokenExpiration = 604800000;

    /**
     * Extended refresh token expiration for "remember me" option.
     * Default: 30 days (2592000000ms)
     */
    private long extendedRefreshTokenExpiration = 2592000000L;

    /**
     * Token issuer name.
     */
    private String issuer = "growlyt";
}
