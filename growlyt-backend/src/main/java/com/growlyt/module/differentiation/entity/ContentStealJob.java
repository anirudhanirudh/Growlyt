package com.growlyt.module.differentiation.entity;

import com.growlyt.module.competitor.entity.Competitor;
import com.growlyt.module.content.entity.Article;
import com.growlyt.module.content.entity.ContentBrief;
import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Content steal job for competitor content analysis and improvement.
 */
@Entity
@Table(name = "content_steal_jobs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentStealJob {

    public enum Status {
        PENDING, ANALYZING, GENERATING, COMPLETED, FAILED
    }

    public enum ImprovementStrategy {
        COMPREHENSIVE, QUICK_WIN, SEO_FOCUS, DEPTH_FOCUS, UPDATED, DIFFERENT_ANGLE,
        // Legacy lowercase values for backward compatibility
        different_angle
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competitor_id")
    private Competitor competitor;

    @Column(name = "source_url", nullable = false, length = 2000)
    private String sourceUrl;

    @Column(name = "source_title", length = 500)
    private String sourceTitle;

    @Column(name = "source_keyword", length = 500)
    private String sourceKeyword;

    // Source Analysis
    @Column(name = "source_word_count")
    private Integer sourceWordCount;

    @Column(name = "source_headings_count")
    private Integer sourceHeadingsCount;

    @Column(name = "source_publish_date")
    private LocalDate sourcePublishDate;

    @Column(name = "source_position")
    private Integer sourcePosition;

    @Column(name = "source_estimated_traffic")
    private Integer sourceEstimatedTraffic;

    // Generation Settings
    @Column(name = "improvement_strategy", length = 50)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ImprovementStrategy improvementStrategy = ImprovementStrategy.COMPREHENSIVE;

    @Column(name = "target_word_count")
    private Integer targetWordCount;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "additional_sections", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> additionalSections = List.of();

    @Column(name = "include_statistics")
    @Builder.Default
    private Boolean includeStatistics = true;

    @Column(name = "include_examples")
    @Builder.Default
    private Boolean includeExamples = true;

    @Column(name = "update_year_references")
    @Builder.Default
    private Boolean updateYearReferences = true;

    // Output
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generated_article_id")
    private Article generatedArticle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generated_brief_id")
    private ContentBrief generatedBrief;

    // Improvements Made
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> improvements = Map.of();

    // Status
    @Column(nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Status status = Status.PENDING;

    @Column(name = "status_message", columnDefinition = "TEXT")
    private String statusMessage;

    // Quality
    @Column(name = "our_seo_score")
    private Integer ourSeoScore;

    @Column(name = "their_seo_score")
    private Integer theirSeoScore;

    @Column(name = "improvement_score")
    private Integer improvementScore;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "completed_at")
    private Instant completedAt;

    public void markCompleted(Status status, String message) {
        this.status = status;
        this.statusMessage = message;
        this.completedAt = Instant.now();
    }

    public void calculateImprovementScore() {
        if (ourSeoScore != null && theirSeoScore != null) {
            this.improvementScore = ourSeoScore - theirSeoScore;
        }
    }
}
