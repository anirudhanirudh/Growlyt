package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.CompetitorMetrics;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for competitor metrics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Competitor metrics response")
public class CompetitorMetricsResponse {

    @Schema(description = "Metrics ID")
    private UUID id;

    @Schema(description = "Competitor ID")
    private UUID competitorId;

    @Schema(description = "Snapshot date")
    private LocalDate snapshotDate;

    // Traffic
    @Schema(description = "Estimated monthly traffic")
    private Long estimatedMonthlyTraffic;

    @Schema(description = "Traffic change percentage")
    private BigDecimal trafficChangePercent;

    @Schema(description = "Traffic trend (up, down, stable)")
    private String trafficTrend;

    // Authority
    @Schema(description = "Domain authority")
    private Integer domainAuthority;

    @Schema(description = "Domain authority change from previous period")
    private Integer domainAuthorityChange;

    // Keywords
    @Schema(description = "Total ranking keywords")
    private Integer totalKeywords;

    @Schema(description = "Keywords in top 10")
    private Integer top10Keywords;

    @Schema(description = "Keywords in top 3")
    private Integer top3Keywords;

    @Schema(description = "Keywords gained since last period")
    private Integer keywordsGained;

    @Schema(description = "Keywords lost since last period")
    private Integer keywordsLost;

    // Backlinks
    @Schema(description = "Total backlinks")
    private Long totalBacklinks;

    @Schema(description = "Referring domains count")
    private Integer referringDomains;

    @Schema(description = "Backlinks gained since last period")
    private Integer backlinksGained;

    @Schema(description = "Backlinks lost since last period")
    private Integer backlinksLost;

    // Content
    @Schema(description = "Total content count")
    private Integer contentCount;

    @Schema(description = "Content published this week")
    private Integer contentPublishedThisWeek;

    @Schema(description = "Publishing frequency (posts per week)")
    private BigDecimal publishingFrequency;

    // Social
    @Schema(description = "Social followers by platform")
    private Map<String, Integer> socialFollowers;

    // Advertising
    @Schema(description = "Estimated monthly ad spend")
    private BigDecimal estimatedAdSpend;

    /**
     * Create from entity.
     */
    public static CompetitorMetricsResponse fromEntity(CompetitorMetrics metrics) {
        return CompetitorMetricsResponse.builder()
                .id(metrics.getId())
                .competitorId(metrics.getCompetitor().getId())
                .snapshotDate(metrics.getSnapshotDate())
                .estimatedMonthlyTraffic(metrics.getEstimatedMonthlyTraffic())
                .trafficChangePercent(metrics.getTrafficChangePercent())
                .trafficTrend(metrics.getTrafficTrend())
                .domainAuthority(metrics.getDomainAuthority())
                .domainAuthorityChange(metrics.getDomainAuthorityChange())
                .totalKeywords(metrics.getTotalKeywords())
                .top10Keywords(metrics.getTop10Keywords())
                .top3Keywords(metrics.getTop3Keywords())
                .keywordsGained(metrics.getKeywordsGained())
                .keywordsLost(metrics.getKeywordsLost())
                .totalBacklinks(metrics.getTotalBacklinks())
                .referringDomains(metrics.getReferringDomains())
                .backlinksGained(metrics.getBacklinksGained())
                .backlinksLost(metrics.getBacklinksLost())
                .contentCount(metrics.getContentCount())
                .contentPublishedThisWeek(metrics.getContentPublishedThisWeek())
                .publishingFrequency(metrics.getPublishingFrequency())
                .socialFollowers(metrics.getSocialFollowers())
                .estimatedAdSpend(metrics.getEstimatedAdSpend())
                .build();
    }
}
