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
public class AdCampaignResponse {
    private UUID id;
    private String platform;
    private String platformDisplayName;
    private String platformCampaignId;
    private String name;
    private String objective;
    private String objectiveDisplayName;
    private String description;

    // Budget
    private BigDecimal dailyBudget;
    private BigDecimal lifetimeBudget;
    private String budgetType;

    // Schedule
    private LocalDate startDate;
    private LocalDate endDate;
    private Map<String, Object> scheduleConfig;

    // Bidding
    private String bidStrategy;
    private String bidStrategyDisplayName;
    private BigDecimal targetCpa;
    private BigDecimal targetRoas;
    private BigDecimal bidCap;

    // Targeting
    private List<Map<String, Object>> locations;
    private List<String> languages;
    private List<String> devices;

    // Status
    private String status;
    private String statusDisplayName;
    private String approvalStatus;
    private String rejectionReason;

    // Performance
    private BigDecimal totalSpend;
    private Long totalImpressions;
    private Long totalClicks;
    private BigDecimal totalConversions;
    private BigDecimal totalRevenue;
    private BigDecimal ctr;
    private BigDecimal cpc;
    private BigDecimal roas;

    // AI
    private List<Map<String, Object>> aiRecommendations;
    private Integer optimizationScore;
    private Instant lastOptimizedAt;

    // Metadata
    private List<String> tags;
    private Integer adSetCount;
    private Integer adCount;

    private String createdByName;
    private Instant createdAt;
    private Instant updatedAt;
}
