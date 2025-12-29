package com.growlyt.module.reporting.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Response DTO for analytics snapshot data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Analytics snapshot response")
public class AnalyticsSnapshotResponse {

    @Schema(description = "Snapshot ID")
    private UUID id;

    @Schema(description = "Snapshot date")
    private LocalDate snapshotDate;

    // Traffic
    @Schema(description = "Total visitors")
    private Integer totalVisitors;

    @Schema(description = "Unique visitors")
    private Integer uniqueVisitors;

    @Schema(description = "Page views")
    private Integer pageViews;

    @Schema(description = "Average session duration in seconds")
    private Integer avgSessionDuration;

    @Schema(description = "Bounce rate (0-1)")
    private BigDecimal bounceRate;

    // Traffic sources
    @Schema(description = "Organic visitors")
    private Integer organicVisitors;

    @Schema(description = "Direct visitors")
    private Integer directVisitors;

    @Schema(description = "Referral visitors")
    private Integer referralVisitors;

    @Schema(description = "Social visitors")
    private Integer socialVisitors;

    @Schema(description = "Paid visitors")
    private Integer paidVisitors;

    // SEO
    @Schema(description = "Total tracked keywords")
    private Integer totalKeywords;

    @Schema(description = "Keywords in top 3")
    private Integer top3Keywords;

    @Schema(description = "Keywords in top 10")
    private Integer top10Keywords;

    @Schema(description = "Average keyword position")
    private BigDecimal avgPosition;

    @Schema(description = "Search impressions")
    private Integer impressions;

    @Schema(description = "Search clicks")
    private Integer clicks;

    @Schema(description = "Click-through rate")
    private BigDecimal ctr;

    // Content
    @Schema(description = "Articles published")
    private Integer articlesPublished;

    @Schema(description = "Total articles")
    private Integer totalArticles;

    @Schema(description = "Average content score")
    private BigDecimal avgContentScore;

    // Leads
    @Schema(description = "Leads captured")
    private Integer leadsCaptured;

    @Schema(description = "Total leads")
    private Integer totalLeads;

    @Schema(description = "Lead conversion rate")
    private BigDecimal leadConversionRate;

    // Scores
    @Schema(description = "SEO health score")
    private Integer seoHealthScore;

    @Schema(description = "Overall health score")
    private Integer overallHealthScore;

    @Schema(description = "Created at")
    private Instant createdAt;
}
