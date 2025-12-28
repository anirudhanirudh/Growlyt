package com.growlyt.module.distribution.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.distribution.config.DistributionProperties;
import com.growlyt.module.distribution.config.TokenEncryptionService;
import com.growlyt.module.distribution.dto.SocialAccountDto;
import com.growlyt.module.distribution.entity.SocialAccount;
import com.growlyt.module.distribution.repository.SocialAccountRepository;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Social Account Integration (BE-190).
 * Handles OAuth 2.0 flows, token storage/refresh, and account management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SocialAccountService {

    private final SocialAccountRepository socialAccountRepository;
    private final TokenEncryptionService encryptionService;
    private final DistributionProperties properties;
    private final AuditService auditService;

    /**
     * Get all social accounts for organization.
     */
    @Transactional(readOnly = true)
    public List<SocialAccountDto.Response> getAccounts(UUID organizationId) {
        return socialAccountRepository.findByOrganizationId(organizationId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Get active social accounts for organization.
     */
    @Transactional(readOnly = true)
    public List<SocialAccountDto.Response> getActiveAccounts(UUID organizationId) {
        return socialAccountRepository.findByOrganizationIdAndIsActiveTrue(organizationId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Get accounts by platform.
     */
    @Transactional(readOnly = true)
    public List<SocialAccountDto.Response> getAccountsByPlatform(UUID organizationId, String platform) {
        return socialAccountRepository.findByOrganizationIdAndPlatformAndIsActiveTrue(organizationId, platform)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Get a specific account.
     */
    @Transactional(readOnly = true)
    public SocialAccountDto.Response getAccount(UUID organizationId, UUID accountId) {
        SocialAccount account = socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));
        return mapToResponse(account);
    }

    /**
     * Get accounts summary.
     */
    @Transactional(readOnly = true)
    public SocialAccountDto.AccountsSummary getAccountsSummary(UUID organizationId) {
        List<SocialAccount> accounts = socialAccountRepository.findByOrganizationId(organizationId);

        long activeCount = accounts.stream().filter(SocialAccount::getIsActive).count();
        long needsAttention = accounts.stream()
                .filter(a -> a.getIsActive() && a.needsTokenRefresh())
                .count();
        long totalFollowers = socialAccountRepository.getTotalFollowers(organizationId);

        Map<String, Integer> byPlatform = accounts.stream()
                .filter(SocialAccount::getIsActive)
                .collect(Collectors.groupingBy(
                        SocialAccount::getPlatform,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        return SocialAccountDto.AccountsSummary.builder()
                .totalAccounts(accounts.size())
                .activeAccounts((int) activeCount)
                .needsAttention((int) needsAttention)
                .totalFollowers(totalFollowers)
                .byPlatform(byPlatform)
                .accounts(accounts.stream().map(this::mapToResponse).toList())
                .build();
    }

    /**
     * Initiate OAuth flow from request.
     */
    public SocialAccountDto.OAuthInitResponse initiateOAuth(UUID organizationId, SocialAccountDto.OAuthInitRequest request) {
        SocialAccountDto.OAuthInitiateResponse response = initiateOAuth(organizationId, request.getPlatform());
        return SocialAccountDto.OAuthInitResponse.builder()
                .authorizationUrl(response.getAuthorizationUrl())
                .state(response.getState())
                .build();
    }

    /**
     * Complete OAuth flow (alias for handleOAuthCallback).
     */
    @Transactional
    public SocialAccountDto.Response completeOAuth(UUID organizationId, SocialAccountDto.OAuthCallbackRequest request, UUID userId) {
        return handleOAuthCallback(organizationId, request, userId);
    }

    /**
     * Update account settings.
     */
    @Transactional
    public SocialAccountDto.Response updateAccount(UUID organizationId, UUID accountId, SocialAccountDto.UpdateRequest request) {
        SocialAccount account = socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));

        if (request.getIsActive() != null) {
            account.setIsActive(request.getIsActive());
        }
        if (request.getAccountName() != null) {
            account.setAccountName(request.getAccountName());
        }

        account = socialAccountRepository.save(account);
        log.info("Updated social account {} for org {}", accountId, organizationId);
        return mapToResponse(account);
    }

    /**
     * Refresh token for an account with organization validation.
     */
    @Transactional
    public SocialAccountDto.TokenRefreshResponse refreshToken(UUID organizationId, UUID accountId) {
        // Validate account belongs to organization
        socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));
        return refreshToken(accountId);
    }

    /**
     * Check health of a specific account.
     */
    @Transactional(readOnly = true)
    public SocialAccountDto.AccountHealth checkAccountHealth(UUID organizationId, UUID accountId) {
        SocialAccount account = socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));

        String status = "healthy";
        Long daysUntilExpiry = null;

        if (account.getTokenExpiresAt() != null) {
            daysUntilExpiry = ChronoUnit.DAYS.between(Instant.now(), account.getTokenExpiresAt());
            if (daysUntilExpiry <= 0) {
                status = "expired";
            } else if (daysUntilExpiry <= 7) {
                status = "expiring_soon";
            }
        }

        return SocialAccountDto.AccountHealth.builder()
                .accountId(account.getId())
                .platform(account.getPlatform())
                .accountName(account.getAccountName())
                .status(status)
                .tokenExpiresAt(account.getTokenExpiresAt())
                .daysUntilExpiry(daysUntilExpiry)
                .lastError(null)
                .lastSyncAt(account.getLastSyncAt())
                .build();
    }

    /**
     * Initiate OAuth flow for a platform.
     */
    public SocialAccountDto.OAuthInitiateResponse initiateOAuth(UUID organizationId, String platform) {
        validatePlatform(platform);

        String state = generateOAuthState(organizationId, platform);
        String authorizationUrl = buildAuthorizationUrl(platform, state);

        return SocialAccountDto.OAuthInitiateResponse.builder()
                .authorizationUrl(authorizationUrl)
                .state(state)
                .build();
    }

    /**
     * Handle OAuth callback and store tokens.
     */
    @Transactional
    public SocialAccountDto.Response handleOAuthCallback(
            UUID organizationId,
            SocialAccountDto.OAuthCallbackRequest request,
            UUID userId) {

        validatePlatform(request.getPlatform());

        // Exchange code for tokens (platform-specific implementation)
        OAuthTokenResponse tokens = exchangeCodeForTokens(request.getPlatform(), request.getCode(), request.getRedirectUri());

        // Fetch account info from platform
        PlatformAccountInfo accountInfo = fetchAccountInfo(request.getPlatform(), tokens.getAccessToken());

        // Check if account already exists
        Optional<SocialAccount> existing = socialAccountRepository.findByOrganizationIdAndPlatformAndAccountId(
                organizationId, request.getPlatform(), accountInfo.getAccountId());

        SocialAccount account;
        if (existing.isPresent()) {
            // Update existing account
            account = existing.get();
            account.setAccessToken(encryptionService.encrypt(tokens.getAccessToken()));
            account.setRefreshToken(tokens.getRefreshToken() != null ?
                    encryptionService.encrypt(tokens.getRefreshToken()) : null);
            account.setTokenExpiresAt(tokens.getExpiresAt());
            account.setScopes(tokens.getScopes());
            account.setIsActive(true);
            account.setAccountName(accountInfo.getName());
            account.setAccountHandle(accountInfo.getHandle());
            account.setProfileImageUrl(accountInfo.getProfileImageUrl());
            account.setFollowerCount(accountInfo.getFollowerCount());
            account.setLastSyncAt(Instant.now());
        } else {
            // Create new account
            account = SocialAccount.builder()
                    .organizationId(organizationId)
                    .platform(request.getPlatform())
                    .accountType(accountInfo.getAccountType())
                    .accountId(accountInfo.getAccountId())
                    .accountName(accountInfo.getName())
                    .accountHandle(accountInfo.getHandle())
                    .profileImageUrl(accountInfo.getProfileImageUrl())
                    .accessToken(encryptionService.encrypt(tokens.getAccessToken()))
                    .refreshToken(tokens.getRefreshToken() != null ?
                            encryptionService.encrypt(tokens.getRefreshToken()) : null)
                    .tokenExpiresAt(tokens.getExpiresAt())
                    .scopes(tokens.getScopes())
                    .isActive(true)
                    .followerCount(accountInfo.getFollowerCount())
                    .connectedBy(userId)
                    .lastSyncAt(Instant.now())
                    .build();
        }

        account = socialAccountRepository.save(account);

        auditService.log("SOCIAL_ACCOUNT_CONNECTED", "social_accounts", account.getId(),
                Map.of("platform", request.getPlatform(), "accountId", accountInfo.getAccountId()));

        log.info("Connected social account {} ({}) for org {}",
                accountInfo.getAccountId(), request.getPlatform(), organizationId);

        return mapToResponse(account);
    }

    /**
     * Disconnect a social account.
     */
    @Transactional
    public void disconnectAccount(UUID organizationId, UUID accountId) {
        SocialAccount account = socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));

        account.setIsActive(false);
        account.setAccessToken(null);
        account.setRefreshToken(null);
        socialAccountRepository.save(account);

        auditService.log("SOCIAL_ACCOUNT_DISCONNECTED", "social_accounts", accountId,
                Map.of("platform", account.getPlatform()));

        log.info("Disconnected social account {} for org {}", accountId, organizationId);
    }

    /**
     * Refresh token for an account.
     */
    @Transactional
    public SocialAccountDto.TokenRefreshResponse refreshToken(UUID accountId) {
        SocialAccount account = socialAccountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));

        if (account.getRefreshToken() == null) {
            return SocialAccountDto.TokenRefreshResponse.builder()
                    .accountId(accountId)
                    .platform(account.getPlatform())
                    .success(false)
                    .errorMessage("No refresh token available")
                    .build();
        }

        try {
            String decryptedRefreshToken = encryptionService.decrypt(account.getRefreshToken());
            OAuthTokenResponse newTokens = refreshAccessToken(account.getPlatform(), decryptedRefreshToken);

            account.setAccessToken(encryptionService.encrypt(newTokens.getAccessToken()));
            if (newTokens.getRefreshToken() != null) {
                account.setRefreshToken(encryptionService.encrypt(newTokens.getRefreshToken()));
            }
            account.setTokenExpiresAt(newTokens.getExpiresAt());
            socialAccountRepository.save(account);

            log.info("Refreshed token for account {} ({})", accountId, account.getPlatform());

            return SocialAccountDto.TokenRefreshResponse.builder()
                    .accountId(accountId)
                    .platform(account.getPlatform())
                    .success(true)
                    .newExpiresAt(newTokens.getExpiresAt())
                    .build();
        } catch (Exception e) {
            log.error("Failed to refresh token for account {}", accountId, e);
            return SocialAccountDto.TokenRefreshResponse.builder()
                    .accountId(accountId)
                    .platform(account.getPlatform())
                    .success(false)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    /**
     * Get account health status.
     */
    @Transactional(readOnly = true)
    public List<SocialAccountDto.AccountHealthResponse> getAccountHealth(UUID organizationId) {
        return socialAccountRepository.findByOrganizationIdAndIsActiveTrue(organizationId).stream()
                .map(account -> {
                    String status = "healthy";
                    Long daysUntilExpiry = null;

                    if (account.getTokenExpiresAt() != null) {
                        daysUntilExpiry = ChronoUnit.DAYS.between(Instant.now(), account.getTokenExpiresAt());
                        if (daysUntilExpiry <= 0) {
                            status = "expired";
                        } else if (daysUntilExpiry <= 7) {
                            status = "expiring_soon";
                        }
                    }

                    return SocialAccountDto.AccountHealthResponse.builder()
                            .accountId(account.getId())
                            .platform(account.getPlatform())
                            .accountName(account.getAccountName())
                            .status(status)
                            .tokenExpiresAt(account.getTokenExpiresAt())
                            .daysUntilExpiry(daysUntilExpiry)
                            .lastSyncAt(account.getLastSyncAt())
                            .build();
                })
                .toList();
    }

    /**
     * Get decrypted access token for a social account.
     * Used internally by other services to make API calls.
     */
    @Transactional(readOnly = true)
    public String getAccessToken(UUID accountId) {
        SocialAccount account = socialAccountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));

        if (!account.getIsActive()) {
            throw new BusinessException("ACCOUNT_INACTIVE", "Social account is not active");
        }

        if (account.isTokenExpired()) {
            throw new BusinessException("TOKEN_EXPIRED", "Access token has expired. Please reconnect.");
        }

        return encryptionService.decrypt(account.getAccessToken());
    }

    /**
     * Scheduled task to refresh tokens before expiry.
     * Runs every hour.
     */
    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void refreshExpiringTokens() {
        Instant threshold = Instant.now().plus(24, ChronoUnit.HOURS);
        List<SocialAccount> expiringAccounts = socialAccountRepository.findAccountsNeedingTokenRefresh(threshold);

        for (SocialAccount account : expiringAccounts) {
            try {
                refreshToken(account.getId());
            } catch (Exception e) {
                log.error("Failed to auto-refresh token for account {}", account.getId(), e);
            }
        }

        if (!expiringAccounts.isEmpty()) {
            log.info("Auto-refreshed {} expiring tokens", expiringAccounts.size());
        }
    }

    // ==================== Private Helper Methods ====================

    private SocialAccountDto.Response mapToResponse(SocialAccount account) {
        boolean needsReconnect = !account.getIsActive() ||
                (account.getTokenExpiresAt() != null && account.isTokenExpired());

        return SocialAccountDto.Response.builder()
                .id(account.getId())
                .platform(account.getPlatform())
                .accountType(account.getAccountType())
                .accountId(account.getAccountId())
                .accountName(account.getAccountName())
                .accountHandle(account.getAccountHandle())
                .profileImageUrl(account.getProfileImageUrl())
                .isActive(account.getIsActive())
                .needsReconnect(needsReconnect)
                .tokenExpiresAt(account.getTokenExpiresAt())
                .lastSyncAt(account.getLastSyncAt())
                .followerCount(account.getFollowerCount())
                .scopes(account.getScopes())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }

    private void validatePlatform(String platform) {
        List<String> validPlatforms = List.of("linkedin", "twitter", "facebook", "instagram");
        if (!validPlatforms.contains(platform.toLowerCase())) {
            throw new BusinessException("INVALID_PLATFORM",
                    "Invalid platform. Supported: " + String.join(", ", validPlatforms));
        }
    }

    private String generateOAuthState(UUID organizationId, String platform) {
        return Base64.getEncoder().encodeToString(
                (organizationId.toString() + ":" + platform + ":" + UUID.randomUUID()).getBytes());
    }

    private String buildAuthorizationUrl(String platform, String state) {
        DistributionProperties.OAuth.Platform config = getPlatformConfig(platform);

        return switch (platform.toLowerCase()) {
            case "linkedin" -> String.format(
                    "https://www.linkedin.com/oauth/v2/authorization?response_type=code&client_id=%s&redirect_uri=%s&state=%s&scope=%s",
                    config.getClientId(), config.getRedirectUri(), state, config.getScopes());
            case "twitter" -> String.format(
                    "https://twitter.com/i/oauth2/authorize?response_type=code&client_id=%s&redirect_uri=%s&state=%s&scope=%s&code_challenge=challenge&code_challenge_method=plain",
                    config.getClientId(), config.getRedirectUri(), state, config.getScopes());
            case "facebook", "instagram" -> String.format(
                    "https://www.facebook.com/v18.0/dialog/oauth?client_id=%s&redirect_uri=%s&state=%s&scope=%s",
                    config.getClientId(), config.getRedirectUri(), state, config.getScopes());
            default -> throw new BusinessException("UNSUPPORTED_PLATFORM", "Platform not supported: " + platform);
        };
    }

    private DistributionProperties.OAuth.Platform getPlatformConfig(String platform) {
        return switch (platform.toLowerCase()) {
            case "linkedin" -> properties.getOauth().getLinkedin();
            case "twitter" -> properties.getOauth().getTwitter();
            case "facebook" -> properties.getOauth().getFacebook();
            case "instagram" -> properties.getOauth().getInstagram();
            default -> throw new BusinessException("UNSUPPORTED_PLATFORM", "Platform not supported: " + platform);
        };
    }

    /**
     * Exchange authorization code for tokens.
     * In production, this would make actual API calls to the OAuth providers.
     */
    private OAuthTokenResponse exchangeCodeForTokens(String platform, String code, String redirectUri) {
        // Implementation would call platform-specific OAuth endpoints
        // For now, return mock data structure
        log.info("Exchanging OAuth code for tokens on {}", platform);

        return OAuthTokenResponse.builder()
                .accessToken("mock_access_token_" + UUID.randomUUID())
                .refreshToken("mock_refresh_token_" + UUID.randomUUID())
                .expiresAt(Instant.now().plus(60, ChronoUnit.DAYS))
                .scopes(List.of("read", "write"))
                .build();
    }

    /**
     * Fetch account info from platform using access token.
     */
    private PlatformAccountInfo fetchAccountInfo(String platform, String accessToken) {
        // Implementation would call platform-specific API endpoints
        log.info("Fetching account info from {}", platform);

        return PlatformAccountInfo.builder()
                .accountId("platform_account_" + UUID.randomUUID().toString().substring(0, 8))
                .accountType("personal")
                .name("Connected Account")
                .handle("@connected_account")
                .profileImageUrl("https://via.placeholder.com/150")
                .followerCount(1000)
                .build();
    }

    /**
     * Refresh access token using refresh token.
     */
    private OAuthTokenResponse refreshAccessToken(String platform, String refreshToken) {
        // Implementation would call platform-specific token refresh endpoints
        log.info("Refreshing access token for {}", platform);

        return OAuthTokenResponse.builder()
                .accessToken("refreshed_access_token_" + UUID.randomUUID())
                .refreshToken(refreshToken) // Some platforms issue new refresh token
                .expiresAt(Instant.now().plus(60, ChronoUnit.DAYS))
                .scopes(List.of("read", "write"))
                .build();
    }

    // Inner classes for OAuth data
    @lombok.Data
    @lombok.Builder
    private static class OAuthTokenResponse {
        private String accessToken;
        private String refreshToken;
        private Instant expiresAt;
        private List<String> scopes;
    }

    @lombok.Data
    @lombok.Builder
    private static class PlatformAccountInfo {
        private String accountId;
        private String accountType;
        private String name;
        private String handle;
        private String profileImageUrl;
        private int followerCount;
    }
}
