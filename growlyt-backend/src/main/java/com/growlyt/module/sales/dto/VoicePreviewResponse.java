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
    private Double durationSeconds;
    private String voiceProvider;
    private Integer qualityScore;
}
