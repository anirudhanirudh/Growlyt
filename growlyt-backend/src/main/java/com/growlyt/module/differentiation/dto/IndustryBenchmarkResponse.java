package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for industry benchmark.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndustryBenchmarkResponse {

    private UUID id;
    private UUID industryId;
    private String industryName;
    private String periodType;
    private LocalDate periodStart;
    private LocalDate periodEnd;

    // Content Metrics
    private Integer avgArticleWordCount;
    private BigDecimal avgArticlesPerMonth;
    private BigDecimal avgSeoScore;
    private Integer avgTimeToRankDays;

    // Performance Metrics
    private Integer avgTrafficPerArticle;
    private BigDecimal avgLeadsPerArticle;
    private BigDecimal avgConversionRate;
    private BigDecimal avgRoiMultiplier;

    // Top Performing
    private List<Map<String, Object>> topContentTypes;
    private List<Map<String, Object>> topKeywords;
    private Map<String, Object> topWordCountRange;

    // Competitor Insights
    private BigDecimal avgCompetitorContentVelocity;
    private Integer avgCompetitorDomainAuthority;

    // Sample Size
    private Integer organizationsSampled;
    private Integer articlesSampled;

    private Instant calculatedAt;
}
