package com.growlyt.module.external.service;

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
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service for Extended Social Platforms (BE-345).
 * Handles YouTube, TikTok, Pinterest, and Threads connections.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExtendedSocialService {

    private final ExtendedSocialAccountRepository accountRepository;
    private final TokenEncryptionService encryptionService;
    private final AuditService auditService;

    // Platform clients
    private final YouTubeClient youTubeClient;
    private final TikTokClient tikTokClient;
    private final PinterestClient pinterestClient;
    private final ThreadsClient threadsClient;

    // OAuth state storage (in production, use Redis)
    private final Map<String, OAuthStateData> oauthStates = new ConcurrentHashMap<>();

    /**
     * Get all extended social accounts for organization.
     */
    @Transactional(readOnly = true)
    public List<ExtendedSocialAccountDto.Response> getAccounts(UUID organizationId) {
        return accountRepository.findByOrganizationId(organizationId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Get active accounts for organization.
     */
    @Transactional(readOnly = true)
    public List<ExtendedSocialAccountDto.Response> getActiveAccounts(UUID organizationId) {
        return accountRepository.findByOrganizationIdAndIsActiveTrue(organizationId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Get accounts by platform.
     */
    @Transactional(readOnly = true)
    public List<ExtendedSocialAccountDto.Response> getAccountsByPlatform(UUID organizationId, String platform) {
        return accountRepository.findByOrganizationIdAndPlatformAndIsActiveTrue(organizationId, platform)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Get a specific account.
     */
    @Transactional(readOnly = true)
    public ExtendedSocialAccountDto.Response getAccount(UUID organizationId, UUID accountId) {
        ExtendedSocialAccount account = accountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Extended social account not found"));
        return mapToResponse(account);
    }

    /**
     * Get accounts summary.
     */
    @Transactional(readOnly = true)
    public ExtendedSocialAccountDto.AccountsSummary getAccountsSummary(UUID organizationId) {
        List<ExtendedSocialAccount> accounts = accountRepository.findByOrganizationId(organizationId);

        long activeCount = accounts.stream().filter(ExtendedSocialAccount::getIsActive).count();
        long needsAttention = accounts.stream()
                .filter(a -> a.getIsActive() && a.needsTokenRefresh())
                .count();
        long totalFollowers = accountRepository.getTotalFollowers(organizationId);

        Map<String, Integer> byPlatform = accounts.stream()
                .filter(ExtendedSocialAccount::getIsActive)
                .collect(Collectors.groupingBy(
                        ExtendedSocialAccount::getPlatform,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        return ExtendedSocialAccountDto.AccountsSummary.builder()
                .totalAccounts(accounts.size())
                .activeAccounts((int) activeCount)
                .needsAttention((int) needsAttention)
                .totalFollowers(totalFollowers)
                .byPlatform(byPlatform)
                .build();
    }

    /**
     * Initiate OAuth connection for a platform.
     */
    @Transactional
    public ExtendedSocialAccountDto.AuthorizationUrl initiateConnection(
            UUID organizationId,
            String platform,
            ExtendedSocialAccountDto.ConnectRequest request,
            UUID userId) {

        ExtendedSocialClient client = getClient(platform);

        // Generate state for CSRF protection
        String state = UUID.randomUUID().toString();
        String[] scopes = request.getScopes() != null ?
                request.getScopes().toArray(new String[0]) : new String[0];

        ExtendedSocialAccountDto.AuthorizationUrl authUrl =
                client.getAuthorizationUrl(request.getRedirectUrl(), state, scopes);

        // Store state for callback verification
        oauthStates.put(state, new OAuthStateData(
                organizationId,
                userId,
                platform,
                request.getRedirectUrl(),
                Instant.now().plus(10, ChronoUnit.MINUTES)
        ));

        log.info("Initiated {} OAuth connection for org: {}", platform, organizationId);
        return authUrl;
    }

    /**
     * Handle OAuth callback.
     */
    @Transactional
    public ExtendedSocialAccountDto.Response handleCallback(
            String platform,
            ExtendedSocialAccountDto.OAuthCallbackRequest request) {

        if (request.getError() != null) {
            log.warn("OAuth error for {}: {} - {}", platform, request.getError(), request.getErrorDescription());
            throw new BusinessException("OAuth authorization failed: " + request.getErrorDescription());
        }

        // Verify state
        OAuthStateData stateData = oauthStates.remove(request.getState());
        if (stateData == null || stateData.expiresAt.isBefore(Instant.now())) {
            throw new BusinessException("Invalid or expired OAuth state");
        }

        if (!platform.equalsIgnoreCase(stateData.platform)) {
            throw new BusinessException("Platform mismatch in OAuth callback");
        }

        ExtendedSocialClient client = getClient(platform);

        // Exchange code for tokens
        ExtendedSocialClient.TokenResponse tokenResponse =
                client.exchangeCodeForTokens(request.getCode(), stateData.redirectUrl);

        // Get profile info
        ExtendedSocialClient.ProfileInfo profile = client.getProfile(tokenResponse.accessToken());

        // Check for duplicate
        if (accountRepository.existsByOrganizationIdAndPlatformAndPlatformUserId(
                stateData.organizationId, platform, profile.platformUserId())) {
            throw new ConflictException("This " + platform + " account is already connected");
        }

        // Create account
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
                        Arrays.asList(tokenResponse.scope().split("[,\\s]+")) : new ArrayList<>())
                .isActive(true)
                .isVerified(true)
                .lastVerifiedAt(Instant.now())
                .connectedBy(stateData.userId)
                .build();

        // Set platform-specific fields
        setPlatformSpecificFields(account, platform, profile);

        ExtendedSocialAccount saved = accountRepository.save(account);

        // Get initial stats
        refreshAccountStats(stateData.organizationId, saved.getId());

        log.info("Connected {} account {} for org: {}", platform, profile.handle(), stateData.organizationId);
        auditService.logAction("SOCIAL_ACCOUNT_CONNECTED", stateData.organizationId,
                Map.of("platform", platform, "accountId", saved.getId().toString()));

        return mapToResponse(saved);
    }

    /**
     * Disconnect an account.
     */
    @Transactional
    public ExtendedSocialAccountDto.DisconnectResponse disconnectAccount(UUID organizationId, UUID accountId) {
        ExtendedSocialAccount account = accountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Extended social account not found"));

        String platform = account.getPlatform();
        String accountName = account.getAccountName();

        // Mark as inactive (soft delete for audit trail)
        account.setIsActive(false);
        account.setAccessToken(null);
        account.setRefreshToken(null);
        accountRepository.save(account);

        log.info("Disconnected {} account {} for org: {}", platform, accountId, organizationId);
        auditService.logAction("SOCIAL_ACCOUNT_DISCONNECTED", organizationId,
                Map.of("platform", platform, "accountId", accountId.toString()));

        return ExtendedSocialAccountDto.DisconnectResponse.builder()
                .accountId(accountId)
                .platform(platform)
                .accountName(accountName)
                .disconnected(true)
                .disconnectedAt(Instant.now())
                .build();
    }

    /**
     * Refresh account statistics.
     */
    @Transactional
    public ExtendedSocialAccountDto.RefreshStatsResponse refreshAccountStats(UUID organizationId, UUID accountId) {
        ExtendedSocialAccount account = accountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Extended social account not found"));

        if (!account.getIsActive()) {
            throw new BusinessException("Cannot refresh stats for inactive account");
        }

        ExtendedSocialClient client = getClient(account.getPlatform());

        // Refresh token if needed
        if (account.needsTokenRefresh() && account.getRefreshToken() != null) {
            refreshToken(account, client);
        }

        String accessToken = encryptionService.decrypt(account.getAccessToken());
        ExtendedSocialClient.AccountStats stats = client.getStats(accessToken, account.getPlatformUserId());

        account.setFollowerCount(stats.followerCount());
        account.setFollowingCount(stats.followingCount());
        account.setPostCount(stats.postCount());
        account.setStatsUpdatedAt(Instant.now());

        // Store additional stats in metadata
        if (stats.additionalStats() != null && !stats.additionalStats().isEmpty()) {
            Map<String, Object> metadata = new HashMap<>(account.getMetadata());
            metadata.put("stats", stats.additionalStats());
            account.setMetadata(metadata);
        }

        accountRepository.save(account);

        log.debug("Refreshed stats for {} account: {}", account.getPlatform(), accountId);

        return ExtendedSocialAccountDto.RefreshStatsResponse.builder()
                .accountId(accountId)
                .platform(account.getPlatform())
                .followerCount(stats.followerCount())
                .followingCount(stats.followingCount())
                .postCount(stats.postCount())
                .updatedAt(Instant.now())
                .additionalStats(stats.additionalStats())
                .build();
    }

    /**
     * Verify account connection.
     */
    @Transactional
    public boolean verifyConnection(UUID organizationId, UUID accountId) {
        ExtendedSocialAccount account = accountRepository.findByOrganizationIdAndId(organizationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Extended social account not found"));

        ExtendedSocialClient client = getClient(account.getPlatform());

        // Refresh token if needed
        if (account.needsTokenRefresh() && account.getRefreshToken() != null) {
            refreshToken(account, client);
        }

        String accessToken = encryptionService.decrypt(account.getAccessToken());
        boolean valid = client.verifyConnection(accessToken);

        account.setIsVerified(valid);
        account.setLastVerifiedAt(Instant.now());
        if (!valid) {
            account.setErrorMessage("Connection verification failed");
        } else {
            account.setErrorMessage(null);
        }

        accountRepository.save(account);
        return valid;
    }

    /**
     * Scheduled task to refresh tokens nearing expiration.
     */
    @Scheduled(fixedRate = 3600000) // Every hour
    @Transactional
    public void refreshExpiringTokens() {
        Instant threshold = Instant.now().plus(1, ChronoUnit.HOURS);
        List<ExtendedSocialAccount> accounts = accountRepository.findAccountsNeedingTokenRefresh(threshold);

        for (ExtendedSocialAccount account : accounts) {
            try {
                if (account.getRefreshToken() != null) {
                    ExtendedSocialClient client = getClient(account.getPlatform());
                    refreshToken(account, client);
                    log.debug("Refreshed token for {} account: {}", account.getPlatform(), account.getId());
                }
            } catch (Exception e) {
                log.error("Failed to refresh token for {} account: {}",
                        account.getPlatform(), account.getId(), e);
                account.setErrorMessage("Token refresh failed: " + e.getMessage());
                accountRepository.save(account);
            }
        }
    }

    /**
     * Clean up expired OAuth states.
     */
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void cleanupExpiredStates() {
        Instant now = Instant.now();
        oauthStates.entrySet().removeIf(entry -> entry.getValue().expiresAt.isBefore(now));
    }

    // ===== Private Helper Methods =====

    private ExtendedSocialClient getClient(String platform) {
        return switch (platform.toLowerCase()) {
            case "youtube" -> youTubeClient;
            case "tiktok" -> tikTokClient;
            case "pinterest" -> pinterestClient;
            case "threads" -> threadsClient;
            default -> throw new BusinessException("Unsupported platform: " + platform);
        };
    }

    private void refreshToken(ExtendedSocialAccount account, ExtendedSocialClient client) {
        String refreshToken = encryptionService.decrypt(account.getRefreshToken());
        ExtendedSocialClient.TokenResponse newTokens = client.refreshToken(refreshToken);

        account.setAccessToken(encryptionService.encrypt(newTokens.accessToken()));
        if (newTokens.refreshToken() != null && !newTokens.refreshToken().equals(refreshToken)) {
            account.setRefreshToken(encryptionService.encrypt(newTokens.refreshToken()));
        }
        if (newTokens.expiresIn() != null) {
            account.setTokenExpiresAt(Instant.now().plusSeconds(newTokens.expiresIn()));
        }

        accountRepository.save(account);
    }

    private void setPlatformSpecificFields(ExtendedSocialAccount account, String platform, ExtendedSocialClient.ProfileInfo profile) {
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
            case "threads" -> {
                // No additional platform-specific fields for Threads
            }
        }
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
                    .canPostCommunity(false) // Requires specific eligibility
                    .canReadAnalytics(scopes.stream().anyMatch(s -> s.contains("analytics")))
                    .canManagePlaylists(scopes.stream().anyMatch(s -> s.contains("readonly") || s.contains("upload")))
                    .build();
            case "tiktok" -> ExtendedSocialAccountDto.PlatformCapabilities.builder()
                    .canPostVideo(scopes.stream().anyMatch(s -> s.contains("upload")))
                    .canReadComments(scopes.stream().anyMatch(s -> s.contains("video.list")))
                    .canAccessSounds(false) // Limited API access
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

        // Add stats from metadata
        if (account.getMetadata() != null && account.getMetadata().containsKey("stats")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> stats = (Map<String, Object>) account.getMetadata().get("stats");

            if (stats != null) {
                switch (account.getPlatform().toLowerCase()) {
                    case "youtube" -> builder
                            .youtubeViewCount(toLong(stats.get("viewCount")))
                            .youtubeSubscriberCount((long) account.getFollowerCount())
                            .youtubeVideoCount((long) account.getPostCount());
                    case "tiktok" -> builder
                            .tiktokLikeCount(toLong(stats.get("likesCount")))
                            .tiktokVideoCount((long) account.getPostCount());
                    case "pinterest" -> builder
                            .pinterestMonthlyViews(toLong(stats.get("monthlyViews")))
                            .pinterestPinCount((long) account.getPostCount());
                }
            }
        }

        return builder.build();
    }

    private Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Long) return (Long) value;
        if (value instanceof Integer) return ((Integer) value).longValue();
        if (value instanceof String) return Long.parseLong((String) value);
        return null;
    }

    /**
     * OAuth state data for callback verification.
     */
    private record OAuthStateData(
            UUID organizationId,
            UUID userId,
            String platform,
            String redirectUrl,
            Instant expiresAt
    ) {}
}
