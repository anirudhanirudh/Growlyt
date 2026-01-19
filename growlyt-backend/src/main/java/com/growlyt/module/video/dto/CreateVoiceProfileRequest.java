package com.growlyt.module.video.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateVoiceProfileRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    private String gender;
    private String ageRange;
    private String accent;

    @NotBlank(message = "Language is required")
    private String language;

    private String providerCode;
    private String providerVoiceId;

    private BigDecimal defaultSpeed;
    private BigDecimal defaultPitch;
    private BigDecimal defaultStability;
    private BigDecimal defaultSimilarityBoost;
    private BigDecimal emotionExaggeration;
}
