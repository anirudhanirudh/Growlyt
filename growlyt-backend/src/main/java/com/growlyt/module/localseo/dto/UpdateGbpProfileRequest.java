package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for updating a GBP Profile.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Update GBP Profile request")
public class UpdateGbpProfileRequest {

    @Size(max = 255, message = "Business name must be at most 255 characters")
    @Schema(description = "Business name")
    private String businessName;

    @Schema(description = "Primary business category")
    private String categoryPrimary;

    @Schema(description = "Secondary categories")
    private List<String> categoriesSecondary;

    @Schema(description = "Business address")
    private Map<String, String> address;

    @Schema(description = "Phone number")
    private String phone;

    @Schema(description = "Website URL")
    private String website;

    @Size(max = 750, message = "Short description must be at most 750 characters")
    @Schema(description = "Short description")
    private String shortDescription;

    @Schema(description = "Full description")
    private String description;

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

    @Schema(description = "Logo URL")
    private String logoUrl;

    @Schema(description = "Cover image URL")
    private String coverUrl;
}
