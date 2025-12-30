package com.growlyt.module.reporting.dto;

import com.growlyt.module.reporting.entity.DeliveryFormat;
import com.growlyt.module.reporting.entity.ScheduleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO for scheduling a report.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Schedule report request")
public class ScheduledReportRequest {

    @NotNull(message = "Report ID is required")
    @Schema(description = "Report ID to schedule")
    private UUID reportId;

    @NotNull(message = "Schedule type is required")
    @Schema(description = "Schedule frequency", example = "WEEKLY")
    private ScheduleType scheduleType;

    @Schema(description = "Day for weekly (0-6) or monthly (1-31) schedules")
    private Integer scheduleDay;

    @Schema(description = "Time to send report", example = "09:00")
    @Builder.Default
    private LocalTime scheduleTime = LocalTime.of(9, 0);

    @Schema(description = "Timezone for scheduling", example = "America/New_York")
    @Builder.Default
    private String timezone = "UTC";

    @NotEmpty(message = "At least one recipient is required")
    @Schema(description = "Email recipients")
    private List<Recipient> recipients;

    @Schema(description = "Delivery format")
    @Builder.Default
    private DeliveryFormat deliveryFormat = DeliveryFormat.PDF;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Recipient {
        @Schema(description = "Recipient email")
        private String email;

        @Schema(description = "Recipient name")
        private String name;
    }
}
