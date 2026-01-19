package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class AdCreativeResponse {
    private UUID id;
    private String name;
    private String creativeType;
    private String creativeTypeDisplayName;

    // Content
    private String primaryText;
    private String headline;
    private String description;

    // Media
    private String imageUrl;
    private String videoUrl;
    private String thumbnailUrl;
    private List<Map<String, Object>> carouselCards;

    // Specs
    private String dimensions;
    private String aspectRatio;
    private Long fileSizeBytes;
    private Integer durationSeconds;

    // AI Generation
    private Boolean aiGenerated;
    private String generationPrompt;
    private Map<String, Object> generationConfig;
    private UUID sourceArticleId;
    private String sourceArticleTitle;

    // Testing
    private String testGroup;
    private Integer performanceScore;

    // Usage
    private Integer useCount;
    private List<String> platformsUsed;

    private Instant createdAt;
    private Instant updatedAt;
}
