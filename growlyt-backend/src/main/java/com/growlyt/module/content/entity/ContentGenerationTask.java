package com.growlyt.module.content.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Content generation task for async AI content creation.
 */
@Entity
@Table(name = "content_generation_tasks")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentGenerationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brief_id")
    private ContentBrief brief;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_keyword_id")
    private Keyword targetKeyword;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "content_type", columnDefinition = "content_type")
    private ContentType contentType;

    @Column(name = "target_word_count")
    @Builder.Default
    private Integer targetWordCount = 1500;

    @Column
    @Builder.Default
    private String tone = "professional_friendly";

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> options = new HashMap<>();

    @Column
    @Builder.Default
    private String status = "PENDING";

    @Column
    @Builder.Default
    private Integer progress = 0;

    @Column(name = "current_step")
    private String currentStep;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @Column(name = "processing_time_ms")
    private Integer processingTimeMs;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Status constants
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";

    // Step constants
    public static final String STEP_ANALYZING_COMPETITORS = "Analyzing competitors";
    public static final String STEP_CREATING_OUTLINE = "Creating outline";
    public static final String STEP_WRITING_INTRODUCTION = "Writing introduction";
    public static final String STEP_WRITING_BODY = "Writing body sections";
    public static final String STEP_SEO_OPTIMIZATION = "Adding SEO optimization";
    public static final String STEP_FINAL_REVIEW = "Final review";

    // Business methods

    public void start() {
        this.status = STATUS_IN_PROGRESS;
        this.startedAt = Instant.now();
        this.progress = 0;
        this.currentStep = STEP_ANALYZING_COMPETITORS;
    }

    public void updateProgress(int progress, String currentStep) {
        this.progress = progress;
        this.currentStep = currentStep;
    }

    public void complete(Article article) {
        this.status = STATUS_COMPLETED;
        this.completedAt = Instant.now();
        this.article = article;
        this.progress = 100;
        this.currentStep = "Complete";

        if (startedAt != null) {
            this.processingTimeMs = (int) (completedAt.toEpochMilli() - startedAt.toEpochMilli());
        }
    }

    public void fail(String errorMessage) {
        this.status = STATUS_FAILED;
        this.completedAt = Instant.now();
        this.errorMessage = errorMessage;

        if (startedAt != null) {
            this.processingTimeMs = (int) (completedAt.toEpochMilli() - startedAt.toEpochMilli());
        }
    }

    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    public boolean isFailed() {
        return STATUS_FAILED.equals(status);
    }

    public boolean isInProgress() {
        return STATUS_IN_PROGRESS.equals(status);
    }

    public int getEstimatedTimeSeconds() {
        // Estimate based on target word count and progress
        int baseTime = (targetWordCount != null ? targetWordCount : 1500) / 20; // ~75 seconds for 1500 words
        int remaining = (100 - (progress != null ? progress : 0)) * baseTime / 100;
        return Math.max(10, remaining);
    }
}
