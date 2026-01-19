package com.growlyt.module.competitor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for content freshness and publishing cadence analysis.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FreshnessAnalysisResponse {

    private UUID competitorId;
    private String competitorName;

    // Publishing frequency
    private double postsPerWeek;
    private double postsPerMonth;

    // Trends
    private String velocityTrend;  // INCREASING, STABLE, DECREASING
    private int consistencyScore;  // 0-100

    // Analysis window
    private int daysAnalyzed;
    private int totalPostsInWindow;

    // Latest activity
    private Instant lastPublishDate;
    private int daysSinceLastPost;

    // Average content age
    private int avgContentAgeMonths;

    // Publishing day distribution
    private Map<String, Integer> publishDayDistribution;

    // Recommended cadence
    private String recommendedCadence;

    private Instant analyzedAt;
}
