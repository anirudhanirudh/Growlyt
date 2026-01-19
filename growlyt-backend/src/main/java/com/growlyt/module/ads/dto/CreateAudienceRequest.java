package com.growlyt.module.ads.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
public class CreateAudienceRequest {
    @NotBlank(message = "Audience name is required")
    private String name;

    private String description;

    @NotBlank(message = "Audience type is required")
    private String audienceType;

    // Demographics
    private Integer ageMin;
    private Integer ageMax;
    private List<String> genders;
    private List<String> locations;

    // Interests & Behaviors
    private List<Map<String, Object>> interests;
    private List<Map<String, Object>> behaviors;
    private List<String> jobTitles;
    private List<String> industries;

    // Custom Audience
    private String sourceType;
    private Map<String, Object> sourceConfig;

    // Lookalike
    private UUID sourceAudienceId;
    private Integer lookalikePercentage;
}
