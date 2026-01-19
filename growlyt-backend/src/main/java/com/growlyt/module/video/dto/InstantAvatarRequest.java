package com.growlyt.module.video.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;

@Data
public class InstantAvatarRequest {

    @NotBlank(message = "Photo URL is required")
    private String photoUrl;

    @NotBlank(message = "Script text is required")
    @Size(max = 5000, message = "Script must be at most 5000 characters")
    private String scriptText;

    private String voiceId;

    private String providerCode;

    private String quality;

    private Map<String, Object> realismOptions;

    private String backgroundType;
    private String backgroundValue;

    private String emotionStyle;

    private Boolean generatePreviewOnly;
}
