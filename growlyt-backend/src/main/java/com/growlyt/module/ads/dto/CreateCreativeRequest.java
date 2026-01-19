package com.growlyt.module.ads.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
public class CreateCreativeRequest {
    @NotBlank(message = "Creative name is required")
    private String name;

    @NotBlank(message = "Creative type is required")
    private String creativeType;

    private String primaryText;
    private String headline;
    private String description;

    private String imageUrl;
    private String videoUrl;
    private String thumbnailUrl;

    private List<Map<String, Object>> carouselCards;

    private String dimensions;
    private String aspectRatio;

    private UUID sourceArticleId;
}
