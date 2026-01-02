package com.growlyt.module.differentiation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for industry vertical.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndustryVerticalResponse {

    private UUID id;
    private String code;
    private String name;
    private String description;
    private String icon;
    private Boolean isActive;
    private String defaultTone;
    private Integer defaultContentLength;
    private List<String> complianceRequirements;
    private List<String> seedKeywords;
    private Integer organizationCount;
    private Integer templateCount;
    private Instant createdAt;
    private Instant updatedAt;
}
