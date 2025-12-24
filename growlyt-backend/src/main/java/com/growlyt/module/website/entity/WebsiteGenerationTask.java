package com.growlyt.module.website.entity;

import com.growlyt.module.onboarding.entity.BusinessProfile;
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
 * Website generation task entity for async AI website generation.
 */
@Entity
@Table(name = "website_generation_tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsiteGenerationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id")
    private Website website;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_profile_id")
    private BusinessProfile businessProfile;

    // ========== Task Info ==========

    @Column(name = "task_type", nullable = false, length = 100)
    private String taskType; // COMPANY_SITE, BLOG_SITE, REGENERATE_PAGE, REGENERATE_SECTION

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> config = new HashMap<>();

    // ========== Status ==========

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "generation_status")
    @Builder.Default
    private GenerationStatus status = GenerationStatus.PENDING;

    @Column
    @Builder.Default
    private Integer progress = 0;

    @Column(name = "current_step")
    private String currentStep;

    @Type(ListArrayType.class)
    @Column(name = "steps_completed", columnDefinition = "TEXT[]")
    @Builder.Default
    private List<String> stepsCompleted = new ArrayList<>();

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Type(JsonType.class)
    @Column(name = "error_details", columnDefinition = "jsonb")
    private Map<String, Object> errorDetails;

    // ========== Result ==========

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> result;

    // ========== Timing ==========

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "estimated_completion")
    private Instant estimatedCompletion;

    @Column(name = "estimated_duration_seconds")
    private Integer estimatedDurationSeconds;

    // ========== Timestamps ==========

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "expires_at")
    @Builder.Default
    private Instant expiresAt = Instant.now().plusSeconds(24 * 60 * 60);

    // ========== Helper Methods ==========

    /**
     * Get the organization ID.
     */
    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }

    /**
     * Get the website ID.
     */
    public UUID getWebsiteId() {
        return website != null ? website.getId() : null;
    }

    /**
     * Check if the task is pending.
     */
    public boolean isPending() {
        return status == GenerationStatus.PENDING || status == GenerationStatus.QUEUED;
    }

    /**
     * Check if the task is in progress.
     */
    public boolean isInProgress() {
        return status == GenerationStatus.IN_PROGRESS;
    }

    /**
     * Check if the task is completed.
     */
    public boolean isCompleted() {
        return status == GenerationStatus.COMPLETED;
    }

    /**
     * Check if the task failed.
     */
    public boolean isFailed() {
        return status == GenerationStatus.FAILED;
    }

    /**
     * Check if the task is cancelled.
     */
    public boolean isCancelled() {
        return status == GenerationStatus.CANCELLED;
    }

    /**
     * Check if the task is done (completed, failed, or cancelled).
     */
    public boolean isDone() {
        return status == GenerationStatus.COMPLETED ||
               status == GenerationStatus.FAILED ||
               status == GenerationStatus.CANCELLED;
    }

    /**
     * Check if the task has expired.
     */
    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }

    /**
     * Get duration in seconds.
     */
    public Long getDurationSeconds() {
        if (startedAt == null) return null;
        Instant endTime = completedAt != null ? completedAt : Instant.now();
        return endTime.getEpochSecond() - startedAt.getEpochSecond();
    }

    /**
     * Queue the task.
     */
    public void queue() {
        this.status = GenerationStatus.QUEUED;
    }

    /**
     * Start the task.
     */
    public void start() {
        this.status = GenerationStatus.IN_PROGRESS;
        this.startedAt = Instant.now();
        if (estimatedDurationSeconds != null) {
            this.estimatedCompletion = Instant.now().plusSeconds(estimatedDurationSeconds);
        }
    }

    /**
     * Update progress.
     */
    public void updateProgress(int progress, String currentStep) {
        this.progress = Math.min(100, Math.max(0, progress));
        this.currentStep = currentStep;
    }

    /**
     * Complete a step.
     */
    public void completeStep(String stepName) {
        if (this.stepsCompleted == null) {
            this.stepsCompleted = new ArrayList<>();
        }
        this.stepsCompleted.add(stepName);
    }

    /**
     * Complete the task.
     */
    public void complete(Map<String, Object> result) {
        this.status = GenerationStatus.COMPLETED;
        this.progress = 100;
        this.completedAt = Instant.now();
        this.result = result;
    }

    /**
     * Fail the task.
     */
    public void fail(String errorMessage, Map<String, Object> errorDetails) {
        this.status = GenerationStatus.FAILED;
        this.completedAt = Instant.now();
        this.errorMessage = errorMessage;
        this.errorDetails = errorDetails;
    }

    /**
     * Cancel the task.
     */
    public void cancel() {
        this.status = GenerationStatus.CANCELLED;
        this.completedAt = Instant.now();
    }

    /**
     * Check if this is a company site generation task.
     */
    public boolean isCompanySiteTask() {
        return "COMPANY_SITE".equals(taskType);
    }

    /**
     * Check if this is a blog site generation task.
     */
    public boolean isBlogSiteTask() {
        return "BLOG_SITE".equals(taskType);
    }

    /**
     * Get config value.
     */
    public Object getConfigValue(String key) {
        return config != null ? config.get(key) : null;
    }

    /**
     * Get theme ID from config.
     */
    public UUID getThemeId() {
        Object themeId = getConfigValue("themeId");
        if (themeId instanceof String) {
            return UUID.fromString((String) themeId);
        }
        return null;
    }
}
