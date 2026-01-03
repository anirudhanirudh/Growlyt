package com.growlyt.module.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Audit log filter request")
public class AuditLogFilterRequest {

    @Schema(description = "Filter by user ID")
    private UUID userId;

    @Schema(description = "Filter by action type")
    private String action;

    @Schema(description = "Filter by actions")
    private List<String> actions;

    @Schema(description = "Filter by resource type")
    private String resourceType;

    @Schema(description = "Filter by resource types")
    private List<String> resourceTypes;

    @Schema(description = "Filter by success status")
    private Boolean success;

    @Schema(description = "Start date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @Schema(description = "End date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @Schema(description = "Search query")
    private String query;
}
