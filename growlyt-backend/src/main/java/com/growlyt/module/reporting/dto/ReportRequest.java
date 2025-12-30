package com.growlyt.module.reporting.dto;

import com.growlyt.module.reporting.entity.DateRangeType;
import com.growlyt.module.reporting.entity.ReportType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Request DTO for creating a report.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Report creation request")
public class ReportRequest {

    @NotBlank(message = "Report name is required")
    @Schema(description = "Report name", example = "Monthly Marketing Report")
    private String name;

    @Schema(description = "Report description")
    private String description;

    @NotNull(message = "Report type is required")
    @Schema(description = "Report type", example = "MONTHLY_PERFORMANCE")
    private ReportType reportType;

    @Schema(description = "Template ID to base report on")
    private String templateId;

    @NotNull(message = "Report sections are required")
    @Schema(description = "Report sections configuration")
    private List<ReportSectionConfig> sections;

    @Schema(description = "Date range type")
    private DateRangeType dateRangeType;

    @Schema(description = "Custom start date (if dateRangeType is CUSTOM)")
    private LocalDate customStartDate;

    @Schema(description = "Custom end date (if dateRangeType is CUSTOM)")
    private LocalDate customEndDate;

    @Schema(description = "Include AI insights")
    @Builder.Default
    private Boolean includeAiInsights = true;

    @Schema(description = "Include AI recommendations")
    @Builder.Default
    private Boolean includeRecommendations = true;

    @Schema(description = "Branding settings for white-label")
    private BrandingConfig branding;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReportSectionConfig {
        @Schema(description = "Section type", example = "traffic_overview")
        private String type;

        @Schema(description = "Section configuration options")
        private Map<String, Object> config;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BrandingConfig {
        @Schema(description = "Logo URL")
        private String logoUrl;

        @Schema(description = "Primary brand color")
        private String primaryColor;

        @Schema(description = "Secondary brand color")
        private String secondaryColor;

        @Schema(description = "Company name")
        private String companyName;

        @Schema(description = "Footer text")
        private String footerText;
    }
}
