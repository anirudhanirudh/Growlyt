package com.growlyt.module.video.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
public class CreateVideoProjectRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 500, message = "Title must be at most 500 characters")
    private String title;

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    private String sourceType;
    private UUID sourceArticleId;
    private String sourceContent;

    @NotBlank(message = "Video type is required")
    private String videoType;

    @NotBlank(message = "Video format is required")
    private String videoFormat;

    private Integer targetDurationSeconds;
    private String language;

    private UUID avatarId;
    private UUID voiceId;
    private UUID templateId;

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
}
