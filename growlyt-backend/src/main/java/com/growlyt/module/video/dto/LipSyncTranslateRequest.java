package com.growlyt.module.video.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LipSyncTranslateRequest {

    @NotBlank(message = "Input URL is required")
    private String inputUrl;

    @NotBlank(message = "Source language is required")
    private String sourceLanguage;

    @NotBlank(message = "Target language is required")
    private String targetLanguage;

    private Boolean voiceCloning;
    private Boolean preserveEmotion;

    private String providerCode;
}
