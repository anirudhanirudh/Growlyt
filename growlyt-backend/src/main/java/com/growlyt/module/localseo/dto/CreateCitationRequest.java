package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for creating a citation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create citation request")
public class CreateCitationRequest {

    @NotNull(message = "Directory ID is required")
    @Schema(description = "Directory ID", required = true)
    private UUID directoryId;

    @Schema(description = "Listing URL if already exists")
    private String listingUrl;

    @NotBlank(message = "Business name is required")
    @Schema(description = "Business name", required = true)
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
}
