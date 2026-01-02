package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for content ROI.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentRoiResponse {

    private UUID id;
    private UUID articleId;
    private String articleTitle;
    private String articleSlug;

    // Costs
    private BigDecimal creationCost;
    private BigDecimal aiCost;
    private Integer timeSpentMinutes;
    private BigDecimal estimatedHourlyRate;
    private BigDecimal totalCost;

    // Traffic Metrics
    private Integer totalPageviews;
    private Integer uniqueVisitors;
    private Integer avgTimeOnPage;
    private BigDecimal bounceRate;

    // Engagement
    private BigDecimal scrollDepthAvg;
    private Integer socialShares;
    private Integer comments;
    private Integer backlinksEarned;

    // Lead Attribution
    private Integer leadsCaptured;
    private BigDecimal leadsValue;

    // Revenue Attribution
    private Integer customersConverted;
    private BigDecimal revenueAttributed;

    // ROI
    private BigDecimal roiPercentage;
    private BigDecimal roiMultiplier;

    // Time to value
    private Integer daysToFirstLead;
    private Integer daysToFirstConversion;

    private Instant trackingStartedAt;
    private Instant lastCalculatedAt;
}
