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
 * Response DTO for Import Job.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Import job response")
public class ImportJobResponse {

    @Schema(description = "Job ID")
    private UUID id;

    @Schema(description = "Import type (leads, content, keywords)")
    private String importType;

    @Schema(description = "Source type (file, api, integration)")
    private String sourceType;

    @Schema(description = "File name")
    private String fileName;

    @Schema(description = "File size in bytes")
    private Integer fileSize;

    @Schema(description = "Job status")
    private String status;

    @Schema(description = "Total records in source")
    private Integer totalRecords;

    @Schema(description = "Records processed")
    private Integer processedRecords;

    @Schema(description = "Records successfully imported")
    private Integer successfulRecords;

    @Schema(description = "Records failed")
    private Integer failedRecords;

    @Schema(description = "Progress percentage")
    private Integer progressPercentage;

    @Schema(description = "Error log")
    private List<Map<String, Object>> errorLog;

    @Schema(description = "Field mapping used")
    private Map<String, String> fieldMapping;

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
