package com.growlyt.module.website.dto;

import com.growlyt.module.website.entity.PublishStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for publish operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublishResponse {

    private UUID publishId;
    private Integer version;
    private PublishStatus status;
    private String publishType;

    // Progress
    private Integer pagesPublished;
    private Integer totalPages;
    private Integer estimatedTimeSeconds;

    // Message
    private String message;

    // Results (when completed)
    private String deploymentUrl;
    private List<ChangeRecord> changes;

    // Timing
    private Instant startedAt;
    private Instant completedAt;
    private Long durationSeconds;

    // Error (when failed)
    private String errorMessage;

    /**
     * Change record for a page.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChangeRecord {
        private UUID pageId;
        private String page;
        private String action; // CREATED, UPDATED, DELETED, NO_CHANGE
        private String details;
    }
}
