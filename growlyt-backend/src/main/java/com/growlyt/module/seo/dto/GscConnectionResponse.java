package com.growlyt.module.seo.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class GscConnectionResponse {
    private UUID id;
    private UUID websiteId;
    private String propertyUrl;
    private String propertyType;
    private String googleAccountEmail;
    private Boolean isConnected;
    private Instant lastSyncAt;
    private String syncError;
    private Boolean autoSyncEnabled;
    private Integer syncFrequencyHours;
    private List<String> scopes;
    private Instant createdAt;
    private Instant updatedAt;
}
