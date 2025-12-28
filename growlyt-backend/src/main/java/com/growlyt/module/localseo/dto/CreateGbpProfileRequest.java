package com.growlyt.module.localseo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for creating a GBP Profile.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create GBP Profile request")
public class CreateGbpProfileRequest {

    @NotBlank(message = "Business name is required")
    @Size(max = 255, message = "Business name must be at most 255 characters")
    @Schema(description = "Business name", required = true)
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
}
