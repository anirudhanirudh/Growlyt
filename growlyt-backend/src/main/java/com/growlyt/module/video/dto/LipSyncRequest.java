package com.growlyt.module.video.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LipSyncRequest {

    @NotBlank(message = "Input type is required")
    private String inputType;

    @NotBlank(message = "Input URL is required")
    private String inputUrl;

    private AudioSource audioSource;

    private String providerCode;

    private LipSyncOptions options;

    @Data
    public static class AudioSource {
        private String type;
        private String text;
        private String voiceId;
        private String audioUrl;
        private String language;
    }

    @Data
    public static class LipSyncOptions {
        private String quality;
        private Boolean preserveOriginalAudio;
        private Boolean enhanceFace;
    }
}
