package com.growlyt.module.sales.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Sales meeting entity for tracking scheduled meetings.
 */
@Entity
@Table(name = "sales_meetings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesMeeting {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_lead_id", nullable = false)
    private SalesLead salesLead;

    // Meeting Info
    @Column(nullable = false, length = 500)
    private String title;

    @Column(name = "meeting_type")
    private String meetingType;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Timing
    @Column(name = "scheduled_at", nullable = false)
    private Instant scheduledAt;

    @Column(name = "duration_minutes")
    @Builder.Default
    private Integer durationMinutes = 30;

    @Column
    private String timezone;

    // Location
    @Column(name = "location_type")
    private String locationType;

    @Column(name = "meeting_url", columnDefinition = "TEXT")
    private String meetingUrl;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(columnDefinition = "TEXT")
    private String address;

    // Participants
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "host_user_id")
    private User hostUser;

    @Column(name = "host_email")
    private String hostEmail;

    @Column(name = "attendee_email")
    private String attendeeEmail;

    @Column(name = "attendee_name")
    private String attendeeName;

    // Calendar Integration
    @Column(name = "calendar_event_id")
    private String calendarEventId;

    @Column(name = "calendar_provider")
    private String calendarProvider;

    // Status
    @Column
    @Builder.Default
    private String status = "SCHEDULED";

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    // Reminders
    @Column(name = "reminder_sent_24h")
    @Builder.Default
    private Boolean reminderSent24h = false;

    @Column(name = "reminder_sent_1h")
    @Builder.Default
    private Boolean reminderSent1h = false;

    // Outcome
    @Column
    private Boolean attended;

    @Column
    private String outcome;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "next_steps", columnDefinition = "TEXT")
    private String nextSteps;

    // Booked By
    @Column(name = "booked_by")
    private String bookedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_call_id")
    private VoiceCall sourceCall;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Business methods

    public MeetingStatus getStatusEnum() {
        try {
            return MeetingStatus.valueOf(status);
        } catch (Exception e) {
            return MeetingStatus.SCHEDULED;
        }
    }

    public MeetingType getMeetingTypeEnum() {
        try {
            return meetingType != null ? MeetingType.valueOf(meetingType) : null;
        } catch (Exception e) {
            return null;
        }
    }

    public void confirm() {
        this.status = MeetingStatus.CONFIRMED.name();
        this.confirmedAt = Instant.now();
    }

    public void cancel(String reason) {
        this.status = MeetingStatus.CANCELLED.name();
        this.cancelledAt = Instant.now();
        this.cancellationReason = reason;
    }

    public void reschedule(Instant newTime) {
        this.status = MeetingStatus.RESCHEDULED.name();
        this.scheduledAt = newTime;
        this.confirmedAt = null;
    }

    public void complete(boolean didAttend, String meetingOutcome, String meetingNotes) {
        this.status = didAttend ? MeetingStatus.COMPLETED.name() : MeetingStatus.NO_SHOW.name();
        this.attended = didAttend;
        this.outcome = meetingOutcome;
        this.notes = meetingNotes;
    }

    public boolean isUpcoming() {
        return getStatusEnum().isActive() && scheduledAt != null && scheduledAt.isAfter(Instant.now());
    }

    public boolean needsReminder24h() {
        if (Boolean.TRUE.equals(reminderSent24h)) {
            return false;
        }
        Instant now = Instant.now();
        Instant reminderTime = scheduledAt.minusSeconds(24 * 60 * 60);
        return now.isAfter(reminderTime) && now.isBefore(scheduledAt);
    }

    public boolean needsReminder1h() {
        if (Boolean.TRUE.equals(reminderSent1h)) {
            return false;
        }
        Instant now = Instant.now();
        Instant reminderTime = scheduledAt.minusSeconds(60 * 60);
        return now.isAfter(reminderTime) && now.isBefore(scheduledAt);
    }
}
