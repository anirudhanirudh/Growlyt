package com.growlyt.module.differentiation.entity;

import com.growlyt.module.content.entity.Article;
import com.growlyt.module.content.entity.ContentBrief;
import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Autopilot execution log for tracking automated content generation.
 */
@Entity
@Table(name = "autopilot_executions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutopilotExecution {

    public enum ExecutionType {
        SCHEDULED, MANUAL, RULE_TRIGGERED
    }

    public enum Status {
        PENDING, RUNNING, COMPLETED, FAILED, SKIPPED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autopilot_config_id", nullable = false)
    private AutopilotConfig autopilotConfig;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "execution_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private ExecutionType executionType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "triggered_by_rule_id")
    private AutopilotRule triggeredByRule;

    @Column(name = "selected_keyword", length = 500)
    private String selectedKeyword;

    @Column(name = "keyword_source", length = 100)
    private String keywordSource;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brief_id")
    private ContentBrief brief;

    @Column(nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(name = "result_message", columnDefinition = "TEXT")
    private String resultMessage;

    @Column(name = "tokens_used")
    private Integer tokensUsed;

    @Column(name = "execution_time_ms")
    private Integer executionTimeMs;

    @Column(name = "seo_score_achieved")
    private Integer seoScoreAchieved;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "quality_checks", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> qualityChecks = Map.of();

    @Column(name = "was_auto_published")
    @Builder.Default
    private Boolean wasAutoPublished = false;

    @Column(name = "started_at")
    @Builder.Default
    private Instant startedAt = Instant.now();

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    public void markCompleted(Status status, String message) {
        this.status = status;
        this.resultMessage = message;
        this.completedAt = Instant.now();
    }
}
