package com.growlyt.module.sales.entity;

import com.growlyt.module.organization.entity.Organization;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Voice call entity for AI sales calls.
 * Tracks call details, recording, transcription, and analysis.
 */
@Entity
@Table(name = "voice_calls")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoiceCall {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_lead_id", nullable = false)
    private SalesLead salesLead;

    // Call Info
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private VoiceAgent agent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "script_id")
    private SalesScript script;

    // Phone Numbers
    @Column(name = "from_number", nullable = false)
    private String fromNumber;

    @Column(name = "to_number", nullable = false)
    private String toNumber;

    // Timing
    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "answered_at")
    private Instant answeredAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    // Status
    @Column
    @Builder.Default
    private String status = "QUEUED";

    @Column
    private String outcome;

    @Type(JsonType.class)
    @Column(name = "outcome_details", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> outcomeDetails = Map.of();

    // Recording
    @Column(name = "recording_url", columnDefinition = "TEXT")
    private String recordingUrl;

    @Column(name = "recording_duration_seconds")
    private Integer recordingDurationSeconds;

    // Transcription
    @Column(columnDefinition = "TEXT")
    private String transcript;

    @Type(JsonType.class)
    @Column(name = "transcript_segments", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> transcriptSegments = new ArrayList<>();

    // Analysis
    @Column(name = "sentiment_score", precision = 3, scale = 2)
    private BigDecimal sentimentScore;

    @Column(name = "talk_ratio", precision = 3, scale = 2)
    private BigDecimal talkRatio;

    @Type(JsonType.class)
    @Column(name = "objections_raised", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> objectionsRaised = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "key_moments", columnDefinition = "jsonb")
    @Builder.Default
    private List<Map<String, Object>> keyMoments = new ArrayList<>();

    @Column(name = "qualification_score")
    private Integer qualificationScore;

    // Meeting Info (if booked)
    @Column(name = "meeting_id")
    private UUID meetingId;

    @Column(name = "meeting_scheduled_at")
    private Instant meetingScheduledAt;

    // Provider Info
    @Column
    private String provider;

    @Column(name = "provider_call_id")
    private String providerCallId;

    @Column(name = "provider_cost", precision = 10, scale = 4)
    private BigDecimal providerCost;

    // Compliance
    @Column(name = "recording_consent_given")
    private Boolean recordingConsentGiven;

    @Column(name = "dnc_requested")
    @Builder.Default
    private Boolean dncRequested = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    // Business methods

    public CallStatus getStatusEnum() {
        try {
            return CallStatus.valueOf(status);
        } catch (Exception e) {
            return CallStatus.QUEUED;
        }
    }

    public CallOutcome getOutcomeEnum() {
        try {
            return outcome != null ? CallOutcome.valueOf(outcome) : null;
        } catch (Exception e) {
            return null;
        }
    }

    public void startCall() {
        this.status = CallStatus.DIALING.name();
        this.startedAt = Instant.now();
    }

    public void answerCall() {
        this.status = CallStatus.IN_PROGRESS.name();
        this.answeredAt = Instant.now();
    }

    public void endCall(CallOutcome callOutcome) {
        this.status = CallStatus.COMPLETED.name();
        this.outcome = callOutcome.name();
        this.endedAt = Instant.now();

        if (startedAt != null) {
            this.durationSeconds = (int) java.time.Duration.between(startedAt, endedAt).getSeconds();
        }
    }

    public void failCall(String reason) {
        this.status = CallStatus.FAILED.name();
        this.endedAt = Instant.now();
        this.outcomeDetails = Map.of("failureReason", reason);
    }

    public boolean wasAnswered() {
        return answeredAt != null;
    }

    public boolean bookedMeeting() {
        return getOutcomeEnum() == CallOutcome.MEETING_BOOKED && meetingId != null;
    }

    public boolean isPositiveOutcome() {
        CallOutcome o = getOutcomeEnum();
        return o != null && o.isPositive();
    }

    public int getTalkTimeSeconds() {
        if (answeredAt != null && endedAt != null) {
            return (int) java.time.Duration.between(answeredAt, endedAt).getSeconds();
        }
        return 0;
    }
}
