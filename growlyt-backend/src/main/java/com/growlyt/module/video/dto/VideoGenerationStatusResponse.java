package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class VideoGenerationStatusResponse {
    private UUID projectId;
    private UUID taskId;

    private String status;
    private Integer progress;
    private String currentStep;
    private String message;

    private List<GenerationStage> stages;

    private String providerCode;
    private String providerTaskId;

    private Integer estimatedTimeRemainingSeconds;
    private Instant estimatedCompletionAt;

    private String outputUrl;
    private String videoUrl;
    private String thumbnailUrl;
    private Integer outputDurationSeconds;

    private Integer lipSyncScore;
    private Integer realismScore;
    private Integer overallQualityScore;

    private BigDecimal cost;
    private Integer creditsUsed;

    private String errorMessage;
    private String errorCode;

    private Instant startedAt;
    private Instant completedAt;
    private Integer processingTimeSeconds;

    @Data
    @Builder
    public static class GenerationStage {
        private String name;
        private String status;
        private Integer progress;
        private Integer durationSeconds;
        private String message;
    }
}
