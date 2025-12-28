package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Citation directory response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Citation directory details")
public class CitationDirectoryResponse {

    @Schema(description = "Directory ID")
    private UUID id;

    @Schema(description = "Directory name")
    private String name;

    @Schema(description = "Domain")
    private String domain;

    @Schema(description = "Description")
    private String description;

    @Schema(description = "Category: general, industry_specific, local")
    private String category;

    @Schema(description = "Industry")
    private String industry;

    @Schema(description = "Country code")
    private String country;

    @Schema(description = "Domain authority (0-100)")
    private Integer domainAuthority;

    @Schema(description = "Is free to submit")
    private Boolean isFree;

    @Schema(description = "Submission URL")
    private String submissionUrl;

    @Schema(description = "Submission type: manual, api, automated")
    private String submissionType;

    @Schema(description = "Average indexing days")
    private Integer avgIndexingDays;

    @Schema(description = "Requires verification")
    private Boolean requiresVerification;

    @Schema(description = "Supports images")
    private Boolean supportsImages;

    @Schema(description = "Supports hours")
    private Boolean supportsHours;

    @Schema(description = "Supports description")
    private Boolean supportsDescription;

    @Schema(description = "Logo URL")
    private String logoUrl;

    @Schema(description = "Priority (0-100)")
    private Integer priority;
}
