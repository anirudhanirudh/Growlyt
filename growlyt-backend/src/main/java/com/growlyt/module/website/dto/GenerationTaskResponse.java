package com.growlyt.module.website.dto;

import com.growlyt.module.website.entity.GenerationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for website generation task status.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerationTaskResponse {

    private UUID taskId;
    private UUID websiteId;
    private String taskType;
    private GenerationStatus status;
    private int progress;
    private String currentStep;
    private List<String> stepsCompleted;
    private String errorMessage;
    private Instant startedAt;
    private Instant completedAt;
    private Instant estimatedCompletion;
    private Integer estimatedDurationSeconds;

    // Result summary (when completed)
    private ResultSummary result;

    /**
     * Result summary when generation completes.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResultSummary {
        private int pagesGenerated;
        private int sectionsGenerated;
        private int imagesGenerated;
        private String previewUrl;
        private Map<String, Object> metadata;
    }

    /**
     * Check if task is still in progress.
     */
    public boolean isInProgress() {
        return status == GenerationStatus.PENDING ||
               status == GenerationStatus.QUEUED ||
               status == GenerationStatus.IN_PROGRESS;
    }

    /**
     * Check if task is done (completed, failed, or cancelled).
     */
    public boolean isDone() {
        return status == GenerationStatus.COMPLETED ||
               status == GenerationStatus.FAILED ||
               status == GenerationStatus.CANCELLED;
    }
}
