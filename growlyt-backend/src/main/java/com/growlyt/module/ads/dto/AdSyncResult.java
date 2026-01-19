package com.growlyt.module.ads.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Result of an ad sync operation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdSyncResult {
    private boolean success;
    private String platform;
    private String error;

    // Sync counts
    private Integer campaignsSynced;
    private Integer adSetsSynced;
    private Integer adsSynced;
    private Integer performanceRecordsSynced;

    // Timestamps
    private Instant syncedAt;
    private Instant nextSyncAt;
}
