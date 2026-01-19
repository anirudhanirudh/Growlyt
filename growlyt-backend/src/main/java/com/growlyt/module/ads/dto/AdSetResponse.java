package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class AdSetResponse {
    private UUID id;
    private UUID campaignId;
    private String campaignName;
    private String platformAdsetId;
    private String name;

    // Budget
    private BigDecimal dailyBudget;
    private BigDecimal lifetimeBudget;
    private BigDecimal bidAmount;

    // Targeting
    private UUID audienceId;
    private String audienceName;
    private Map<String, Object> targetingConfig;

    // Placements
    private List<String> placements;
    private String placementType;

    // Keywords (Google)
    private List<Map<String, Object>> keywords;
    private List<String> negativeKeywords;

    // Schedule
    private LocalDate startDate;
    private LocalDate endDate;

    // Status
    private String status;
    private String statusDisplayName;

    // Performance
    private BigDecimal totalSpend;
    private Long totalImpressions;
    private Long totalClicks;
    private BigDecimal totalConversions;
    private BigDecimal ctr;
    private BigDecimal cpc;

    // Counts
    private Integer adCount;

    private Instant createdAt;
    private Instant updatedAt;
}
