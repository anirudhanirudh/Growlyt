package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Request DTO for rescheduling a meeting.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RescheduleMeetingRequest {

    @NotNull(message = "New scheduled time is required")
    private Instant scheduledAt;

    private Integer durationMinutes;
    private String reason;
    private boolean sendNotification;
}
