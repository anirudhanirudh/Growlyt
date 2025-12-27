package com.growlyt.module.lead.dto;

import com.growlyt.module.lead.entity.LeadTemperature;
import com.growlyt.module.lead.entity.ScoringCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Lead score breakdown response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Lead score breakdown response")
public class ScoreBreakdownResponse {

    @Schema(description = "Lead ID")
    private UUID leadId;

    @Schema(description = "Total score")
    private Integer totalScore;

    @Schema(description = "Temperature based on score")
    private LeadTemperature temperature;

    @Schema(description = "Fit score component")
    private Integer fitScore;

    @Schema(description = "Engagement score component")
    private Integer engagementScore;

    @Schema(description = "Score breakdown by category")
    private List<CategoryBreakdown> categoryBreakdown;

    @Schema(description = "Recent score changes")
    private List<ScoreChange> recentChanges;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryBreakdown {
        private ScoringCategory category;
        private String categoryName;
        private Integer score;
        private Integer maxPossible;
        private List<RuleContribution> rules;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RuleContribution {
        private UUID ruleId;
        private String ruleName;
        private Integer scoreDelta;
        private Integer occurrences;
        private Integer totalContribution;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoreChange {
        private String trigger;
        private Integer scoreDelta;
        private Integer newScore;
        private String timestamp;
    }
}
