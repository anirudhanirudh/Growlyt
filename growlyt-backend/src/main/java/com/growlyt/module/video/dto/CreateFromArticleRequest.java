package com.growlyt.module.video.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;
import java.util.UUID;

@Data
public class CreateFromArticleRequest {

    @NotNull(message = "Article ID is required")
    private UUID articleId;

    private String videoType;
    private String videoFormat;
    private Integer targetDurationSeconds;

    private UUID avatarId;
    private UUID voiceId;
    private UUID templateId;

    private Map<String, Object> styleConfig;

    private String quality;
    private Boolean generateCaptions;
    private Boolean includeBackgroundMusic;

    private String providerCode;

    private Boolean generateScript;
}
