package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for competitor alert configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Competitor alert configuration response")
public class CompetitorAlertResponse {

    @Schema(description = "Alert config ID")
    private UUID id;

    @Schema(description = "Alert type")
    private AlertType alertType;

    @Schema(description = "Threshold value")
    private BigDecimal thresholdValue;

    @Schema(description = "Threshold operator")
    private ThresholdOperator thresholdOperator;

    @Schema(description = "Is alert enabled")
    private Boolean isEnabled;

    @Schema(description = "Send email notifications")
    private Boolean notifyEmail;

    @Schema(description = "Send in-app notifications")
    private Boolean notifyInApp;

    @Schema(description = "Send Slack notifications")
    private Boolean notifySlack;

    @Schema(description = "Competitor ID (null = all competitors)")
    private UUID competitorId;

    @Schema(description = "Competitor name")
    private String competitorName;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    /**
     * Create from entity.
     */
    public static CompetitorAlertResponse fromEntity(CompetitorAlert alert) {
        CompetitorAlertResponseBuilder builder = CompetitorAlertResponse.builder()
                .id(alert.getId())
                .alertType(alert.getAlertType())
                .thresholdValue(alert.getThresholdValue())
                .thresholdOperator(alert.getThresholdOperator())
                .isEnabled(alert.getIsEnabled())
                .notifyEmail(alert.getNotifyEmail())
                .notifyInApp(alert.getNotifyInApp())
                .notifySlack(alert.getNotifySlack())
                .createdAt(alert.getCreatedAt())
                .updatedAt(alert.getUpdatedAt());

        if (alert.getCompetitor() != null) {
            builder.competitorId(alert.getCompetitor().getId())
                   .competitorName(alert.getCompetitor().getName());
        }

        return builder.build();
    }
}
