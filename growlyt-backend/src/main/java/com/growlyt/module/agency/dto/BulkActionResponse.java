package com.growlyt.module.agency.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for bulk action job.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkActionResponse {

    private UUID id;
    private String actionType;
    private String status;
    private Integer progressCurrent;
    private Integer progressTotal;
    private Integer progressPercentage;
    private List<ResultItem> results;
    private String errorMessage;
    private Instant startedAt;
    private Instant completedAt;
    private Instant createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResultItem {
        private UUID clientId;
        private String clientName;
        private Boolean success;
        private String message;
        private Instant timestamp;
    }
}
