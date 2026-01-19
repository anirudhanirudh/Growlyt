package com.growlyt.module.competitor.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.*;

/**
 * Entity representing an identified SEO gap from competitor comparison.
 * Categorized into TOPIC_CLUSTER, CONTENT_DEPTH, INTERNAL_LINKING, SCHEMA, or TECHNICAL.
 */
@Entity
@Table(name = "comparison_gaps")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComparisonGap {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "category", columnDefinition = "gap_category", nullable = false)
    private GapCategory category;

    @Column(name = "gap_type", nullable = false, length = 100)
    private String gapType;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "reasoning", columnDefinition = "TEXT")
    private String reasoning;

    @Column(name = "opportunity_score")
    @Builder.Default
    private Integer opportunityScore = 0;

    @Column(name = "effort_score")
    @Builder.Default
    private Integer effortScore = 0;

    @Column(name = "priority_score")
    @Builder.Default
    private Integer priorityScore = 0;

    @Type(JsonType.class)
    @Column(name = "proxy_metrics", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> proxyMetrics = new HashMap<>();

    @Type(ListArrayType.class)
    @Column(name = "competitor_ids", columnDefinition = "uuid[]")
    @Builder.Default
    private List<UUID> competitorIds = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "roadmap_category", columnDefinition = "roadmap_category")
    private RoadmapCategory roadmapCategory;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", columnDefinition = "gap_status")
    @Builder.Default
    private GapStatus status = GapStatus.IDENTIFIED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recommendation_id")
    private StrategyRecommendation recommendation;

    @Type(JsonType.class)
    @Column(name = "action_items", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> actionItems = new ArrayList<>();

    @Column(name = "estimated_traffic_gain")
    @Builder.Default
    private Integer estimatedTrafficGain = 0;

    @Column(name = "estimated_time_weeks")
    private Integer estimatedTimeWeeks;

    @Column(name = "identified_at")
    @Builder.Default
    private Instant identifiedAt = Instant.now();

    @Column(name = "status_changed_at")
    private Instant statusChangedAt;

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Base effort scores by category.
     */
    private static final Map<GapCategory, Integer> BASE_EFFORT = Map.of(
            GapCategory.TECHNICAL, 20,
            GapCategory.SCHEMA, 25,
            GapCategory.INTERNAL_LINKING, 30,
            GapCategory.CONTENT_DEPTH, 60,
            GapCategory.TOPIC_CLUSTER, 80
    );

    /**
     * Calculate priority score: opportunity / max(effort, 10) * 50
     */
    public void calculatePriorityScore() {
        this.priorityScore = (int) ((double) opportunityScore / Math.max(effortScore, 10) * 50);
    }

    /**
     * Set base effort score from category.
     */
    public void setBaseEffortFromCategory() {
        this.effortScore = BASE_EFFORT.getOrDefault(category, 50);
    }

    /**
     * Categorize for roadmap based on priority and effort.
     */
    public void categorizeForRoadmap() {
        if (priorityScore >= 70 && effortScore <= 40) {
            this.roadmapCategory = RoadmapCategory.QUICK_WIN;
        } else if (effortScore >= 70) {
            this.roadmapCategory = RoadmapCategory.LONG_TERM;
        } else {
            this.roadmapCategory = RoadmapCategory.MID_TERM;
        }
    }

    /**
     * Update status with timestamp.
     */
    public void updateStatus(GapStatus newStatus) {
        this.status = newStatus;
        this.statusChangedAt = Instant.now();
    }

    /**
     * Add an action item.
     */
    public void addActionItem(int step, String action, String effort) {
        Map<String, Object> item = new HashMap<>();
        item.put("step", step);
        item.put("action", action);
        item.put("effort", effort);
        this.actionItems.add(item);
    }

    /**
     * Add a competitor to this gap.
     */
    public void addCompetitor(UUID competitorId) {
        if (!competitorIds.contains(competitorId)) {
            competitorIds.add(competitorId);
        }
    }

    /**
     * Check if this is a quick win.
     */
    public boolean isQuickWin() {
        return roadmapCategory == RoadmapCategory.QUICK_WIN;
    }

    /**
     * Create a topic cluster gap.
     */
    public static ComparisonGap createTopicClusterGap(
            Organization org, String topic, int competitorCount,
            int avgWordCount, int avgInternalLinks) {
        ComparisonGap gap = ComparisonGap.builder()
                .organization(org)
                .category(GapCategory.TOPIC_CLUSTER)
                .gapType("missing_topic_cluster")
                .title("Missing Topic Cluster: " + topic)
                .description("Competitors cover the topic '" + topic + "' but we have no content in this area")
                .build();

        gap.proxyMetrics.put("competitorCount", competitorCount);
        gap.proxyMetrics.put("avgWordCount", avgWordCount);
        gap.proxyMetrics.put("avgInternalLinks", avgInternalLinks);
        gap.setBaseEffortFromCategory();

        return gap;
    }

    /**
     * Create a content depth gap.
     */
    public static ComparisonGap createContentDepthGap(
            Organization org, String contentTitle, int ourWordCount,
            int competitorAvgWordCount) {
        double depthRatio = competitorAvgWordCount > 0 ?
                (double) ourWordCount / competitorAvgWordCount : 0;

        ComparisonGap gap = ComparisonGap.builder()
                .organization(org)
                .category(GapCategory.CONTENT_DEPTH)
                .gapType("shallow_content")
                .title("Shallow Content: " + contentTitle)
                .description(String.format(
                        "Our content (%d words) is significantly shorter than competitors (%d words avg)",
                        ourWordCount, competitorAvgWordCount))
                .build();

        gap.proxyMetrics.put("ourWordCount", ourWordCount);
        gap.proxyMetrics.put("competitorAvgWordCount", competitorAvgWordCount);
        gap.proxyMetrics.put("depthRatio", depthRatio);
        gap.setBaseEffortFromCategory();

        return gap;
    }

    /**
     * Create an internal linking gap.
     */
    public static ComparisonGap createInternalLinkingGap(
            Organization org, String gapType, int affectedPages,
            double ourAvgLinks, double competitorAvgLinks) {
        String title = switch (gapType) {
            case "orphan_pages" -> "Orphan Pages Detected (" + affectedPages + " pages)";
            case "weak_hub_pages" -> "Weak Hub Pages (" + affectedPages + " pages)";
            default -> "Internal Linking Issue (" + affectedPages + " pages)";
        };

        ComparisonGap gap = ComparisonGap.builder()
                .organization(org)
                .category(GapCategory.INTERNAL_LINKING)
                .gapType(gapType)
                .title(title)
                .description(String.format(
                        "Our average internal links (%.1f) is below competitor average (%.1f)",
                        ourAvgLinks, competitorAvgLinks))
                .build();

        gap.proxyMetrics.put("affectedPages", affectedPages);
        gap.proxyMetrics.put("ourAvgInternalLinks", ourAvgLinks);
        gap.proxyMetrics.put("competitorAvgInternalLinks", competitorAvgLinks);
        gap.setBaseEffortFromCategory();

        return gap;
    }

    /**
     * Create a schema gap.
     */
    public static ComparisonGap createSchemaGap(
            Organization org, List<String> missingSchemas,
            double competitorUsageRate) {
        ComparisonGap gap = ComparisonGap.builder()
                .organization(org)
                .category(GapCategory.SCHEMA)
                .gapType("missing_schema")
                .title("Missing Schema Markup: " + String.join(", ", missingSchemas))
                .description(String.format(
                        "Competitors use these schema types that we don't: %s (%.0f%% usage rate)",
                        String.join(", ", missingSchemas), competitorUsageRate * 100))
                .build();

        gap.proxyMetrics.put("missingSchemas", missingSchemas);
        gap.proxyMetrics.put("competitorSchemaUsage", competitorUsageRate);
        gap.setBaseEffortFromCategory();

        return gap;
    }
}
