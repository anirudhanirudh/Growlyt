package com.growlyt.module.distribution.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Optimal posting times learned from historical performance.
 */
@Entity
@Table(name = "posting_time_insights")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostingTimeInsight {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "social_account_id", nullable = false)
    private UUID socialAccountId;

    @Column(name = "day_of_week", nullable = false)
    private Integer dayOfWeek; // 0=Sunday, 1=Monday, ..., 6=Saturday

    @Column(name = "hour_of_day", nullable = false)
    private Integer hourOfDay; // 0-23 in UTC

    @Column(name = "engagement_score", precision = 5, scale = 2)
    private BigDecimal engagementScore; // 0-100

    @Column(name = "sample_size")
    @Builder.Default
    private Integer sampleSize = 0;

    @Column(name = "avg_impressions")
    @Builder.Default
    private Integer avgImpressions = 0;

    @Column(name = "avg_engagements")
    @Builder.Default
    private Integer avgEngagements = 0;

    @Column(name = "avg_engagement_rate", precision = 5, scale = 4)
    private BigDecimal avgEngagementRate;

    @Column(name = "last_calculated_at")
    @Builder.Default
    private Instant lastCalculatedAt = Instant.now();

    /**
     * Get day name.
     */
    public String getDayName() {
        return switch (dayOfWeek) {
            case 0 -> "Sunday";
            case 1 -> "Monday";
            case 2 -> "Tuesday";
            case 3 -> "Wednesday";
            case 4 -> "Thursday";
            case 5 -> "Friday";
            case 6 -> "Saturday";
            default -> "Unknown";
        };
    }

    /**
     * Get formatted time (e.g., "10:00 AM").
     */
    public String getFormattedTime() {
        int hour12 = hourOfDay == 0 ? 12 : (hourOfDay > 12 ? hourOfDay - 12 : hourOfDay);
        String amPm = hourOfDay < 12 ? "AM" : "PM";
        return String.format("%d:00 %s", hour12, amPm);
    }

    /**
     * Update with new data.
     */
    public void updateWithData(int impressions, int engagements, BigDecimal engagementRate) {
        // Weighted average calculation
        int newSampleSize = sampleSize + 1;

        this.avgImpressions = (avgImpressions * sampleSize + impressions) / newSampleSize;
        this.avgEngagements = (avgEngagements * sampleSize + engagements) / newSampleSize;

        if (avgEngagementRate != null && engagementRate != null) {
            this.avgEngagementRate = avgEngagementRate.multiply(BigDecimal.valueOf(sampleSize))
                    .add(engagementRate)
                    .divide(BigDecimal.valueOf(newSampleSize), 4, java.math.RoundingMode.HALF_UP);
        } else if (engagementRate != null) {
            this.avgEngagementRate = engagementRate;
        }

        this.sampleSize = newSampleSize;
        this.lastCalculatedAt = Instant.now();

        // Recalculate engagement score (normalized to 0-100)
        calculateEngagementScore();
    }

    /**
     * Calculate engagement score based on metrics.
     */
    public void calculateEngagementScore() {
        if (avgEngagementRate != null && avgImpressions != null && avgImpressions > 0) {
            // Score formula: combination of engagement rate and volume
            // Higher engagement rate and higher impressions = higher score
            double rateScore = avgEngagementRate.doubleValue() * 1000; // Scale up
            double volumeScore = Math.log10(avgImpressions + 1) * 10; // Log scale for volume
            double combined = (rateScore * 0.7) + (volumeScore * 0.3); // Weight toward engagement rate
            this.engagementScore = BigDecimal.valueOf(Math.min(100, combined))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
        }
    }
}
