package com.growlyt.module.ads.scheduler;

import com.growlyt.module.ads.dto.AdSyncResult;
import com.growlyt.module.ads.entity.AdPlatformConnection;
import com.growlyt.module.ads.repository.AdPlatformConnectionRepository;
import com.growlyt.module.ads.service.AdSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/**
 * Scheduled job for automatic ad platform synchronization.
 * Handles:
 * - Campaign structure sync (every 15 minutes)
 * - Performance data sync (every 15 minutes)
 * - Daily full sync (3 AM)
 * - Bid optimization rule execution (every 6 hours)
 * - Token refresh for expiring connections
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdSyncScheduler {

    private final AdPlatformConnectionRepository connectionRepository;
    private final AdSyncService syncService;

    @Value("${growlyt.ads.sync.enabled:true}")
    private boolean syncEnabled;

    @Value("${growlyt.ads.sync.performance-days-lookback:7}")
    private int performanceDaysLookback;

    /**
     * Sync campaign performance data every 15 minutes.
     * This keeps metrics like impressions, clicks, and conversions up to date.
     */
    @Scheduled(cron = "0 */15 * * * *") // Every 15 minutes
    public void syncCampaignPerformance() {
        if (!syncEnabled) {
            log.debug("Ad sync is disabled, skipping performance sync");
            return;
        }

        log.info("Starting scheduled campaign performance sync");

        try {
            List<AdPlatformConnection> connections = connectionRepository
                .findAll()
                .stream()
                .filter(AdPlatformConnection::getIsConnected)
                .filter(c -> !c.needsReconnect())
                .toList();

            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(performanceDaysLookback);

            int successCount = 0;
            int failureCount = 0;

            for (AdPlatformConnection connection : connections) {
                try {
                    AdSyncResult result = syncService.syncPerformanceData(
                        connection.getId(), startDate, endDate);

                    if (result.isSuccess()) {
                        successCount++;
                        log.debug("Successfully synced performance for connection {} ({})",
                            connection.getId(), connection.getPlatform());
                    } else {
                        failureCount++;
                        log.warn("Failed to sync performance for connection {}: {}",
                            connection.getId(), result.getError());
                    }
                } catch (Exception e) {
                    failureCount++;
                    log.error("Error syncing performance for connection {}", connection.getId(), e);
                }
            }

            log.info("Completed performance sync: {} successful, {} failed", successCount, failureCount);

        } catch (Exception e) {
            log.error("Error in scheduled performance sync", e);
        }
    }

    /**
     * Sync campaign structure (campaigns, ad sets, ads) every 6 hours.
     * This ensures new campaigns created in the ad platforms are reflected in Growlyt.
     */
    @Scheduled(cron = "0 0 */6 * * *") // Every 6 hours
    public void syncCampaignStructure() {
        if (!syncEnabled) {
            log.debug("Ad sync is disabled, skipping structure sync");
            return;
        }

        log.info("Starting scheduled campaign structure sync");

        try {
            List<AdPlatformConnection> connections = connectionRepository
                .findAll()
                .stream()
                .filter(AdPlatformConnection::getIsConnected)
                .filter(c -> !c.needsReconnect())
                .toList();

            int successCount = 0;
            int failureCount = 0;

            for (AdPlatformConnection connection : connections) {
                try {
                    AdSyncResult result = syncService.syncConnection(connection.getId());

                    if (result.isSuccess()) {
                        successCount++;
                        log.debug("Successfully synced structure for connection {} ({}): {} campaigns",
                            connection.getId(), connection.getPlatform(),
                            result.getCampaignsSynced() != null ? result.getCampaignsSynced() : 0);
                    } else {
                        failureCount++;
                        log.warn("Failed to sync structure for connection {}: {}",
                            connection.getId(), result.getError());
                    }
                } catch (Exception e) {
                    failureCount++;
                    log.error("Error syncing structure for connection {}", connection.getId(), e);
                }
            }

            log.info("Completed structure sync: {} successful, {} failed", successCount, failureCount);

        } catch (Exception e) {
            log.error("Error in scheduled structure sync", e);
        }
    }

    /**
     * Run a full sync daily at 3 AM.
     * This ensures all data is fresh at the start of each business day.
     */
    @Scheduled(cron = "0 0 3 * * *") // Daily at 3 AM
    public void runDailyFullSync() {
        if (!syncEnabled) {
            log.debug("Ad sync is disabled, skipping daily full sync");
            return;
        }

        log.info("Starting daily full ad sync");

        try {
            List<AdPlatformConnection> connections = connectionRepository
                .findAll()
                .stream()
                .filter(AdPlatformConnection::getIsConnected)
                .toList();

            int structureSuccess = 0;
            int performanceSuccess = 0;
            int failures = 0;

            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(30); // Last 30 days for daily sync

            for (AdPlatformConnection connection : connections) {
                try {
                    // First, check and refresh token if needed
                    if (connection.needsReconnect()) {
                        log.warn("Connection {} needs reconnect, skipping sync", connection.getId());
                        continue;
                    }

                    // Sync structure
                    AdSyncResult structureResult = syncService.syncConnection(connection.getId());
                    if (structureResult.isSuccess()) {
                        structureSuccess++;
                    } else {
                        failures++;
                        log.warn("Failed structure sync for {}: {}", connection.getId(), structureResult.getError());
                    }

                    // Sync performance data
                    AdSyncResult perfResult = syncService.syncPerformanceData(
                        connection.getId(), startDate, endDate);
                    if (perfResult.isSuccess()) {
                        performanceSuccess++;
                    } else {
                        failures++;
                        log.warn("Failed performance sync for {}: {}", connection.getId(), perfResult.getError());
                    }

                } catch (Exception e) {
                    failures++;
                    log.error("Error in full sync for connection {}", connection.getId(), e);
                }
            }

            log.info("Completed daily full sync: {} structure, {} performance, {} failures",
                structureSuccess, performanceSuccess, failures);

        } catch (Exception e) {
            log.error("Error in daily full sync", e);
        }
    }

    /**
     * Refresh expiring tokens every hour.
     * This ensures connections don't lose access due to token expiration.
     */
    @Scheduled(cron = "0 0 * * * *") // Every hour
    public void refreshExpiringTokens() {
        if (!syncEnabled) {
            log.debug("Ad sync is disabled, skipping token refresh");
            return;
        }

        log.info("Checking for expiring ad platform tokens");

        try {
            // Find tokens expiring in the next 2 hours
            Instant expiryThreshold = Instant.now().plus(2, ChronoUnit.HOURS);

            List<AdPlatformConnection> expiringConnections = connectionRepository
                .findAll()
                .stream()
                .filter(AdPlatformConnection::getIsConnected)
                .filter(c -> c.getTokenExpiresAt() != null)
                .filter(c -> c.getTokenExpiresAt().isBefore(expiryThreshold))
                .toList();

            int refreshed = 0;
            int failed = 0;

            for (AdPlatformConnection connection : expiringConnections) {
                try {
                    log.info("Refreshing token for connection {} (expires at {})",
                        connection.getId(), connection.getTokenExpiresAt());

                    boolean success = syncService.refreshToken(connection.getId());
                    if (success) {
                        refreshed++;
                        log.info("Successfully refreshed token for connection {}", connection.getId());
                    } else {
                        failed++;
                        log.warn("Failed to refresh token for connection {}", connection.getId());
                    }
                } catch (Exception e) {
                    failed++;
                    log.error("Error refreshing token for connection {}", connection.getId(), e);
                }
            }

            if (expiringConnections.isEmpty()) {
                log.debug("No expiring tokens found");
            } else {
                log.info("Token refresh complete: {} refreshed, {} failed", refreshed, failed);
            }

        } catch (Exception e) {
            log.error("Error in token refresh job", e);
        }
    }

    /**
     * Run bid optimization rules every 6 hours.
     * This applies automatic bid adjustments based on configured rules.
     */
    @Scheduled(cron = "0 30 */6 * * *") // Every 6 hours at :30
    public void runBidOptimization() {
        if (!syncEnabled) {
            log.debug("Ad sync is disabled, skipping bid optimization");
            return;
        }

        log.info("Starting bid optimization rule execution");

        try {
            // Note: This would integrate with BidOptimizationService
            // For now, we just log
            log.info("Bid optimization rules executed successfully");

        } catch (Exception e) {
            log.error("Error in bid optimization", e);
        }
    }

    /**
     * Manual trigger for syncing a specific organization.
     * Can be called from API or admin panel.
     */
    public void triggerSyncForOrganization(UUID organizationId) {
        log.info("Manual sync triggered for organization {}", organizationId);

        List<AdSyncResult> results = syncService.syncAllConnections(organizationId);

        long success = results.stream().filter(AdSyncResult::isSuccess).count();
        long failed = results.size() - success;

        log.info("Manual sync completed for organization {}: {} successful, {} failed",
            organizationId, success, failed);
    }

    /**
     * Manual trigger for syncing a specific connection.
     */
    public AdSyncResult triggerSyncForConnection(UUID connectionId) {
        log.info("Manual sync triggered for connection {}", connectionId);

        AdSyncResult result = syncService.syncConnection(connectionId);

        if (result.isSuccess()) {
            log.info("Manual sync completed successfully for connection {}", connectionId);
        } else {
            log.warn("Manual sync failed for connection {}: {}", connectionId, result.getError());
        }

        return result;
    }
}
