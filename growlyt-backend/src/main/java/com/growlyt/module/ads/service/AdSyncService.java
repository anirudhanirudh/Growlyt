package com.growlyt.module.ads.service;

import com.growlyt.module.ads.dto.AdSyncResult;
import com.growlyt.module.ads.dto.OAuthCallbackResult;
import com.growlyt.module.ads.dto.OAuthUrlResponse;
import com.growlyt.module.ads.dto.PlatformSyncStatus;
import com.growlyt.module.ads.entity.AdPlatform;
import com.growlyt.module.ads.entity.AdPlatformConnection;
import com.growlyt.module.ads.integration.*;
import com.growlyt.module.ads.repository.AdPlatformConnectionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Unified Ad Sync Service that coordinates synchronization across all ad platforms.
 * Provides a single interface for OAuth flows, campaign syncs, and performance data updates.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdSyncService {

    private final AdPlatformConnectionRepository connectionRepository;
    private final GoogleAdsOAuthService googleOAuthService;
    private final GoogleAdsCampaignSyncService googleSyncService;
    private final MetaAdsOAuthService metaOAuthService;
    private final MetaAdsCampaignSyncService metaSyncService;
    private final LinkedInAdsIntegrationService linkedInService;

    // Track in-progress syncs to prevent duplicates
    private final Map<UUID, Instant> syncInProgress = new ConcurrentHashMap<>();
    private final ExecutorService syncExecutor = Executors.newFixedThreadPool(3);

    // ========================================
    // OAuth Methods
    // ========================================

    /**
     * Get OAuth authorization URL for a specific platform.
     */
    public OAuthUrlResponse getOAuthUrl(UUID organizationId, String platform) {
        AdPlatform adPlatform = AdPlatform.valueOf(platform.toUpperCase());

        return switch (adPlatform) {
            case GOOGLE_ADS -> googleOAuthService.getAuthorizationUrl(organizationId);
            case META -> metaOAuthService.getAuthorizationUrl(organizationId);
            case LINKEDIN -> linkedInService.getAuthorizationUrl(organizationId);
            default -> throw new IllegalArgumentException("Platform not supported for OAuth: " + platform);
        };
    }

    /**
     * Handle OAuth callback from a specific platform.
     */
    @Transactional
    public OAuthCallbackResult handleOAuthCallback(String platform, String code, String state) {
        AdPlatform adPlatform = AdPlatform.valueOf(platform.toUpperCase());

        return switch (adPlatform) {
            case GOOGLE_ADS -> googleOAuthService.handleCallback(code, state);
            case META -> metaOAuthService.handleCallback(code, state);
            case LINKEDIN -> linkedInService.handleCallback(code, state);
            default -> OAuthCallbackResult.builder()
                .success(false)
                .error("Platform not supported: " + platform)
                .platform(platform)
                .build();
        };
    }

    /**
     * Disconnect a platform connection.
     */
    @Transactional
    public void disconnectPlatform(UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        connection.setIsConnected(false);
        connection.setAccessToken(null);
        connection.setRefreshToken(null);
        connectionRepository.save(connection);

        log.info("Disconnected platform connection {}", connectionId);
    }

    // ========================================
    // Sync Methods
    // ========================================

    /**
     * Sync campaigns for a specific connection.
     */
    @Transactional
    public AdSyncResult syncConnection(UUID connectionId) {
        // Check if sync is already in progress
        if (isSyncInProgress(connectionId)) {
            return AdSyncResult.builder()
                .success(false)
                .error("Sync already in progress")
                .build();
        }

        try {
            markSyncInProgress(connectionId);

            AdPlatformConnection connection = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

            AdPlatform platform = connection.getPlatformEnum();
            if (platform == null) {
                return AdSyncResult.builder()
                    .success(false)
                    .error("Unknown platform: " + connection.getPlatform())
                    .build();
            }

            AdSyncResult result = switch (platform) {
                case GOOGLE_ADS -> googleSyncService.syncCampaigns(connectionId);
                case META -> metaSyncService.syncCampaigns(connectionId);
                case LINKEDIN -> linkedInService.syncCampaigns(connectionId);
                default -> AdSyncResult.builder()
                    .success(false)
                    .error("Platform sync not implemented: " + platform)
                    .platform(platform.name())
                    .build();
            };

            return result;

        } finally {
            clearSyncInProgress(connectionId);
        }
    }

    /**
     * Sync all connected platforms for an organization.
     */
    public List<AdSyncResult> syncAllConnections(UUID organizationId) {
        List<AdPlatformConnection> connections = connectionRepository
            .findConnectedByOrganizationId(organizationId);

        List<AdSyncResult> results = new ArrayList<>();

        for (AdPlatformConnection connection : connections) {
            try {
                AdSyncResult result = syncConnection(connection.getId());
                results.add(result);
            } catch (Exception e) {
                log.error("Error syncing connection {}", connection.getId(), e);
                results.add(AdSyncResult.builder()
                    .success(false)
                    .error(e.getMessage())
                    .platform(connection.getPlatform())
                    .build());
            }
        }

        return results;
    }

    /**
     * Sync all connections asynchronously.
     */
    public CompletableFuture<List<AdSyncResult>> syncAllConnectionsAsync(UUID organizationId) {
        return CompletableFuture.supplyAsync(() -> syncAllConnections(organizationId), syncExecutor);
    }

    /**
     * Sync performance data for a connection.
     */
    @Transactional
    public AdSyncResult syncPerformanceData(UUID connectionId, LocalDate startDate, LocalDate endDate) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        AdPlatform platform = connection.getPlatformEnum();
        if (platform == null) {
            return AdSyncResult.builder()
                .success(false)
                .error("Unknown platform")
                .build();
        }

        return switch (platform) {
            case GOOGLE_ADS -> googleSyncService.syncPerformanceData(connectionId, startDate, endDate);
            case META -> metaSyncService.syncPerformanceData(connectionId, startDate, endDate);
            case LINKEDIN -> linkedInService.syncPerformanceData(connectionId, startDate, endDate);
            default -> AdSyncResult.builder()
                .success(false)
                .error("Performance sync not implemented for: " + platform)
                .platform(platform.name())
                .build();
        };
    }

    /**
     * Sync performance data for all connections in an organization.
     */
    public List<AdSyncResult> syncAllPerformanceData(UUID organizationId, LocalDate startDate, LocalDate endDate) {
        List<AdPlatformConnection> connections = connectionRepository
            .findConnectedByOrganizationId(organizationId);

        List<AdSyncResult> results = new ArrayList<>();

        for (AdPlatformConnection connection : connections) {
            try {
                AdSyncResult result = syncPerformanceData(connection.getId(), startDate, endDate);
                results.add(result);
            } catch (Exception e) {
                log.error("Error syncing performance data for connection {}", connection.getId(), e);
                results.add(AdSyncResult.builder()
                    .success(false)
                    .error(e.getMessage())
                    .platform(connection.getPlatform())
                    .build());
            }
        }

        return results;
    }

    // ========================================
    // Status Methods
    // ========================================

    /**
     * Get sync status for all connections in an organization.
     */
    public List<PlatformSyncStatus> getSyncStatus(UUID organizationId) {
        List<AdPlatformConnection> connections = connectionRepository.findByOrganizationId(organizationId);

        return connections.stream()
            .map(this::mapToSyncStatus)
            .toList();
    }

    /**
     * Get sync status for a specific connection.
     */
    public PlatformSyncStatus getConnectionSyncStatus(UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        return mapToSyncStatus(connection);
    }

    /**
     * Get all available platform configurations.
     */
    public List<Map<String, Object>> getAvailablePlatforms() {
        List<Map<String, Object>> platforms = new ArrayList<>();

        // Google Ads
        platforms.add(Map.of(
            "platform", AdPlatform.GOOGLE_ADS.name(),
            "displayName", AdPlatform.GOOGLE_ADS.getDisplayName(),
            "isConfigured", googleOAuthService.isConfigured(),
            "icon", "google",
            "description", "Connect your Google Ads account to manage search, display, and video campaigns."
        ));

        // Meta
        platforms.add(Map.of(
            "platform", AdPlatform.META.name(),
            "displayName", AdPlatform.META.getDisplayName(),
            "isConfigured", metaOAuthService.isConfigured(),
            "icon", "meta",
            "description", "Connect to Facebook and Instagram Ads through Meta Business Suite."
        ));

        // LinkedIn
        platforms.add(Map.of(
            "platform", AdPlatform.LINKEDIN.name(),
            "displayName", AdPlatform.LINKEDIN.getDisplayName(),
            "isConfigured", linkedInService.isConfigured(),
            "icon", "linkedin",
            "description", "Connect your LinkedIn Campaign Manager for B2B advertising."
        ));

        return platforms;
    }

    // ========================================
    // Push Methods
    // ========================================

    /**
     * Push a campaign to its platform.
     */
    @Transactional
    public AdSyncResult pushCampaign(UUID campaignId, String platform) {
        AdPlatform adPlatform = AdPlatform.valueOf(platform.toUpperCase());

        return switch (adPlatform) {
            case GOOGLE_ADS -> googleSyncService.pushCampaignToGoogle(campaignId);
            case META -> metaSyncService.pushCampaignToMeta(campaignId);
            case LINKEDIN -> linkedInService.pushCampaignToLinkedIn(campaignId);
            default -> AdSyncResult.builder()
                .success(false)
                .error("Push not implemented for: " + platform)
                .platform(platform)
                .build();
        };
    }

    // ========================================
    // Token Refresh Methods
    // ========================================

    /**
     * Refresh tokens for connections that are about to expire.
     */
    @Transactional
    public void refreshExpiringTokens(UUID organizationId) {
        List<AdPlatformConnection> connections = connectionRepository
            .findConnectedByOrganizationId(organizationId);

        Instant expiryThreshold = Instant.now().plus(1, ChronoUnit.HOURS);

        for (AdPlatformConnection connection : connections) {
            if (connection.getTokenExpiresAt() != null &&
                connection.getTokenExpiresAt().isBefore(expiryThreshold)) {

                log.info("Refreshing token for connection {} (expires at {})",
                    connection.getId(), connection.getTokenExpiresAt());

                boolean refreshed = refreshToken(connection.getId());
                if (!refreshed) {
                    log.warn("Failed to refresh token for connection {}", connection.getId());
                }
            }
        }
    }

    /**
     * Refresh token for a specific connection.
     */
    @Transactional
    public boolean refreshToken(UUID connectionId) {
        AdPlatformConnection connection = connectionRepository.findById(connectionId)
            .orElseThrow(() -> new IllegalArgumentException("Connection not found"));

        AdPlatform platform = connection.getPlatformEnum();
        if (platform == null) {
            return false;
        }

        return switch (platform) {
            case GOOGLE_ADS -> googleOAuthService.refreshAccessToken(connectionId);
            case META -> metaOAuthService.refreshAccessToken(connectionId);
            case LINKEDIN -> linkedInService.refreshAccessToken(connectionId);
            default -> false;
        };
    }

    // ========================================
    // Private Helper Methods
    // ========================================

    private PlatformSyncStatus mapToSyncStatus(AdPlatformConnection connection) {
        boolean inProgress = isSyncInProgress(connection.getId());

        String status = "UNKNOWN";
        if (inProgress) {
            status = "IN_PROGRESS";
        } else if (connection.getSyncError() != null) {
            status = "FAILED";
        } else if (connection.getLastSyncedAt() != null) {
            status = "SUCCESS";
        }

        Map<String, Instant> freshness = new HashMap<>();
        if (connection.getLastSyncedAt() != null) {
            freshness.put("campaigns", connection.getLastSyncedAt());
            freshness.put("adSets", connection.getLastSyncedAt());
            freshness.put("ads", connection.getLastSyncedAt());
            freshness.put("performance", connection.getLastSyncedAt());
        }

        return PlatformSyncStatus.builder()
            .platform(connection.getPlatform())
            .connectionId(connection.getId().toString())
            .isConnected(connection.getIsConnected())
            .needsReconnect(connection.needsReconnect())
            .lastSyncedAt(connection.getLastSyncedAt())
            .lastSyncStatus(status)
            .lastSyncError(connection.getSyncError())
            .dataFreshness(freshness)
            .nextScheduledSync(calculateNextSync(connection))
            .syncProgress(inProgress ? 50 : null)
            .syncMessage(inProgress ? "Syncing campaigns..." : null)
            .build();
    }

    private Instant calculateNextSync(AdPlatformConnection connection) {
        if (connection.getLastSyncedAt() == null) {
            return Instant.now();
        }
        // Next sync is 15 minutes after last sync
        return connection.getLastSyncedAt().plus(15, ChronoUnit.MINUTES);
    }

    private boolean isSyncInProgress(UUID connectionId) {
        Instant startTime = syncInProgress.get(connectionId);
        if (startTime == null) {
            return false;
        }
        // Consider sync stale after 10 minutes
        if (startTime.isBefore(Instant.now().minus(10, ChronoUnit.MINUTES))) {
            syncInProgress.remove(connectionId);
            return false;
        }
        return true;
    }

    private void markSyncInProgress(UUID connectionId) {
        syncInProgress.put(connectionId, Instant.now());
    }

    private void clearSyncInProgress(UUID connectionId) {
        syncInProgress.remove(connectionId);
    }
}
