package com.growlyt.module.onboarding.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for AI generation task status.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerationTaskResponse {

    private UUID taskId;
    private String status;
    private Integer progress;
    private Integer estimatedTimeSeconds;
    private String message;
    private String errorMessage;
    private Instant startedAt;
    private Instant completedAt;

    // Result (only present when completed)
    private BusinessProfileResponse businessProfile;
    private Map<String, Object> result;
}
