package com.growlyt.module.onboarding.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tracks async AI generation tasks.
 */
@Entity
@Table(name = "ai_generation_tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiGenerationTask {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";

    public static final String TYPE_PROFILE = "PROFILE";
    public static final String TYPE_PERSONAS = "PERSONAS";
    public static final String TYPE_AUDIT = "AUDIT";
    public static final String TYPE_URL_ANALYSIS = "URL_ANALYSIS";
    public static final String TYPE_DOCUMENT_ANALYSIS = "DOCUMENT_ANALYSIS";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    // ========== Task Definition ==========

    @Column(name = "task_type", nullable = false, length = 100)
    private String taskType;

    @Type(JsonType.class)
    @Column(name = "task_input", nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> taskInput = new HashMap<>();

    // ========== Status ==========

    @Column(length = 50)
    @Builder.Default
    private String status = STATUS_PENDING;

    @Column
    @Builder.Default
    private Integer progress = 0;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    // ========== Result ==========

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> result;

    @Column(name = "result_type", length = 100)
    private String resultType;

    // ========== Timing ==========

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "estimated_duration_seconds")
    private Integer estimatedDurationSeconds;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "expires_at")
    @Builder.Default
    private Instant expiresAt = Instant.now().plusSeconds(86400); // 24 hours

    // ========== Helper Methods ==========

    /**
     * Check if task is pending.
     */
    public boolean isPending() {
        return STATUS_PENDING.equals(status);
    }

    /**
     * Check if task is processing.
     */
    public boolean isProcessing() {
        return STATUS_PROCESSING.equals(status);
    }

    /**
     * Check if task is completed.
     */
    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    /**
     * Check if task has failed.
     */
    public boolean isFailed() {
        return STATUS_FAILED.equals(status);
    }

    /**
     * Check if task has expired.
     */
    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }

    /**
     * Start processing.
     */
    public void startProcessing() {
        this.status = STATUS_PROCESSING;
        this.startedAt = Instant.now();
        this.progress = 0;
    }

    /**
     * Update progress.
     */
    public void updateProgress(int progress) {
        this.progress = Math.min(100, Math.max(0, progress));
    }

    /**
     * Complete successfully with result.
     */
    public void complete(Map<String, Object> result, String resultType) {
        this.status = STATUS_COMPLETED;
        this.completedAt = Instant.now();
        this.progress = 100;
        this.result = result;
        this.resultType = resultType;
    }

    /**
     * Mark as failed.
     */
    public void fail(String errorMessage) {
        this.status = STATUS_FAILED;
        this.completedAt = Instant.now();
        this.errorMessage = errorMessage;
    }

    /**
     * Get elapsed time in seconds.
     */
    public Long getElapsedSeconds() {
        if (startedAt == null) return null;
        Instant end = completedAt != null ? completedAt : Instant.now();
        return java.time.Duration.between(startedAt, end).getSeconds();
    }

    /**
     * Get estimated remaining time in seconds.
     */
    public Integer getEstimatedRemainingSeconds() {
        if (estimatedDurationSeconds == null || progress == 0) return estimatedDurationSeconds;
        Long elapsed = getElapsedSeconds();
        if (elapsed == null || progress >= 100) return 0;

        // Estimate based on current progress
        double estimatedTotal = elapsed / (progress / 100.0);
        return (int) Math.max(0, estimatedTotal - elapsed);
    }

    /**
     * Get organization ID.
     */
    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }

    /**
     * Get a specific input value.
     */
    @SuppressWarnings("unchecked")
    public <T> T getInputValue(String key, Class<T> type) {
        if (taskInput == null) return null;
        Object value = taskInput.get(key);
        return type.isInstance(value) ? (T) value : null;
    }

    /**
     * Get a specific result value.
     */
    @SuppressWarnings("unchecked")
    public <T> T getResultValue(String key, Class<T> type) {
        if (result == null) return null;
        Object value = result.get(key);
        return type.isInstance(value) ? (T) value : null;
    }
}
