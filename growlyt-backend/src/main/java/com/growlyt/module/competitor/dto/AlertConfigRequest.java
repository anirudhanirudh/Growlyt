package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.AlertType;
import com.growlyt.module.competitor.entity.ThresholdOperator;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for alert configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Alert configuration request")
public class AlertConfigRequest {

    @NotNull(message = "Alert type is required")
    @Schema(description = "Alert type")
    private AlertType alertType;

    @Schema(description = "Threshold value")
    private BigDecimal thresholdValue;

    @Schema(description = "Threshold operator")
    private ThresholdOperator thresholdOperator;

    @Schema(description = "Enable alert")
    @Builder.Default
    private Boolean isEnabled = true;

    @Schema(description = "Send email notifications")
    @Builder.Default
    private Boolean notifyEmail = true;

    @Schema(description = "Send in-app notifications")
    @Builder.Default
    private Boolean notifyInApp = true;

    @Schema(description = "Send Slack notifications")
    @Builder.Default
    private Boolean notifySlack = false;

    @Schema(description = "Slack webhook URL")
    private String slackWebhookUrl;

    @Schema(description = "Apply to specific competitor (null = all)")
    private UUID competitorId;
}
