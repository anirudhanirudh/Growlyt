package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class BidOptimizationRuleResponse {
    private UUID id;
    private String name;
    private String description;

    private UUID campaignId;
    private String campaignName;

    // Conditions
    private String metric;
    private String operator;
    private BigDecimal thresholdValue;
    private BigDecimal thresholdValueMax;

    // Actions
    private String actionType;
    private BigDecimal actionValue;
    private BigDecimal actionCap;

    // Settings
    private Integer evaluationWindowDays;
    private Integer minDataThreshold;

    // Status
    private Boolean isActive;
    private Instant lastTriggeredAt;
    private Integer triggerCount;

    private Instant createdAt;
    private Instant updatedAt;
}
