package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for voice preview.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoicePreviewResponse {
    private String audioUrl;
    private String format;
    private Double audioDurationSeconds;
    private String voiceProvider;
    private String voiceId;
    private Integer qualityScore;
    private String provider; // Alias for voiceProvider
}
