package com.growlyt.module.video.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class GenerateShortsFromArticleRequest {

    @NotNull(message = "Article ID is required")
    private UUID articleId;

    @Min(value = 1, message = "Number of shorts must be at least 1")
    @Max(value = 10, message = "Number of shorts must be at most 10")
    private Integer count;

    @NotEmpty(message = "At least one target platform is required")
    private List<String> targetPlatforms;

    private String videoFormat;
    private Integer targetDurationSeconds;

    private UUID avatarId;
    private UUID voiceId;

    private String captionStyle;
    private String musicStyle;
}
