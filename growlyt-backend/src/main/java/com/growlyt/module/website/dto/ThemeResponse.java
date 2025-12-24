package com.growlyt.module.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for theme details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThemeResponse {

    private UUID id;
    private String name;
    private String slug;
    private String description;

    // Preview
    private String previewImageUrl;
    private String previewUrl;

    // Defaults
    private Map<String, String> defaultColors;
    private Map<String, Object> defaultTypography;
    private Map<String, Object> defaultSettings;

    // Features
    private String[] features;
    private String[] categories;
    private String[] suitableFor;

    // Availability
    private Boolean isPremium;
    private Boolean isActive;

    // Usage
    private Long usageCount;

    // Timestamps
    private Instant createdAt;
}
