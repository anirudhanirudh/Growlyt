package com.growlyt.module.reporting.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO for generating a report on demand.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Generate report request")
public class GenerateReportRequest {

    @NotNull(message = "Report ID is required")
    @Schema(description = "Report ID to generate")
    private UUID reportId;

    @Schema(description = "Override start date")
    private LocalDate startDate;

    @Schema(description = "Override end date")
    private LocalDate endDate;

    @Schema(description = "Send to these emails (empty = don't send)")
    private List<String> sendToEmails;

    @Schema(description = "Include comparison with previous period")
    @Builder.Default
    private Boolean includeComparison = true;
}
