package com.growlyt.module.sales.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Daily analytics for sales performance tracking.
 */
@Entity
@Table(name = "sales_analytics_daily")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesAnalyticsDaily {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false)
    private LocalDate date;

    // Lead Metrics
    @Column(name = "leads_imported")
    @Builder.Default
    private Integer leadsImported = 0;

    @Column(name = "leads_validated")
    @Builder.Default
    private Integer leadsValidated = 0;

    @Column(name = "leads_enriched")
    @Builder.Default
    private Integer leadsEnriched = 0;

    // Call Metrics
    @Column(name = "calls_made")
    @Builder.Default
    private Integer callsMade = 0;

    @Column(name = "calls_answered")
    @Builder.Default
    private Integer callsAnswered = 0;

    @Column(name = "calls_duration_seconds")
    @Builder.Default
    private Integer callsDurationSeconds = 0;

    @Column(name = "voicemails_left")
    @Builder.Default
    private Integer voicemailsLeft = 0;

    // Email Metrics
    @Column(name = "emails_sent")
    @Builder.Default
    private Integer emailsSent = 0;

    @Column(name = "emails_opened")
    @Builder.Default
    private Integer emailsOpened = 0;

    @Column(name = "emails_clicked")
    @Builder.Default
    private Integer emailsClicked = 0;

    @Column(name = "emails_replied")
    @Builder.Default
    private Integer emailsReplied = 0;

    // SMS Metrics
    @Column(name = "sms_sent")
    @Builder.Default
    private Integer smsSent = 0;

    @Column(name = "sms_delivered")
    @Builder.Default
    private Integer smsDelivered = 0;

    // Meeting Metrics
    @Column(name = "meetings_booked")
    @Builder.Default
    private Integer meetingsBooked = 0;

    @Column(name = "meetings_held")
    @Builder.Default
    private Integer meetingsHeld = 0;

    @Column(name = "meetings_no_show")
    @Builder.Default
    private Integer meetingsNoShow = 0;

    // Conversion
    @Column(name = "opportunities_created")
    @Builder.Default
    private Integer opportunitiesCreated = 0;

    @Column(name = "deals_won")
    @Builder.Default
    private Integer dealsWon = 0;

    @Column(name = "revenue_generated", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal revenueGenerated = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    // Business methods

    public BigDecimal getCallAnswerRate() {
        if (callsMade == null || callsMade == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(callsAnswered)
                .divide(BigDecimal.valueOf(callsMade), 4, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal getEmailOpenRate() {
        if (emailsSent == null || emailsSent == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(emailsOpened)
                .divide(BigDecimal.valueOf(emailsSent), 4, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal getEmailReplyRate() {
        if (emailsSent == null || emailsSent == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(emailsReplied)
                .divide(BigDecimal.valueOf(emailsSent), 4, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal getMeetingShowRate() {
        int totalMeetings = (meetingsHeld != null ? meetingsHeld : 0) + (meetingsNoShow != null ? meetingsNoShow : 0);
        if (totalMeetings == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(meetingsHeld)
                .divide(BigDecimal.valueOf(totalMeetings), 4, java.math.RoundingMode.HALF_UP);
    }

    public int getAverageCallDuration() {
        if (callsAnswered == null || callsAnswered == 0) {
            return 0;
        }
        return callsDurationSeconds / callsAnswered;
    }

    // Increment methods

    public void incrementLeadsImported() {
        this.leadsImported = (this.leadsImported != null ? this.leadsImported : 0) + 1;
    }

    public void incrementLeadsValidated() {
        this.leadsValidated = (this.leadsValidated != null ? this.leadsValidated : 0) + 1;
    }

    public void incrementCallsMade() {
        this.callsMade = (this.callsMade != null ? this.callsMade : 0) + 1;
    }

    public void incrementCallsAnswered(int durationSeconds) {
        this.callsAnswered = (this.callsAnswered != null ? this.callsAnswered : 0) + 1;
        this.callsDurationSeconds = (this.callsDurationSeconds != null ? this.callsDurationSeconds : 0) + durationSeconds;
    }

    public void incrementEmailsSent() {
        this.emailsSent = (this.emailsSent != null ? this.emailsSent : 0) + 1;
    }

    public void incrementMeetingsBooked() {
        this.meetingsBooked = (this.meetingsBooked != null ? this.meetingsBooked : 0) + 1;
    }

    public void incrementDealsWon(BigDecimal dealValue) {
        this.dealsWon = (this.dealsWon != null ? this.dealsWon : 0) + 1;
        this.revenueGenerated = (this.revenueGenerated != null ? this.revenueGenerated : BigDecimal.ZERO).add(dealValue);
    }
}
