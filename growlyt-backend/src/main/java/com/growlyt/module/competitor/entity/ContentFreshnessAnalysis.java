package com.growlyt.module.competitor.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/**
 * Entity representing content freshness and publishing cadence analysis.
 * Tracks publishing velocity, consistency, and trends.
 */
@Entity
@Table(name = "content_freshness_analysis",
    uniqueConstraints = @UniqueConstraint(columnNames = {"competitor_id", "analysis_date"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentFreshnessAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @Column(name = "analysis_date", nullable = false)
    private LocalDate analysisDate;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "total_content_count")
    @Builder.Default
    private Integer totalContentCount = 0;

    @Column(name = "posts_this_period")
    @Builder.Default
    private Integer postsThisPeriod = 0;

    @Column(name = "posts_per_week", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal postsPerWeek = BigDecimal.ZERO;

    @Column(name = "posts_per_month", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal postsPerMonth = BigDecimal.ZERO;

    @Column(name = "velocity_trend", length = 20)
    @Builder.Default
    private String velocityTrend = "STABLE";

    @Column(name = "velocity_change_percent", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal velocityChangePercent = BigDecimal.ZERO;

    @Type(JsonType.class)
    @Column(name = "publish_day_distribution", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Integer> publishDayDistribution = new HashMap<>();

    @Column(name = "preferred_publish_day", length = 20)
    private String preferredPublishDay;

    @Column(name = "consistency_score")
    @Builder.Default
    private Integer consistencyScore = 0;

    @Column(name = "longest_gap_days")
    @Builder.Default
    private Integer longestGapDays = 0;

    @Type(JsonType.class)
    @Column(name = "cluster_refresh_rates", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> clusterRefreshRates = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Velocity trend values.
     */
    public static final String TREND_INCREASING = "INCREASING";
    public static final String TREND_STABLE = "STABLE";
    public static final String TREND_DECREASING = "DECREASING";

    /**
     * Calculate publishing cadence from content data.
     */
    public void calculateCadence(List<Instant> publishDates) {
        if (publishDates == null || publishDates.isEmpty()) {
            this.postsThisPeriod = 0;
            this.postsPerWeek = BigDecimal.ZERO;
            this.postsPerMonth = BigDecimal.ZERO;
            return;
        }

        this.postsThisPeriod = publishDates.size();

        long periodDays = java.time.temporal.ChronoUnit.DAYS.between(periodStart, periodEnd) + 1;
        if (periodDays > 0) {
            double weeks = periodDays / 7.0;
            double months = periodDays / 30.0;

            this.postsPerWeek = BigDecimal.valueOf(postsThisPeriod / weeks)
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            this.postsPerMonth = BigDecimal.valueOf(postsThisPeriod / months)
                    .setScale(2, java.math.RoundingMode.HALF_UP);
        }

        // Calculate day distribution
        calculateDayDistribution(publishDates);

        // Calculate consistency
        calculateConsistency(publishDates);
    }

    /**
     * Calculate which days content is typically published.
     */
    private void calculateDayDistribution(List<Instant> publishDates) {
        publishDayDistribution.clear();
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        for (String day : days) {
            publishDayDistribution.put(day, 0);
        }

        for (Instant date : publishDates) {
            java.time.DayOfWeek dow = date.atZone(java.time.ZoneId.systemDefault()).getDayOfWeek();
            String dayName = dow.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH);
            publishDayDistribution.merge(dayName, 1, Integer::sum);
        }

        // Find preferred day
        this.preferredPublishDay = publishDayDistribution.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    /**
     * Calculate publishing consistency score.
     */
    private void calculateConsistency(List<Instant> publishDates) {
        if (publishDates.size() < 2) {
            this.consistencyScore = publishDates.size() > 0 ? 50 : 0;
            this.longestGapDays = 0;
            return;
        }

        // Sort dates
        List<Instant> sorted = new ArrayList<>(publishDates);
        sorted.sort(Comparator.naturalOrder());

        // Calculate gaps
        List<Long> gaps = new ArrayList<>();
        for (int i = 1; i < sorted.size(); i++) {
            long gap = java.time.Duration.between(sorted.get(i - 1), sorted.get(i)).toDays();
            gaps.add(gap);
        }

        // Longest gap
        this.longestGapDays = gaps.stream().mapToInt(Long::intValue).max().orElse(0);

        // Calculate standard deviation of gaps
        double avgGap = gaps.stream().mapToDouble(Long::doubleValue).average().orElse(0);
        double variance = gaps.stream()
                .mapToDouble(g -> Math.pow(g - avgGap, 2))
                .average()
                .orElse(0);
        double stdDev = Math.sqrt(variance);

        // Consistency score: lower std dev = higher consistency
        // Score 0-100 based on coefficient of variation
        double cv = avgGap > 0 ? stdDev / avgGap : 0;
        this.consistencyScore = (int) Math.max(0, Math.min(100, 100 - (cv * 50)));
    }

    /**
     * Calculate velocity trend compared to previous period.
     */
    public void calculateVelocityTrend(BigDecimal previousPostsPerWeek) {
        if (previousPostsPerWeek == null || previousPostsPerWeek.compareTo(BigDecimal.ZERO) == 0) {
            this.velocityTrend = TREND_STABLE;
            this.velocityChangePercent = BigDecimal.ZERO;
            return;
        }

        BigDecimal change = postsPerWeek.subtract(previousPostsPerWeek)
                .divide(previousPostsPerWeek, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        this.velocityChangePercent = change.setScale(2, java.math.RoundingMode.HALF_UP);

        if (change.compareTo(BigDecimal.valueOf(10)) > 0) {
            this.velocityTrend = TREND_INCREASING;
        } else if (change.compareTo(BigDecimal.valueOf(-10)) < 0) {
            this.velocityTrend = TREND_DECREASING;
        } else {
            this.velocityTrend = TREND_STABLE;
        }
    }

    /**
     * Add cluster refresh rate data.
     */
    public void addClusterRefreshRate(UUID clusterId, String label, double refreshRate) {
        Map<String, Object> rate = new HashMap<>();
        rate.put("clusterId", clusterId.toString());
        rate.put("label", label);
        rate.put("refreshRate", refreshRate);
        this.clusterRefreshRates.add(rate);
    }
}
