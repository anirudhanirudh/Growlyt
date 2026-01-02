package com.growlyt.module.differentiation.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * Autopilot mode configuration for hands-off content marketing.
 */
@Entity
@Table(name = "autopilot_configs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutopilotConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false, unique = true)
    private Organization organization;

    @Column(name = "is_enabled")
    @Builder.Default
    private Boolean isEnabled = false;

    @Column(length = 255)
    @Builder.Default
    private String name = "Default Autopilot";

    // Content Generation Settings
    @Column(name = "target_articles_per_month")
    @Builder.Default
    private Integer targetArticlesPerMonth = 8;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "content_types", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> contentTypes = List.of("BLOG_POST");

    @Column(name = "min_word_count")
    @Builder.Default
    private Integer minWordCount = 1200;

    @Column(name = "max_word_count")
    @Builder.Default
    private Integer maxWordCount = 2500;

    @Column(length = 50)
    @Builder.Default
    private String tone = "professional";

    // Keyword Selection
    @Column(name = "keyword_source", length = 50)
    @Builder.Default
    private String keywordSource = "gaps";

    @Column(name = "min_search_volume")
    @Builder.Default
    private Integer minSearchVolume = 100;

    @Column(name = "max_keyword_difficulty")
    @Builder.Default
    private Integer maxKeywordDifficulty = 50;

    @Column(name = "exclude_keywords", columnDefinition = "TEXT[]")
    private String[] excludeKeywords;

    // Quality Gates
    @Column(name = "min_seo_score")
    @Builder.Default
    private Integer minSeoScore = 75;

    @Column(name = "require_human_review")
    @Builder.Default
    private Boolean requireHumanReview = true;

    @Column(name = "auto_publish_threshold")
    @Builder.Default
    private Integer autoPublishThreshold = 85;

    // Scheduling
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "preferred_publish_days", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> preferredPublishDays = List.of("TUESDAY", "THURSDAY");

    @Column(name = "preferred_publish_time")
    @Builder.Default
    private LocalTime preferredPublishTime = LocalTime.of(9, 0);

    @Column(length = 100)
    @Builder.Default
    private String timezone = "UTC";

    // Notifications
    @Column(name = "notify_on_draft")
    @Builder.Default
    private Boolean notifyOnDraft = true;

    @Column(name = "notify_on_publish")
    @Builder.Default
    private Boolean notifyOnPublish = true;

    @Column(name = "notification_emails", columnDefinition = "TEXT[]")
    private String[] notificationEmails;

    @Column(name = "slack_webhook_url", length = 500)
    private String slackWebhookUrl;

    // Limits
    @Column(name = "monthly_budget_tokens")
    private Integer monthlyBudgetTokens;

    @Column(name = "monthly_budget_dollars", precision = 10, scale = 2)
    private BigDecimal monthlyBudgetDollars;

    // Stats
    @Column(name = "articles_generated")
    @Builder.Default
    private Integer articlesGenerated = 0;

    @Column(name = "articles_published")
    @Builder.Default
    private Integer articlesPublished = 0;

    @Column(name = "tokens_used")
    @Builder.Default
    private Integer tokensUsed = 0;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void incrementArticlesGenerated() {
        this.articlesGenerated++;
    }

    public void incrementArticlesPublished() {
        this.articlesPublished++;
    }

    public void addTokensUsed(int tokens) {
        this.tokensUsed += tokens;
    }
}
