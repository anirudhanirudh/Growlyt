package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for creating a location page.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create location page request")
public class CreateLocationPageRequest {

    @Schema(description = "Website ID")
    private UUID websiteId;

    @Schema(description = "GBP Profile ID")
    private UUID gbpProfileId;

    @NotBlank(message = "Page type is required")
    @Pattern(regexp = "city|neighborhood|service_area|store", message = "Invalid page type")
    @Schema(description = "Page type", required = true)
    private String pageType;

    @NotBlank(message = "Title is required")
    @Schema(description = "Page title", required = true)
    private String title;

    @NotBlank(message = "Slug is required")
    @Schema(description = "URL slug", required = true)
    private String slug;

    @NotBlank(message = "Location name is required")
    @Schema(description = "Location name", required = true)
    private String locationName;

    @Schema(description = "City")
    private String city;

    @Schema(description = "State")
    private String state;

    @Schema(description = "ZIP code")
    private String zip;

    @Schema(description = "Country")
    private String country;

    @Schema(description = "Latitude")
    private BigDecimal latitude;

    @Schema(description = "Longitude")
    private BigDecimal longitude;

    @Schema(description = "Content sections")
    private List<Map<String, Object>> contentSections;

    @Schema(description = "Meta title")
    private String metaTitle;

    @Schema(description = "Meta description")
    private String metaDescription;

    @Schema(description = "Target keywords")
    private List<String> targetKeywords;

    @Schema(description = "Hero image URL")
    private String heroImageUrl;

    @Schema(description = "Gallery images")
    private List<String> galleryImages;
}
