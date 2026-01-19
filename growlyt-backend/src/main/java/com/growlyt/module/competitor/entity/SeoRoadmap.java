package com.growlyt.module.competitor.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Entity representing a prioritized SEO action roadmap.
 * Groups gaps into quick wins, mid-term, and long-term actions.
 */
@Entity
@Table(name = "seo_roadmaps")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeoRoadmap {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "executive_summary", columnDefinition = "TEXT")
    private String executiveSummary;

    @Type(JsonType.class)
    @Column(name = "quick_wins", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> quickWins = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "mid_term_items", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> midTermItems = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "long_term_items", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> longTermItems = new ArrayList<>();

    @Column(name = "total_gaps_identified")
    @Builder.Default
    private Integer totalGapsIdentified = 0;

    @Column(name = "total_estimated_traffic_gain")
    @Builder.Default
    private Integer totalEstimatedTrafficGain = 0;

    @Column(name = "quick_wins_count")
    @Builder.Default
    private Integer quickWinsCount = 0;

    @Column(name = "mid_term_count")
    @Builder.Default
    private Integer midTermCount = 0;

    @Column(name = "long_term_count")
    @Builder.Default
    private Integer longTermCount = 0;

    @Column(name = "completed_items")
    @Builder.Default
    private Integer completedItems = 0;

    @Column(name = "completion_percentage", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal completionPercentage = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", columnDefinition = "roadmap_status")
    @Builder.Default
    private RoadmapStatus status = RoadmapStatus.DRAFT;

    @Column(name = "generated_at")
    @Builder.Default
    private Instant generatedAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Add a quick win item.
     */
    public void addQuickWin(UUID gapId, String title, int priority, int effortDays, int trafficGain) {
        Map<String, Object> item = new HashMap<>();
        item.put("gapId", gapId.toString());
        item.put("title", title);
        item.put("priority", priority);
        item.put("effortDays", effortDays);
        item.put("trafficGain", trafficGain);
        this.quickWins.add(item);
        this.quickWinsCount = quickWins.size();
        this.totalEstimatedTrafficGain += trafficGain;
        this.totalGapsIdentified++;
        sortQuickWins();
    }

    /**
     * Add a mid-term item.
     */
    public void addMidTermItem(UUID gapId, String title, int priority, int effortWeeks, int trafficGain) {
        Map<String, Object> item = new HashMap<>();
        item.put("gapId", gapId.toString());
        item.put("title", title);
        item.put("priority", priority);
        item.put("effortWeeks", effortWeeks);
        item.put("trafficGain", trafficGain);
        this.midTermItems.add(item);
        this.midTermCount = midTermItems.size();
        this.totalEstimatedTrafficGain += trafficGain;
        this.totalGapsIdentified++;
        sortMidTermItems();
    }

    /**
     * Add a long-term item.
     */
    public void addLongTermItem(UUID gapId, String title, int priority, int effortWeeks, int trafficGain) {
        Map<String, Object> item = new HashMap<>();
        item.put("gapId", gapId.toString());
        item.put("title", title);
        item.put("priority", priority);
        item.put("effortWeeks", effortWeeks);
        item.put("trafficGain", trafficGain);
        this.longTermItems.add(item);
        this.longTermCount = longTermItems.size();
        this.totalEstimatedTrafficGain += trafficGain;
        this.totalGapsIdentified++;
        sortLongTermItems();
    }

    /**
     * Sort quick wins by priority (descending).
     */
    private void sortQuickWins() {
        quickWins.sort((a, b) -> {
            int pa = (int) a.getOrDefault("priority", 0);
            int pb = (int) b.getOrDefault("priority", 0);
            return Integer.compare(pb, pa);
        });
    }

    /**
     * Sort mid-term items by priority (descending).
     */
    private void sortMidTermItems() {
        midTermItems.sort((a, b) -> {
            int pa = (int) a.getOrDefault("priority", 0);
            int pb = (int) b.getOrDefault("priority", 0);
            return Integer.compare(pb, pa);
        });
    }

    /**
     * Sort long-term items by priority (descending).
     */
    private void sortLongTermItems() {
        longTermItems.sort((a, b) -> {
            int pa = (int) a.getOrDefault("priority", 0);
            int pb = (int) b.getOrDefault("priority", 0);
            return Integer.compare(pb, pa);
        });
    }

    /**
     * Mark an item as completed.
     */
    public void markItemCompleted() {
        this.completedItems++;
        updateCompletionPercentage();
    }

    /**
     * Update completion percentage.
     */
    public void updateCompletionPercentage() {
        if (totalGapsIdentified > 0) {
            this.completionPercentage = BigDecimal.valueOf(
                    (double) completedItems / totalGapsIdentified * 100
            ).setScale(2, java.math.RoundingMode.HALF_UP);
        }
    }

    /**
     * Activate the roadmap.
     */
    public void activate(User user) {
        this.status = RoadmapStatus.ACTIVE;
        this.approvedBy = user;
        this.approvedAt = Instant.now();
    }

    /**
     * Mark as completed.
     */
    public void complete() {
        this.status = RoadmapStatus.COMPLETED;
    }

    /**
     * Archive the roadmap.
     */
    public void archive() {
        this.status = RoadmapStatus.ARCHIVED;
    }

    /**
     * Generate executive summary from gaps.
     */
    public void generateExecutiveSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append(String.format(
                "This SEO roadmap identifies %d opportunities to improve your search visibility.\n\n",
                totalGapsIdentified));

        if (quickWinsCount > 0) {
            summary.append(String.format(
                    "**Quick Wins (%d items)**: High-priority, low-effort improvements that can be implemented within days.\n",
                    quickWinsCount));
        }

        if (midTermCount > 0) {
            summary.append(String.format(
                    "**Mid-Term Items (%d items)**: Medium-effort improvements targeting 2-4 weeks.\n",
                    midTermCount));
        }

        if (longTermCount > 0) {
            summary.append(String.format(
                    "**Long-Term Items (%d items)**: Strategic initiatives requiring sustained effort over months.\n",
                    longTermCount));
        }

        summary.append(String.format(
                "\n**Estimated Traffic Gain**: %,d monthly visitors",
                totalEstimatedTrafficGain));

        this.executiveSummary = summary.toString();
    }

    /**
     * Create a new roadmap from gaps.
     */
    public static SeoRoadmap createFromGaps(Organization org, List<ComparisonGap> gaps) {
        SeoRoadmap roadmap = SeoRoadmap.builder()
                .organization(org)
                .title("SEO Roadmap - " + java.time.LocalDate.now())
                .build();

        for (ComparisonGap gap : gaps) {
            int trafficGain = gap.getEstimatedTrafficGain() != null ? gap.getEstimatedTrafficGain() : 0;

            switch (gap.getRoadmapCategory()) {
                case QUICK_WIN -> roadmap.addQuickWin(
                        gap.getId(),
                        gap.getTitle(),
                        gap.getPriorityScore(),
                        Math.max(1, gap.getEffortScore() / 10),
                        trafficGain
                );
                case MID_TERM -> roadmap.addMidTermItem(
                        gap.getId(),
                        gap.getTitle(),
                        gap.getPriorityScore(),
                        Math.max(1, gap.getEffortScore() / 20),
                        trafficGain
                );
                case LONG_TERM -> roadmap.addLongTermItem(
                        gap.getId(),
                        gap.getTitle(),
                        gap.getPriorityScore(),
                        Math.max(2, gap.getEffortScore() / 10),
                        trafficGain
                );
            }
        }

        roadmap.generateExecutiveSummary();
        return roadmap;
    }
}
