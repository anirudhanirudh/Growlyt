package com.growlyt.module.reporting.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.growlyt.module.reporting.entity.DateRangeType;
import com.growlyt.module.reporting.entity.ReportType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for report data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Report response")
public class ReportResponse {

    @Schema(description = "Report ID")
    private UUID id;

    @Schema(description = "Report name")
    private String name;

    @Schema(description = "Report description")
    private String description;

    @Schema(description = "Report type")
    private ReportType reportType;

    @Schema(description = "Template ID")
    private String templateId;

    @Schema(description = "Report sections")
    private List<Map<String, Object>> sections;

    @Schema(description = "Date range type")
    private DateRangeType dateRangeType;

    @Schema(description = "Custom start date")
    private LocalDate customStartDate;

    @Schema(description = "Custom end date")
    private LocalDate customEndDate;

    @Schema(description = "Include AI insights")
    private Boolean includeAiInsights;

    @Schema(description = "Include recommendations")
    private Boolean includeRecommendations;

    @Schema(description = "Branding settings")
    private Map<String, Object> branding;

    @Schema(description = "Is a template")
    private Boolean isTemplate;

    @Schema(description = "Created at")
    private Instant createdAt;

    @Schema(description = "Updated at")
    private Instant updatedAt;

    @Schema(description = "Created by user ID")
    private UUID createdBy;
}
