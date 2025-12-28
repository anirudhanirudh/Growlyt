package com.growlyt.module.cro.dto;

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
 * Response DTO for personalization rules.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Personalization rule details")
public class PersonalizationRuleResponse {

    @Schema(description = "Rule ID")
    private UUID id;

    @Schema(description = "Organization ID")
    private UUID organizationId;

    @Schema(description = "Website ID")
    private UUID websiteId;

    @Schema(description = "Rule name")
    private String name;

    @Schema(description = "Description")
    private String description;

    @Schema(description = "Is enabled")
    private Boolean isEnabled;

    @Schema(description = "Priority (higher = first)")
    private Integer priority;

    @Schema(description = "Targeting conditions")
    private List<Map<String, Object>> conditions;

    @Schema(description = "Target pages")
    private List<String> targetPages;

    @Schema(description = "Content changes")
    private List<Map<String, Object>> changes;

    @Schema(description = "Start date")
    private Instant startDate;

    @Schema(description = "End date")
    private Instant endDate;

    @Schema(description = "Total impressions")
    private Integer impressions;

    @Schema(description = "Total conversions")
    private Integer conversions;

    @Schema(description = "Conversion rate")
    private Double conversionRate;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    @Schema(description = "Created by user ID")
    private UUID createdBy;
}
