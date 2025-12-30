package com.growlyt.module.reporting.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.growlyt.module.reporting.entity.DeliveryFormat;
import com.growlyt.module.reporting.entity.ScheduleType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for scheduled report data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Scheduled report response")
public class ScheduledReportResponse {

    @Schema(description = "Scheduled report ID")
    private UUID id;

    @Schema(description = "Report ID")
    private UUID reportId;

    @Schema(description = "Report name")
    private String reportName;

    @Schema(description = "Schedule type")
    private ScheduleType scheduleType;

    @Schema(description = "Schedule day")
    private Integer scheduleDay;

    @Schema(description = "Schedule time")
    private LocalTime scheduleTime;

    @Schema(description = "Timezone")
    private String timezone;

    @Schema(description = "Recipients")
    private List<Map<String, String>> recipients;

    @Schema(description = "Delivery format")
    private DeliveryFormat deliveryFormat;

    @Schema(description = "Is active")
    private Boolean isActive;

    @Schema(description = "Last sent at")
    private Instant lastSentAt;

    @Schema(description = "Next send at")
    private Instant nextSendAt;

    @Schema(description = "Created at")
    private Instant createdAt;
}
