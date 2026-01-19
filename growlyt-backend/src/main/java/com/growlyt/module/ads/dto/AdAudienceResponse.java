package com.growlyt.module.ads.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class AdAudienceResponse {
    private UUID id;
    private String name;
    private String description;
    private String audienceType;
    private String audienceTypeDisplayName;

    // Size
    private Long estimatedSizeMin;
    private Long estimatedSizeMax;
    private String estimatedSizeDisplay;

    // Demographics
    private Integer ageMin;
    private Integer ageMax;
    private List<String> genders;

    // Interests & Behaviors
    private List<Map<String, Object>> interests;
    private List<Map<String, Object>> behaviors;
    private List<String> jobTitles;
    private List<String> industries;

    // Custom/Lookalike
    private String sourceType;
    private Map<String, Object> sourceConfig;
    private UUID sourceAudienceId;
    private String sourceAudienceName;
    private Integer lookalikePercentage;

    // Platform References
    private Map<String, String> platformAudienceIds;

    // Usage
    private Integer useCount;
    private Instant lastUsedAt;

    private Instant createdAt;
    private Instant updatedAt;
}
