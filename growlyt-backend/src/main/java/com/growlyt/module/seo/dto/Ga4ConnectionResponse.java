package com.growlyt.module.seo.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class Ga4ConnectionResponse {
    private UUID id;
    private UUID websiteId;
    private String propertyId;
    private String propertyName;
    private String measurementId;
    private String streamId;
    private String googleAccountEmail;
    private Boolean isConnected;
    private Instant lastSyncAt;
    private String syncError;
    private Boolean autoSyncEnabled;
    private Instant createdAt;
    private Instant updatedAt;
}
