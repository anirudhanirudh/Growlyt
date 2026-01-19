package com.growlyt.module.ads.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * Status of platform synchronization.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformSyncStatus {
    private String platform;
    private String connectionId;
    private boolean isConnected;
    private boolean needsReconnect;

    // Last sync info
    private Instant lastSyncedAt;
    private String lastSyncStatus; // SUCCESS, FAILED, IN_PROGRESS
    private String lastSyncError;

    // Data freshness
    private Map<String, Instant> dataFreshness;

    // Next sync
    private Instant nextScheduledSync;

    // Sync progress (for in-progress syncs)
    private Integer syncProgress; // 0-100
    private String syncMessage;
}
