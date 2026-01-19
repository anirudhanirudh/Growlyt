package com.growlyt.module.video.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ShortFormResponse {
    private UUID id;
    private UUID projectId;
    private UUID sourceArticleId;
    private String sourceArticleTitle;

    private String hookText;
    private String script;

    private List<String> targetPlatforms;
    private String videoFormat;
    private Integer targetDurationSeconds;

    private UUID avatarId;
    private String avatarName;
    private UUID voiceId;
    private String voiceName;

    private String captionStyle;
    private String musicStyle;

    private String status;
    private Integer progress;
    private String errorMessage;

    private String videoUrl;
    private String thumbnailUrl;

    private Instant scheduledAt;

    private Integer hookScore;
    private Integer engagementPrediction;

    private Instant createdAt;
}
