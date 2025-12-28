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
 * Citation response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Business citation details")
public class CitationResponse {

    @Schema(description = "Citation ID")
    private UUID id;

    @Schema(description = "Directory ID")
    private UUID directoryId;

    @Schema(description = "Directory name")
    private String directoryName;

    @Schema(description = "Directory domain")
    private String directoryDomain;

    @Schema(description = "Directory logo URL")
    private String directoryLogoUrl;

    @Schema(description = "Listing URL")
    private String listingUrl;

    @Schema(description = "Business name on listing")
    private String businessName;

    @Schema(description = "Address line 1")
    private String addressLine1;

    @Schema(description = "Address line 2")
    private String addressLine2;

    @Schema(description = "City")
    private String city;

    @Schema(description = "State")
    private String state;

    @Schema(description = "ZIP code")
    private String zip;

    @Schema(description = "Country")
    private String country;

    @Schema(description = "Phone number")
    private String phone;

    @Schema(description = "Website URL")
    private String website;

    @Schema(description = "Description")
    private String description;

    @Schema(description = "Categories")
    private List<String> categories;

    @Schema(description = "NAP match score (0-100)")
    private Integer napMatchScore;

    @Schema(description = "NAP issues found")
    private List<NapIssue> napIssues;

    @Schema(description = "Status: pending, submitted, live, error, not_found, needs_update")
    private String status;

    @Schema(description = "Submission type: manual, automated")
    private String submissionType;

    @Schema(description = "Submitted timestamp")
    private Instant submittedAt;

    @Schema(description = "Verified timestamp")
    private Instant verifiedAt;

    @Schema(description = "Last checked timestamp")
    private Instant lastCheckedAt;

    @Schema(description = "Error message if any")
    private String errorMessage;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NapIssue {
        private String field;
        private String expected;
        private String found;
        private String severity; // low, medium, high
    }
}
