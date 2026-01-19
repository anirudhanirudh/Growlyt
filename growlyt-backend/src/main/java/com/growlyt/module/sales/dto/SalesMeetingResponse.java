package com.growlyt.module.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for sales meeting.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesMeetingResponse {
    private UUID id;
    private String title;
    private String meetingType;
    private String meetingTypeDisplayName;
    private String description;

    private LeadSummary lead;
    private HostInfo host;
    private AttendeeInfo attendee;

    private TimingInfo timing;
    private LocationInfo location;
    private CalendarInfo calendar;

    private String status;
    private String statusDisplayName;
    private Instant confirmedAt;
    private Instant cancelledAt;
    private String cancellationReason;

    private ReminderStatus reminders;
    private OutcomeInfo outcome;

    private String bookedBy;
    private UUID sourceCallId;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LeadSummary {
        private UUID id;
        private String name;
        private String company;
        private String email;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HostInfo {
        private UUID userId;
        private String email;
        private String name;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AttendeeInfo {
        private String email;
        private String name;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimingInfo {
        private Instant scheduledAt;
        private Integer durationMinutes;
        private String timezone;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationInfo {
        private String type;
        private String meetingUrl;
        private String phoneNumber;
        private String address;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalendarInfo {
        private String eventId;
        private String provider;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReminderStatus {
        private boolean sent24h;
        private boolean sent1h;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OutcomeInfo {
        private Boolean attended;
        private String outcome;
        private String notes;
        private String nextSteps;
    }
}
