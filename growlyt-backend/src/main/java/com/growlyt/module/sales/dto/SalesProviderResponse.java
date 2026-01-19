package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for sales AI provider.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesProviderResponse {
    private UUID id;
    private String providerCode;
    private String providerType;
    private String providerTypeDisplayName;
    private String name;
    private String description;

    private String tier;
    private String tierDisplayName;
    private boolean isFree;

    private String apiUrl;
    private String modelId;
    private Map<String, Object> config;

    private boolean isActive;
    private boolean isDefault;

    private Integer qualityScore;
    private Integer latencyMs;
    private BigDecimal costPerUnit;

    private Instant createdAt;
    private Instant updatedAt;
}
