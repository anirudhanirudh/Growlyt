package com.growlyt.module.video.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Async video generation task for tracking job progress.
 */
@Entity
@Table(name = "video_generation_tasks")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoGenerationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "task_type", nullable = false)
    private String taskType;

    @Column(name = "entity_id")
    private UUID entityId;

    @Column(name = "entity_type")
    private String entityType;

    @Column(name = "input_url", columnDefinition = "TEXT")
    private String inputUrl;

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    @Type(JsonType.class)
    @Column(name = "input_config", columnDefinition = "jsonb")
    private Map<String, Object> inputConfig;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id")
    private AiVideoProvider provider;

    @Column(name = "provider_code")
    private String providerCode;

    @Column(name = "provider_task_id")
    private String providerTaskId;

    @Column
    @Builder.Default
    private String status = "PENDING";

    @Column
    @Builder.Default
    private Integer progress = 0;

    @Column(name = "current_step")
    private String currentStep;

    @Type(JsonType.class)
    @Column(name = "input_data", columnDefinition = "jsonb")
    private Map<String, Object> inputData;

    @Type(JsonType.class)
    @Column(name = "output_data", columnDefinition = "jsonb")
    private Map<String, Object> outputData;

    @Column(name = "output_url", columnDefinition = "TEXT")
    private String outputUrl;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "error_code")
    private String errorCode;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "max_retries")
    @Builder.Default
    private Integer maxRetries = 3;

    @Column(name = "queued_at")
    private Instant queuedAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "estimated_completion_at")
    private Instant estimatedCompletionAt;

    @Column(name = "processing_time_seconds")
    private Integer processingTimeSeconds;

    @Column(name = "estimated_cost_usd", precision = 10, scale = 4)
    private BigDecimal estimatedCostUsd;

    @Column(name = "actual_cost_usd", precision = 10, scale = 4)
    private BigDecimal actualCostUsd;

    @Column(name = "credits_estimated")
    private Integer creditsEstimated;

    @Column(name = "credits_used")
    private Integer creditsUsed;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public TaskStatus getStatusEnum() {
        try {
            return TaskStatus.valueOf(status);
        } catch (Exception e) {
            return TaskStatus.PENDING;
        }
    }

    public TaskType getTaskTypeEnum() {
        try {
            return TaskType.valueOf(taskType);
        } catch (Exception e) {
            return TaskType.FULL_VIDEO;
        }
    }

    public void queue() {
        this.status = TaskStatus.QUEUED.name();
        this.queuedAt = Instant.now();
    }

    public void start() {
        this.status = TaskStatus.PROCESSING.name();
        this.startedAt = Instant.now();
    }

    public void updateProgress(int progress, String step) {
        this.progress = progress;
        this.currentStep = step;
    }

    public void complete(String outputUrl, Map<String, Object> outputData) {
        this.status = TaskStatus.COMPLETED.name();
        this.outputUrl = outputUrl;
        this.outputData = outputData;
        this.completedAt = Instant.now();
        this.progress = 100;
        if (startedAt != null) {
            this.processingTimeSeconds = (int) java.time.Duration.between(startedAt, completedAt).getSeconds();
        }
    }

    public void fail(String errorMessage, String errorCode) {
        this.status = TaskStatus.FAILED.name();
        this.errorMessage = errorMessage;
        this.errorCode = errorCode;
        this.completedAt = Instant.now();
    }

    public void cancel() {
        this.status = TaskStatus.CANCELLED.name();
        this.completedAt = Instant.now();
    }

    public boolean canRetry() {
        return retryCount < maxRetries && getStatusEnum() == TaskStatus.FAILED;
    }

    public void incrementRetry() {
        this.retryCount = (retryCount != null ? retryCount : 0) + 1;
        this.status = TaskStatus.PENDING.name();
        this.errorMessage = null;
        this.errorCode = null;
    }

    /**
     * Task status states.
     */
    public enum TaskStatus {
        PENDING,
        QUEUED,
        PROCESSING,
        COMPLETED,
        FAILED,
        CANCELLED
    }

    /**
     * Task types.
     */
    public enum TaskType {
        FULL_VIDEO,
        SCENE,
        SHORT_FORM,
        AVATAR_PREVIEW,
        VOICE_SYNTHESIS,
        LIPSYNC,
        TRANSLATION,
        PHOTO_ANALYSIS
    }
}
