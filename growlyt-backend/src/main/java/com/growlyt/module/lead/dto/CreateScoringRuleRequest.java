package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.ScoringCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Create scoring rule request DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create scoring rule request")
public class CreateScoringRuleRequest {

    @NotBlank(message = "Rule name is required")
    @Schema(description = "Rule name", required = true)
    private String name;

    @Schema(description = "Rule description")
    private String description;

    @NotNull(message = "Category is required")
    @Schema(description = "Scoring category", required = true)
    private ScoringCategory category;

    @NotBlank(message = "Rule type is required")
    @Schema(description = "Rule type (e.g., PAGE_VIEW, FORM_SUBMIT)", required = true)
    private String ruleType;

    @NotNull(message = "Conditions are required")
    @Schema(description = "Rule conditions as JSON", required = true)
    private Map<String, Object> conditions;

    @NotNull(message = "Score delta is required")
    @Schema(description = "Score change when rule matches", required = true)
    private Integer scoreDelta;

    @Schema(description = "Maximum times rule can trigger per lead")
    private Integer maxOccurrences;

    @Schema(description = "Is rule active")
    private Boolean isActive;
}
