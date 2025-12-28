package com.growlyt.module.cro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for CRO dashboard.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "CRO dashboard data")
public class CroDashboardResponse {

    @Schema(description = "Summary metrics")
    private CroSummaryMetrics summary;

    @Schema(description = "Active experiments")
    private List<ExperimentResponse> activeExperiments;

    @Schema(description = "Recent session highlights")
    private List<SessionRecordingResponse> recentSessions;

    @Schema(description = "Top recommendations")
    private List<CroRecommendationResponse> topRecommendations;

    @Schema(description = "Form performance summary")
    private List<FormAnalyticsResponse> formPerformance;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "CRO summary metrics")
    public static class CroSummaryMetrics {

        @Schema(description = "Number of running experiments")
        private Long runningExperiments;

        @Schema(description = "Total visitors in experiments")
        private Long experimentVisitors;

        @Schema(description = "Total sessions recorded")
        private Long totalSessions;

        @Schema(description = "Average session duration (seconds)")
        private Double avgSessionDuration;

        @Schema(description = "Session conversion rate")
        private Double sessionConversionRate;

        @Schema(description = "Frustrated session count")
        private Long frustratedSessions;

        @Schema(description = "Active personalization rules")
        private Long activePersonalizationRules;

        @Schema(description = "Pending recommendations")
        private Long pendingRecommendations;

        @Schema(description = "High-impact recommendations")
        private Long highImpactRecommendations;

        @Schema(description = "Overall form conversion rate")
        private Double formConversionRate;
    }
}
