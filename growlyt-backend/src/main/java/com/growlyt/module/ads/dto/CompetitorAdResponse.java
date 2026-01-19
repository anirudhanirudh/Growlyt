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
public class CompetitorAdResponse {
    private UUID id;
    private UUID competitorId;
    private String competitorName;
    private String competitorDomain;

    private String platform;
    private String platformDisplayName;
    private String adUrl;

    // Creative
    private String headline;
    private String description;
    private String imageUrl;
    private String videoUrl;
    private String adType;

    // Analysis
    private Map<String, Object> estimatedAudience;
    private BigDecimal estimatedSpendDaily;
    private String engagementEstimate;
    private Integer creativeScore;
    private List<String> themes;

    // Activity
    private Instant firstSeenAt;
    private Instant lastSeenAt;
    private Boolean isActive;
    private Long daysActive;

    private Instant createdAt;
    private Instant updatedAt;
}
