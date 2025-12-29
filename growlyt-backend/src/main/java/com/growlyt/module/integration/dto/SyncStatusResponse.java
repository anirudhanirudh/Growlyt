package com.growlyt.module.integration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for sync status.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Sync status response")
public class SyncStatusResponse {

    @Schema(description = "Sync log ID")
    private UUID syncLogId;

    @Schema(description = "Sync status")
    private String status;

    @Schema(description = "Sync type")
    private String syncType;

    @Schema(description = "Sync direction")
    private String direction;

    @Schema(description = "Started at")
    private Instant startedAt;

    @Schema(description = "Completed at")
    private Instant completedAt;

    @Schema(description = "Total records processed")
    private Integer recordsProcessed;

    @Schema(description = "Records created")
    private Integer recordsCreated;

    @Schema(description = "Records updated")
    private Integer recordsUpdated;

    @Schema(description = "Records failed")
    private Integer recordsFailed;

    @Schema(description = "Error details")
    private List<Map<String, Object>> errorDetails;

    @Schema(description = "Duration in milliseconds")
    private Long durationMs;

    @Schema(description = "Status message")
    private String message;
}
