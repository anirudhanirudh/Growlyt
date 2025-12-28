package com.growlyt.module.cro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for form analytics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Form analytics details")
public class FormAnalyticsResponse {

    @Schema(description = "Analytics ID")
    private UUID id;

    @Schema(description = "Website ID")
    private UUID websiteId;

    @Schema(description = "Form ID")
    private String formId;

    @Schema(description = "Page URL")
    private String pageUrl;

    @Schema(description = "Date range start")
    private LocalDate startDate;

    @Schema(description = "Date range end")
    private LocalDate endDate;

    @Schema(description = "Total form views")
    private Integer totalViews;

    @Schema(description = "Total form starts")
    private Integer totalStarts;

    @Schema(description = "Total form submissions")
    private Integer totalSubmissions;

    @Schema(description = "Total form abandons")
    private Integer totalAbandons;

    @Schema(description = "View to start rate")
    private Double startRate;

    @Schema(description = "Conversion rate")
    private Double conversionRate;

    @Schema(description = "Abandonment rate")
    private Double abandonmentRate;

    @Schema(description = "Average time to complete (seconds)")
    private Integer avgTimeToComplete;

    @Schema(description = "Per-field analytics")
    private List<Map<String, Object>> fieldAnalytics;

    @Schema(description = "Drop-off points")
    private List<Map<String, Object>> dropOffPoints;
}
