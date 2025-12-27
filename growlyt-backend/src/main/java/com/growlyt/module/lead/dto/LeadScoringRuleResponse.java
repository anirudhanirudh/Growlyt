package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.LeadScoringRule;
import com.growlyt.module.lead.entity.ScoringCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Lead scoring rule response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Lead scoring rule response")
public class LeadScoringRuleResponse {

    @Schema(description = "Rule ID")
    private UUID id;

    @Schema(description = "Organization ID (null for default rules)")
    private UUID organizationId;

    @Schema(description = "Rule name")
    private String name;

    @Schema(description = "Rule description")
    private String description;

    @Schema(description = "Scoring category")
    private ScoringCategory category;

    @Schema(description = "Rule type")
    private String ruleType;

    @Schema(description = "Rule conditions")
    private Map<String, Object> conditions;

    @Schema(description = "Score change when rule matches")
    private Integer scoreDelta;

    @Schema(description = "Maximum times rule can trigger per lead")
    private Integer maxOccurrences;

    @Schema(description = "Is rule active")
    private Boolean isActive;

    @Schema(description = "Is default rule")
    private Boolean isDefault;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    /**
     * Create from entity.
     */
    public static LeadScoringRuleResponse from(LeadScoringRule rule) {
        return LeadScoringRuleResponse.builder()
                .id(rule.getId())
                .organizationId(rule.getOrganizationId())
                .name(rule.getName())
                .description(rule.getDescription())
                .category(rule.getCategory())
                .ruleType(rule.getRuleType())
                .conditions(rule.getConditions())
                .scoreDelta(rule.getScoreDelta())
                .maxOccurrences(rule.getMaxOccurrences())
                .isActive(rule.getIsActive())
                .isDefault(rule.getIsDefault())
                .createdAt(rule.getCreatedAt())
                .updatedAt(rule.getUpdatedAt())
                .build();
    }
}
