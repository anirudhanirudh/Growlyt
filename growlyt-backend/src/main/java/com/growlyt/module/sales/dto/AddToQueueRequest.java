package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO for adding leads to call queue.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddToQueueRequest {

    @NotNull(message = "At least one lead ID is required")
    private List<UUID> salesLeadIds;

    private UUID agentId;
    private UUID scriptId;
    private Integer priority;
    private Instant scheduledAt;
    private Integer maxAttempts;
}
