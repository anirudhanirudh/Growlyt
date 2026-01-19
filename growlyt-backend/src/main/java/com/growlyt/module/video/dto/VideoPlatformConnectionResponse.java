package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class VideoPlatformConnectionResponse {
    private UUID id;
    private String platform;
    private String platformDisplayName;

    private String accountName;
    private String accountId;
    private String channelId;
    private String channelName;
    private String channelThumbnailUrl;

    private List<String> scopes;

    private String defaultVisibility;
    private Boolean autoPublish;
    private String defaultPlaylistId;
    private String defaultCategory;

    private Boolean isConnected;
    private Boolean needsReconnect;
    private Instant lastUsedAt;
    private Instant lastSyncAt;
    private String connectionError;

    private Instant createdAt;
    private Instant updatedAt;
}
