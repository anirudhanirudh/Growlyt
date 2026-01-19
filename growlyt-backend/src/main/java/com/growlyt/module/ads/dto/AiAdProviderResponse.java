package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class AiAdProviderResponse {
    private UUID id;
    private String name;
    private String providerType;
    private String providerTypeDisplayName;
    private String providerCode;
    private String tier;
    private String tierDisplayName;

    // Cost
    private BigDecimal costPerRequest;
    private Integer freeRequestsMonthly;
    private Integer requestsUsedThisMonth;
    private Integer requestsRemaining;

    // API
    private String apiEndpoint;
    private String modelName;
    private Boolean isSelfHosted;
    private String selfHostedEndpoint;

    // Capabilities
    private Integer qualityScore;
    private Integer avgLatencyMs;
    private List<String> supportedSizes;
    private List<String> supportedStyles;

    // Priority
    private Integer priority;
    private Boolean isEnabled;
    private Boolean isFallback;
    private UUID fallbackProviderId;
    private String fallbackProviderName;

    // Usage
    private Integer totalRequests;
    private BigDecimal totalCostUsd;
    private Instant lastUsedAt;
    private String lastError;
    private Integer errorCount;
    private String healthStatus;

    private Instant createdAt;
}
