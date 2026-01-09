package com.growlyt.module.external.service.integration;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.distribution.config.TokenEncryptionService;
import com.growlyt.module.external.dto.ExtendedSocialAccountDto;
import com.growlyt.module.external.entity.ExtendedSocialAccount;
import com.growlyt.module.external.repository.ExtendedSocialAccountRepository;
import com.growlyt.module.external.service.social.*;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Extended Social Platform OAuth Integration Service (INT-163).
 * Handles OAuth flows for YouTube, TikTok, and Pinterest.
 * Provides unified interface for social platform authentication.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExtendedSocialOAuthService {

    private final ExtendedSocialAccountRepository accountRepository;
    private final TokenEncryptionService encryptionService;
    private final AuditService auditService;

    // Platform clients
    private final YouTubeClient youTubeClient;
    private final TikTokClient tikTokClient;
    private final PinterestClient pinterestClient;
    private final ThreadsClient threadsClient;

    // OAuth state storage
    private final Map<String, OAuthStateData> oauthStates = new ConcurrentHashMap<>();

    // Supported platforms configuration
    private static final Map<String, PlatformConfig> PLATFORM_CONFIGS = Map.of(
            "youtube", new PlatformConfig(
                    "YouTube",
                    "Google OAuth 2.0",
                    List.of("https://www.googleapis.com/auth/youtube.readonly",
                            "https://www.googleapis.com/auth/youtube.upload",
                            "https://www.googleapis.com/auth/yt-analytics.readonly"),
                    "Video uploads, channel management, analytics"
            ),
            "tiktok", new PlatformConfig(
                    "TikTok",
                    "TikTok OAuth 2.0",
                    List.of("user.info.basic", "user.info.profile", "user.info.stats",
                            "video.list", "video.upload"),
                    "Video uploads, profile access, analytics"
            ),
            "pinterest", new PlatformConfig(
                    "Pinterest",
                    "Pinterest OAuth 2.0",
                    List.of("boards:read", "boards:write", "pins:read",
                            "pins:write", "user_accounts:read"),
                    "Pin creation, board management, analytics"
            ),
            "threads", new PlatformConfig(
                    "Threads",
                    "Meta OAuth 2.0",
                    List.of("threads_basic", "threads_content_publish",
                            "threads_manage_insights", "threads_manage_replies"),
                    "Post creation, engagement tracking"
            )
    );

    // ==================== OAuth Flow Management ====================

    /**
     * Get supported platforms with their configuration.
     */
    public List<ExtendedSocialAccountDto.PlatformInfo> getSupportedPlatforms() {
        return PLATFORM_CONFIGS.entrySet().stream()
                .map(entry -> ExtendedSocialAccountDto.PlatformInfo.builder()
                        .platform(entry.getKey())
                        .displayName(entry.getValue().displayName)
                        .authType(entry.getValue().authType)
                        .defaultScopes(entry.getValue().defaultScopes)
                        .capabilities(entry.getValue().capabilities)
                        .build())
                .toList();
    }

    /**
     * Initiate OAuth connection for a platform.
     */
    @Transactional
    public ExtendedSocialAccountDto.AuthorizationUrl initiateOAuth(
            UUID organizationId,
            String platform,
            ExtendedSocialAccountDto.ConnectRequest request,
            UUID userId) {

        validatePlatform(platform);

        ExtendedSocialClient client = getClient(platform);
        String state = UUID.randomUUID().toString();

        String[] scopes = request.getScopes() != null && !request.getScopes().isEmpty() ?
                request.getScopes().toArray(new String[0]) :
                PLATFORM_CONFIGS.get(platform.toLowerCase()).defaultScopes.toArray(new String[0]);

        ExtendedSocialAccountDto.AuthorizationUrl authUrl =
                client.getAuthorizationUrl(request.getRedirectUrl(), state, scopes);

        // Store state for callback verification
        oauthStates.put(state, new OAuthStateData(
                organizationId,
                userId,
                platform.toLowerCase(),
                request.getRedirectUrl(),
                List.of(scopes),
                Instant.now().plus(10, ChronoUnit.MINUTES)
        ));

        log.info("Initiated OAuth for {} (org: {})", platform, organizationId);

        return authUrl;
    }

    /**
     * Handle OAuth callback and complete connection.
     */
    @Transactional
    public ExtendedSocialAccountDto.Response handleOAuthCallback(
            String platform,
            ExtendedSocialAccountDto.OAuthCallbackRequest request) {

        if (request.getError() != null) {
            log.warn("OAuth error for {}: {} - {}",
                    platform, request.getError(), request.getErrorDescription());
            throw new BusinessException("OAuth authorization failed: " + request.getErrorDescription());
        }

        // Verify state
        OAuthStateData stateData = oauthStates.remove(request.getState());
        if (stateData == null) {
            throw new BusinessException("Invalid OAuth state - authorization may have expired");
        }
        if (stateData.expiresAt.isBefore(Instant.now())) {
            throw new BusinessException("OAuth authorization expired. Please try again.");
        }
        if (!platform.equalsIgnoreCase(stateData.platform)) {
            throw new BusinessException("Platform mismatch in OAuth callback");
        }

        ExtendedSocialClient client = getClient(platform);

        // Exchange code for tokens
        ExtendedSocialClient.TokenResponse tokenResponse =
                client.exchangeCodeForTokens(request.getCode(), stateData.redirectUrl);

        // Get profile information
        ExtendedSocialClient.ProfileInfo profile = client.getProfile(tokenResponse.accessToken());

        // Check for duplicate account
        if (accountRepository.existsByOrganizationIdAndPlatformAndPlatformUserId(
                stateData.organizationId, platform.toLowerCase(), profile.platformUserId())) {
            throw new ConflictException("This " + platform + " account is already connected to your organization");
        }

        // Create the account record
        ExtendedSocialAccount account = ExtendedSocialAccount.builder()
                .organizationId(stateData.organizationId)
                .platform(platform.toLowerCase())
                .platformUserId(profile.platformUserId())
                .accountName(profile.displayName())
                .accountHandle(profile.handle())
                .profileImageUrl(profile.profileImageUrl())
                .accessToken(encryptionService.encrypt(tokenResponse.accessToken()))
                .refreshToken(tokenResponse.refreshToken() != null ?
                        encryptionService.encrypt(tokenResponse.refreshToken()) : null)
                .tokenExpiresAt(tokenResponse.expiresIn() != null ?
                        Instant.now().plusSeconds(tokenResponse.expiresIn()) : null)
                .scopes(tokenResponse.scope() != null ?
                        Arrays.asList(tokenResponse.scope().split("[,\\s]+")) : stateData.requestedScopes)
                .isActive(true)
                .isVerified(true)
                .lastVerifiedAt(Instant.now())
                .connectedBy(stateData.userId)
                .metadata(profile.additionalData() != null ? profile.additionalData() : Map.of())
                .build();

        // Set platform-specific fields
        setPlatformSpecificFields(account, platform, profile);

        ExtendedSocialAccount saved = accountRepository.save(account);

        // Get initial stats
        try {
            ExtendedSocialClient.AccountStats stats =
                    client.getStats(tokenResponse.accessToken(), profile.platformUserId());
            updateAccountStats(saved, stats);
        } catch (Exception e) {
            log.warn("Failed to get initial stats for {} account: {}", platform, e.getMessage());
        }

        log.info("Connected {} account {} for org: {}",
                platform, profile.handle(), stateData.organizationId);

        auditService.logAction("SOCIAL_PLATFORM_CONNECTED", stateData.organizationId,
                Map.of("platform", platform,
                        "accountId", saved.getId().toString(),
                        "accountHandle", profile.handle()));

        return mapToResponse(saved);
    }

    /**
     * Manually refresh OAuth token.
     */
    @Transactional
    public ExtendedSocialAccountDto.TokenRefreshResponse refreshAccountToken(
            UUID organizationId,
            UUID accountId) {

        ExtendedSocialAccount account = accountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));

        if (account.getRefreshToken() == null) {
            throw new BusinessException("Account does not have a refresh token. Reconnection required.");
        }

        ExtendedSocialClient client = getClient(account.getPlatform());
        String decryptedRefreshToken = encryptionService.decrypt(account.getRefreshToken());

        try {
            ExtendedSocialClient.TokenResponse newTokens = client.refreshToken(decryptedRefreshToken);

            account.setAccessToken(encryptionService.encrypt(newTokens.accessToken()));
            if (newTokens.refreshToken() != null && !newTokens.refreshToken().equals(decryptedRefreshToken)) {
                account.setRefreshToken(encryptionService.encrypt(newTokens.refreshToken()));
            }
            if (newTokens.expiresIn() != null) {
                account.setTokenExpiresAt(Instant.now().plusSeconds(newTokens.expiresIn()));
            }
            account.setErrorMessage(null);

            accountRepository.save(account);

            log.info("Refreshed token for {} account: {}", account.getPlatform(), accountId);

            return ExtendedSocialAccountDto.TokenRefreshResponse.builder()
                    .accountId(accountId)
                    .platform(account.getPlatform())
                    .success(true)
                    .expiresAt(account.getTokenExpiresAt())
                    .message("Token refreshed successfully")
                    .build();

        } catch (Exception e) {
            log.error("Failed to refresh token for {} account: {}", account.getPlatform(), accountId, e);

            account.setErrorMessage("Token refresh failed: " + e.getMessage());
            accountRepository.save(account);

            return ExtendedSocialAccountDto.TokenRefreshResponse.builder()
                    .accountId(accountId)
                    .platform(account.getPlatform())
                    .success(false)
                    .message("Token refresh failed: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Verify account connection is still valid.
     */
    @Transactional
    public ExtendedSocialAccountDto.VerificationResponse verifyAccountConnection(
            UUID organizationId,
            UUID accountId) {

        ExtendedSocialAccount account = accountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));

        ExtendedSocialClient client = getClient(account.getPlatform());

        // Refresh token if needed
        if (account.needsTokenRefresh() && account.getRefreshToken() != null) {
            ExtendedSocialAccountDto.TokenRefreshResponse refreshResult = refreshAccountToken(organizationId, accountId);
            if (!refreshResult.isSuccess()) {
                return ExtendedSocialAccountDto.VerificationResponse.builder()
                        .accountId(accountId)
                        .platform(account.getPlatform())
                        .isValid(false)
                        .message("Token refresh failed. Reconnection may be required.")
                        .verifiedAt(Instant.now())
                        .build();
            }
            // Reload account after refresh
            account = accountRepository.findById(accountId).orElseThrow();
        }

        String accessToken = encryptionService.decrypt(account.getAccessToken());
        boolean isValid = client.verifyConnection(accessToken);

        account.setIsVerified(isValid);
        account.setLastVerifiedAt(Instant.now());
        if (!isValid) {
            account.setErrorMessage("Connection verification failed");
        } else {
            account.setErrorMessage(null);
        }

        accountRepository.save(account);

        return ExtendedSocialAccountDto.VerificationResponse.builder()
                .accountId(accountId)
                .platform(account.getPlatform())
                .isValid(isValid)
                .message(isValid ? "Connection is valid" : "Connection verification failed")
                .verifiedAt(Instant.now())
                .capabilities(buildCapabilities(account))
                .build();
    }

    /**
     * Get OAuth URL for reconnecting an expired account.
     */
    @Transactional
    public ExtendedSocialAccountDto.AuthorizationUrl getReconnectUrl(
            UUID organizationId,
            UUID accountId,
            String redirectUrl) {

        ExtendedSocialAccount account = accountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));

        ExtendedSocialAccountDto.ConnectRequest request = new ExtendedSocialAccountDto.ConnectRequest();
        request.setRedirectUrl(redirectUrl);
        request.setScopes(account.getScopes());

        return initiateOAuth(organizationId, account.getPlatform(), request, account.getConnectedBy());
    }

    // ==================== Account Management ====================

    /**
     * Disconnect social account.
     */
    @Transactional
    public ExtendedSocialAccountDto.DisconnectResponse disconnectAccount(
            UUID organizationId,
            UUID accountId) {

        ExtendedSocialAccount account = accountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));

        String platform = account.getPlatform();
        String accountName = account.getAccountName();

        // Soft delete - keep for audit trail but remove tokens
        account.setIsActive(false);
        account.setAccessToken(null);
        account.setRefreshToken(null);
        accountRepository.save(account);

        log.info("Disconnected {} account {} for org: {}", platform, accountId, organizationId);

        auditService.logAction("SOCIAL_PLATFORM_DISCONNECTED", organizationId,
                Map.of("platform", platform,
                        "accountId", accountId.toString(),
                        "accountName", accountName != null ? accountName : "Unknown"));

        return ExtendedSocialAccountDto.DisconnectResponse.builder()
                .accountId(accountId)
                .platform(platform)
                .accountName(accountName)
                .disconnected(true)
                .disconnectedAt(Instant.now())
                .build();
    }

    /**
     * Get account with decrypted access token for API calls.
     * Internal use only - never expose tokens externally.
     */
    @Transactional(readOnly = true)
    public String getDecryptedAccessToken(UUID organizationId, UUID accountId) {
        ExtendedSocialAccount account = accountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Social account not found"));

        if (!account.getIsActive()) {
            throw new BusinessException("Account is not active");
        }

        if (account.getAccessToken() == null) {
            throw new BusinessException("Account has no access token. Reconnection required.");
        }

        return encryptionService.decrypt(account.getAccessToken());
    }

    // ==================== Helper Methods ====================

    private void validatePlatform(String platform) {
        if (!PLATFORM_CONFIGS.containsKey(platform.toLowerCase())) {
            throw new BusinessException("Unsupported platform: " + platform +
                    ". Supported platforms: " + PLATFORM_CONFIGS.keySet());
        }
    }

    private ExtendedSocialClient getClient(String platform) {
        return switch (platform.toLowerCase()) {
            case "youtube" -> youTubeClient;
            case "tiktok" -> tikTokClient;
            case "pinterest" -> pinterestClient;
            case "threads" -> threadsClient;
            default -> throw new BusinessException("Unsupported platform: " + platform);
        };
    }

    private void setPlatformSpecificFields(
            ExtendedSocialAccount account,
            String platform,
            ExtendedSocialClient.ProfileInfo profile) {

        Map<String, Object> additionalData = profile.additionalData();
        if (additionalData == null) return;

        switch (platform.toLowerCase()) {
            case "youtube" -> {
                account.setYoutubeChannelId((String) additionalData.get("channelId"));
                account.setYoutubeUploadPlaylistId((String) additionalData.get("uploadPlaylistId"));
            }
            case "tiktok" -> {
                account.setTiktokOpenId((String) additionalData.get("openId"));
            }
            case "pinterest" -> {
                // Board IDs would be fetched separately
            }
        }
    }

    private void updateAccountStats(ExtendedSocialAccount account, ExtendedSocialClient.AccountStats stats) {
        account.setFollowerCount(stats.followerCount());
        account.setFollowingCount(stats.followingCount());
        account.setPostCount(stats.postCount());
        account.setStatsUpdatedAt(Instant.now());

        if (stats.additionalStats() != null && !stats.additionalStats().isEmpty()) {
            Map<String, Object> metadata = new HashMap<>(account.getMetadata() != null ? account.getMetadata() : Map.of());
            metadata.put("stats", stats.additionalStats());
            account.setMetadata(metadata);
        }

        accountRepository.save(account);
    }

    private ExtendedSocialAccountDto.Response mapToResponse(ExtendedSocialAccount account) {
        return ExtendedSocialAccountDto.Response.builder()
                .id(account.getId())
                .platform(account.getPlatform())
                .platformUserId(account.getPlatformUserId())
                .accountName(account.getAccountName())
                .accountHandle(account.getAccountHandle())
                .profileImageUrl(account.getProfileImageUrl())
                .isActive(account.getIsActive())
                .isVerified(account.getIsVerified())
                .lastVerifiedAt(account.getLastVerifiedAt())
                .errorMessage(account.getErrorMessage())
                .followerCount(account.getFollowerCount())
                .followingCount(account.getFollowingCount())
                .postCount(account.getPostCount())
                .statsUpdatedAt(account.getStatsUpdatedAt())
                .connectedAt(account.getCreatedAt())
                .scopes(account.getScopes())
                .capabilities(buildCapabilities(account))
                .platformData(buildPlatformData(account))
                .build();
    }

    private ExtendedSocialAccountDto.PlatformCapabilities buildCapabilities(ExtendedSocialAccount account) {
        List<String> scopes = account.getScopes() != null ? account.getScopes() : List.of();

        return switch (account.getPlatform().toLowerCase()) {
            case "youtube" -> ExtendedSocialAccountDto.PlatformCapabilities.builder()
                    .canUploadVideo(scopes.stream().anyMatch(s -> s.contains("upload")))
                    .canPostCommunity(false)
                    .canReadAnalytics(scopes.stream().anyMatch(s -> s.contains("analytics")))
                    .canManagePlaylists(scopes.stream().anyMatch(s -> s.contains("readonly") || s.contains("upload")))
                    .build();
            case "tiktok" -> ExtendedSocialAccountDto.PlatformCapabilities.builder()
                    .canPostVideo(scopes.stream().anyMatch(s -> s.contains("upload")))
                    .canReadComments(scopes.stream().anyMatch(s -> s.contains("video.list")))
                    .canAccessSounds(false)
                    .build();
            case "pinterest" -> ExtendedSocialAccountDto.PlatformCapabilities.builder()
                    .canCreatePins(scopes.stream().anyMatch(s -> s.contains("pins:write")))
                    .canCreateIdeaPins(scopes.stream().anyMatch(s -> s.contains("pins:write")))
                    .canManageBoards(scopes.stream().anyMatch(s -> s.contains("boards:write")))
                    .canAccessRichPins(true)
                    .build();
            case "threads" -> ExtendedSocialAccountDto.PlatformCapabilities.builder()
                    .canPostText(scopes.stream().anyMatch(s -> s.contains("publish")))
                    .canPostImages(scopes.stream().anyMatch(s -> s.contains("publish")))
                    .canQuotePost(scopes.stream().anyMatch(s -> s.contains("publish")))
                    .canReadReplies(scopes.stream().anyMatch(s -> s.contains("replies")))
                    .build();
            default -> ExtendedSocialAccountDto.PlatformCapabilities.builder().build();
        };
    }

    private ExtendedSocialAccountDto.PlatformSpecificData buildPlatformData(ExtendedSocialAccount account) {
        ExtendedSocialAccountDto.PlatformSpecificData.PlatformSpecificDataBuilder builder =
                ExtendedSocialAccountDto.PlatformSpecificData.builder();

        switch (account.getPlatform().toLowerCase()) {
            case "youtube" -> builder
                    .youtubeChannelId(account.getYoutubeChannelId())
                    .youtubeUploadPlaylistId(account.getYoutubeUploadPlaylistId());
            case "tiktok" -> builder
                    .tiktokOpenId(account.getTiktokOpenId());
            case "pinterest" -> builder
                    .pinterestBoardIds(account.getPinterestBoardIds());
        }

        return builder.build();
    }

    // ==================== Inner Classes ====================

    private record OAuthStateData(
            UUID organizationId,
            UUID userId,
            String platform,
            String redirectUrl,
            List<String> requestedScopes,
            Instant expiresAt
    ) {}

    private record PlatformConfig(
            String displayName,
            String authType,
            List<String> defaultScopes,
            String capabilities
    ) {}
}
