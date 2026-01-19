package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for cancelling a meeting.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelMeetingRequest {
    private String reason;
    private boolean sendNotification;
}
