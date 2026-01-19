package com.growlyt.module.video.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SynthesizeVoiceRequest {

    @NotBlank(message = "Text is required")
    @Size(max = 10000, message = "Text must be at most 10000 characters")
    private String text;

    private BigDecimal speed;
    private BigDecimal pitch;
    private BigDecimal stability;
    private BigDecimal similarityBoost;

    private String emotion;

    private String outputFormat;
}
