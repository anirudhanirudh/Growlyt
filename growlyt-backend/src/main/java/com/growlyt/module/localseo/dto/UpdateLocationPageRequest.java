package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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
 * Request DTO for updating a location page.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Update location page request")
public class UpdateLocationPageRequest {

    @Pattern(regexp = "city|neighborhood|service_area|store", message = "Invalid page type")
    @Schema(description = "Page type")
    private String pageType;

    @Schema(description = "Page title")
    private String title;

    @Schema(description = "URL slug")
    private String slug;

    @Schema(description = "Location name")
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

    @Schema(description = "LocalBusiness schema")
    private Map<String, Object> localSchema;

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

    @Schema(description = "Testimonials")
    private List<Map<String, Object>> testimonials;

    @Schema(description = "FAQs")
    private List<Map<String, String>> faqs;
}
