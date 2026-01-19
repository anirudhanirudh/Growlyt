package com.growlyt.module.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Request DTO for creating a meeting.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateMeetingRequest {

    @NotNull(message = "Lead ID is required")
    private UUID leadId;

    private UUID salesLeadId;
    private UUID sourceCallId;

    public UUID getLeadId() {
        return leadId != null ? leadId : salesLeadId;
    }

    @NotBlank(message = "Title is required")
    private String title;

    private String meetingType;
    private String description;

    @NotNull(message = "Scheduled time is required")
    private Instant scheduledAt;

    private Integer durationMinutes;
    private String timezone;

    private String locationType;
    private String meetingUrl;
    private String phoneNumber;
    private String address;

    private UUID hostUserId;
    private boolean sendInvite;
    private boolean sendReminders;
}
