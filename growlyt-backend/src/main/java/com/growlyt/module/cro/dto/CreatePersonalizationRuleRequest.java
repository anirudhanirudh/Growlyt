package com.growlyt.module.cro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for creating personalization rules.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create personalization rule request")
public class CreatePersonalizationRuleRequest {

    @NotNull(message = "Website ID is required")
    @Schema(description = "Website ID")
    private UUID websiteId;

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must be less than 255 characters")
    @Schema(description = "Rule name")
    private String name;

    @Size(max = 2000, message = "Description must be less than 2000 characters")
    @Schema(description = "Description")
    private String description;

    @Schema(description = "Is enabled", defaultValue = "true")
    private Boolean isEnabled = true;

    @Min(value = 0, message = "Priority must be non-negative")
    @Max(value = 100, message = "Priority cannot exceed 100")
    @Schema(description = "Priority (higher = first)", defaultValue = "50")
    private Integer priority = 50;

    @NotNull(message = "Conditions are required")
    @Size(min = 1, message = "At least one condition is required")
    @Schema(description = "Targeting conditions: [{type, operator, value}]")
    private List<Map<String, Object>> conditions;

    @Schema(description = "Target pages")
    private List<String> targetPages;

    @NotNull(message = "Changes are required")
    @Size(min = 1, message = "At least one change is required")
    @Schema(description = "Content changes: [{selector, property, value}]")
    private List<Map<String, Object>> changes;

    @Schema(description = "Start date")
    private Instant startDate;

    @Schema(description = "End date")
    private Instant endDate;
}
