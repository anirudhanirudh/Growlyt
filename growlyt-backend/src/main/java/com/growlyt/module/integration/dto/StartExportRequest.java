package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for starting an export job.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Start export request")
public class StartExportRequest {

    @NotBlank(message = "Export type is required")
    @Schema(description = "Export type (leads, content, analytics, full_backup)", required = true)
    private String exportType;

    @NotBlank(message = "Format is required")
    @Schema(description = "Export format (csv, json, xlsx)", required = true)
    @Builder.Default
    private String format = "csv";

    @Schema(description = "Filters to apply")
    private ExportFilters filters;

    @Schema(description = "Specific fields to export (null for all)")
    private List<String> fields;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Export filters")
    public static class ExportFilters {
        @Schema(description = "Date range start")
        private String dateFrom;

        @Schema(description = "Date range end")
        private String dateTo;

        @Schema(description = "Status filter")
        private String status;

        @Schema(description = "Source filter")
        private String source;

        @Schema(description = "Additional filters")
        private Map<String, Object> additionalFilters;
    }
}
