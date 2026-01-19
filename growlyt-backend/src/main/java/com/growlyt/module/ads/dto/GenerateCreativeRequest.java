package com.growlyt.module.ads.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class GenerateCreativeRequest {
    @NotBlank(message = "Creative type is required")
    private String creativeType;

    private String prompt;

    // For ad copy generation
    private String productName;
    private String productDescription;
    private String targetAudience;
    private String tone;
    private List<String> keywords;
    private String objective;

    // For image generation
    private String imageStyle;
    private String aspectRatio;
    private Integer width;
    private Integer height;

    // Source content
    private UUID sourceArticleId;

    // Generation options
    private Integer variations;
    private String preferredProvider;
}
