package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * GBP Profile response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Google Business Profile details")
public class GbpProfileResponse {

    @Schema(description = "Profile ID")
    private UUID id;

    @Schema(description = "Google location ID")
    private String googleLocationId;

    @Schema(description = "Business name")
    private String businessName;

    @Schema(description = "Primary category")
    private String categoryPrimary;

    @Schema(description = "Secondary categories")
    private List<String> categoriesSecondary;

    @Schema(description = "Business address")
    private Map<String, String> address;

    @Schema(description = "Phone number")
    private String phone;

    @Schema(description = "Website URL")
    private String website;

    @Schema(description = "Full description")
    private String description;

    @Schema(description = "Short description (750 chars max)")
    private String shortDescription;

    @Schema(description = "Business hours")
    private Map<String, Object> hours;

    @Schema(description = "Special hours")
    private List<Map<String, Object>> specialHours;

    @Schema(description = "Business attributes")
    private Map<String, Object> attributes;

    @Schema(description = "Services offered")
    private List<Map<String, Object>> services;

    @Schema(description = "Products")
    private List<Map<String, Object>> products;

    @Schema(description = "Photos")
    private List<Map<String, Object>> photos;

    @Schema(description = "Logo URL")
    private String logoUrl;

    @Schema(description = "Cover image URL")
    private String coverUrl;

    @Schema(description = "Verification status")
    private String verificationStatus;

    @Schema(description = "Last synced timestamp")
    private Instant lastSyncedAt;

    @Schema(description = "Optimization score (0-100)")
    private Integer optimizationScore;

    @Schema(description = "Optimization issues and recommendations")
    private List<OptimizationIssue> optimizationIssues;

    @Schema(description = "Is connected to Google")
    private Boolean isConnected;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OptimizationIssue {
        private String field;
        private String issue;
        private String recommendation;
        private String severity; // low, medium, high
    }
}
