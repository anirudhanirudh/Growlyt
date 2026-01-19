package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class AdPlatformConnectionResponse {
    private UUID id;
    private String platform;
    private String platformDisplayName;
    private String accountId;
    private String accountName;
    private String currency;
    private String timezone;
    private Boolean isMcc;
    private String parentAccountId;
    private Boolean isConnected;
    private Boolean needsReconnect;
    private Instant tokenExpiresAt;
    private Instant lastSyncedAt;
    private String syncError;
    private Instant createdAt;
    private Instant updatedAt;
}
