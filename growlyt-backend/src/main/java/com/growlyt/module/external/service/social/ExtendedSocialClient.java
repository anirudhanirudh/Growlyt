package com.growlyt.module.external.service.social;

import com.growlyt.module.external.dto.ExtendedSocialAccountDto;
import com.growlyt.module.external.entity.ExtendedSocialAccount;

import java.util.Map;

/**
 * Interface for extended social platform clients.
 */
public interface ExtendedSocialClient {

    /**
     * Get the platform identifier.
     */
    String getPlatform();

    /**
     * Generate OAuth authorization URL.
     */
    ExtendedSocialAccountDto.AuthorizationUrl getAuthorizationUrl(String redirectUrl, String state, String... scopes);

    /**
     * Exchange authorization code for tokens.
     */
    TokenResponse exchangeCodeForTokens(String code, String redirectUrl);

    /**
     * Refresh access token using refresh token.
     */
    TokenResponse refreshToken(String refreshToken);

    /**
     * Get account profile information.
     */
    ProfileInfo getProfile(String accessToken);

    /**
     * Get account statistics.
     */
    AccountStats getStats(String accessToken, String platformUserId);

    /**
     * Verify if the connection is still valid.
     */
    boolean verifyConnection(String accessToken);

    /**
     * Token response from OAuth flow.
     */
    record TokenResponse(
            String accessToken,
            String refreshToken,
            Long expiresIn,
            String tokenType,
            String scope
    ) {}

    /**
     * Profile information from platform.
     */
    record ProfileInfo(
            String platformUserId,
            String displayName,
            String handle,
            String profileImageUrl,
            Map<String, Object> additionalData
    ) {}

    /**
     * Account statistics from platform.
     */
    record AccountStats(
            Integer followerCount,
            Integer followingCount,
            Integer postCount,
            Map<String, Object> additionalStats
    ) {}
}
