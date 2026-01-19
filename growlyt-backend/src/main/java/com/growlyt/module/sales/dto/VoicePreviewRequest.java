package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for voice preview generation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoicePreviewRequest {

    @NotBlank(message = "Text is required")
    private String text;

    private String provider;
    private String voiceId;
    private Double rate;
    private Double pitch;
    private String emotion;
    private String outputFormat;
}
