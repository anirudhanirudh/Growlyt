package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class VideoProjectResponse {
    private UUID id;
    private String title;
    private String description;

    private String sourceType;
    private UUID sourceArticleId;
    private String sourceArticleTitle;

    private String videoType;
    private String videoFormat;
    private Integer targetDurationSeconds;
    private String language;

    private UUID avatarId;
    private String avatarName;
    private String avatarThumbnailUrl;

    private UUID voiceId;
    private String voiceName;

    private UUID templateId;
    private String templateName;

    private Map<String, Object> styleConfig;
    private Map<String, Object> brandConfig;

    private String script;
    private List<Map<String, Object>> scriptSections;

    private String quality;
    private Boolean generateCaptions;
    private String captionStyle;
    private Boolean includeBackgroundMusic;
    private BigDecimal backgroundMusicVolume;

    private String providerCode;

    private String status;
    private Integer progress;
    private String currentStep;
    private String errorMessage;

    private String outputUrl;
    private String outputUrlWebm;
    private String outputThumbnailUrl;
    private List<String> outputThumbnails;
    private String outputCaptionsSrtUrl;
    private Integer outputDurationSeconds;
    private Long outputFileSizeBytes;
    private String outputResolution;

    private Integer lipSyncScore;
    private Integer realismScore;
    private Integer overallQualityScore;

    private BigDecimal generationCostUsd;
    private Integer creditsUsed;

    private Instant generationStartedAt;
    private Instant generationCompletedAt;
    private Integer processingTimeSeconds;

    private UUID createdById;
    private String createdByName;

    private Integer sceneCount;

    private Instant createdAt;
    private Instant updatedAt;
}
