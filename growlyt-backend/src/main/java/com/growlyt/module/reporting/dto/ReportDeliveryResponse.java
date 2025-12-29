package com.growlyt.module.reporting.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.growlyt.module.reporting.entity.DeliveryStatus;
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
 * Response DTO for report delivery data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Report delivery response")
public class ReportDeliveryResponse {

    @Schema(description = "Delivery ID")
    private UUID id;

    @Schema(description = "Report ID")
    private UUID reportId;

    @Schema(description = "Report name")
    private String reportName;

    @Schema(description = "Generated at")
    private Instant generatedAt;

    @Schema(description = "File URL for download")
    private String fileUrl;

    @Schema(description = "File size in bytes")
    private Integer fileSize;

    @Schema(description = "Date range start")
    private LocalDate dateRangeStart;

    @Schema(description = "Date range end")
    private LocalDate dateRangeEnd;

    @Schema(description = "Recipients")
    private List<Map<String, String>> recipients;

    @Schema(description = "Delivery status")
    private DeliveryStatus deliveryStatus;

    @Schema(description = "Sent at")
    private Instant sentAt;

    @Schema(description = "Error message if failed")
    private String errorMessage;
}
