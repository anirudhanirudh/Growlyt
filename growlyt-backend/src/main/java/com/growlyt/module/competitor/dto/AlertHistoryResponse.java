package com.growlyt.module.competitor.dto;

import com.growlyt.module.competitor.entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for alert history entry.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Alert history response")
public class AlertHistoryResponse {

    @Schema(description = "Alert history ID")
    private UUID id;

    @Schema(description = "Alert type")
    private AlertType alertType;

    @Schema(description = "Alert title")
    private String title;

    @Schema(description = "Alert description")
    private String description;

    @Schema(description = "Alert severity")
    private AlertSeverity severity;

    @Schema(description = "Additional alert data")
    private Map<String, Object> data;

    @Schema(description = "Is read")
    private Boolean isRead;

    @Schema(description = "When read")
    private Instant readAt;

    @Schema(description = "Is actioned")
    private Boolean isActioned;

    @Schema(description = "When actioned")
    private Instant actionedAt;

    @Schema(description = "Action taken")
    private String actionTaken;

    @Schema(description = "When triggered")
    private Instant triggeredAt;

    @Schema(description = "Competitor ID")
    private UUID competitorId;

    @Schema(description = "Competitor name")
    private String competitorName;

    @Schema(description = "Competitor logo URL")
    private String competitorLogoUrl;

    /**
     * Create from entity.
     */
    public static AlertHistoryResponse fromEntity(CompetitorAlertHistory history) {
        AlertHistoryResponseBuilder builder = AlertHistoryResponse.builder()
                .id(history.getId())
                .alertType(history.getAlertType())
                .title(history.getTitle())
                .description(history.getDescription())
                .severity(history.getSeverity())
                .data(history.getData())
                .isRead(history.getIsRead())
                .readAt(history.getReadAt())
                .isActioned(history.getIsActioned())
                .actionedAt(history.getActionedAt())
                .actionTaken(history.getActionTaken())
                .triggeredAt(history.getTriggeredAt());

        if (history.getCompetitor() != null) {
            builder.competitorId(history.getCompetitor().getId())
                   .competitorName(history.getCompetitor().getName())
                   .competitorLogoUrl(history.getCompetitor().getLogoUrl());
        }

        return builder.build();
    }
}
