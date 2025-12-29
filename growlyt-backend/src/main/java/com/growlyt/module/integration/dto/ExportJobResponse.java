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
 * Response DTO for Export Job.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Export job response")
public class ExportJobResponse {

    @Schema(description = "Job ID")
    private UUID id;

    @Schema(description = "Export type (leads, content, analytics)")
    private String exportType;

    @Schema(description = "Export format (csv, json, xlsx)")
    private String format;

    @Schema(description = "Job status")
    private String status;

    @Schema(description = "Total records exported")
    private Integer totalRecords;

    @Schema(description = "File download URL")
    private String fileUrl;

    @Schema(description = "File size in bytes")
    private Integer fileSize;

    @Schema(description = "File size formatted")
    private String fileSizeFormatted;

    @Schema(description = "File name")
    private String fileName;

    @Schema(description = "Expiration timestamp")
    private Instant expiresAt;

    @Schema(description = "Started timestamp")
    private Instant startedAt;

    @Schema(description = "Completed timestamp")
    private Instant completedAt;

    @Schema(description = "Duration in milliseconds")
    private Long durationMs;

    @Schema(description = "Creation timestamp")
    private Instant createdAt;

    @Schema(description = "Created by user ID")
    private UUID createdBy;

    @Schema(description = "Status message")
    private String message;
}
