package com.growlyt.module.cro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for creating experiment variants.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create variant request")
public class CreateVariantRequest {

    @NotBlank(message = "Variant name is required")
    @Size(max = 100, message = "Variant name must be less than 100 characters")
    @Schema(description = "Variant name")
    private String name;

    @Schema(description = "Is this the control variant", defaultValue = "false")
    private Boolean isControl = false;

    @Min(value = 1, message = "Traffic weight must be at least 1%")
    @Max(value = 100, message = "Traffic weight cannot exceed 100%")
    @Schema(description = "Traffic weight percentage", defaultValue = "50")
    private Integer trafficWeight = 50;

    @Schema(description = "DOM changes: [{selector, property, value}]")
    private List<Map<String, Object>> changes;

    @Size(max = 2000, message = "Redirect URL must be less than 2000 characters")
    @Schema(description = "Redirect URL for redirect tests")
    private String redirectUrl;

    @Size(max = 1000, message = "Description must be less than 1000 characters")
    @Schema(description = "Description")
    private String description;
}
