package com.growlyt.module.website.dto;

import com.growlyt.module.website.entity.PublishStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for publish history.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublishHistoryResponse {

    private UUID id;
    private UUID websiteId;
    private Integer version;
    private String publishType;
    private PublishStatus status;

    // Counts
    private Integer pagesPublished;

    // Timing
    private Instant startedAt;
    private Instant completedAt;
    private Long durationSeconds;

    // Result
    private String deploymentUrl;
    private String snapshotUrl;
    private String errorMessage;

    // Changes
    private List<PublishResponse.ChangeRecord> changes;

    // Publisher
    private UUID publishedById;
    private String publishedByName;

    // Timestamps
    private Instant createdAt;
}
