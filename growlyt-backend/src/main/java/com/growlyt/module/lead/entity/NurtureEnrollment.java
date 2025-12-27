package com.growlyt.module.lead.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Lead nurture enrollment tracking entity.
 */
@Entity
@Table(name = "nurture_enrollments", uniqueConstraints = {
    @UniqueConstraint(name = "uk_nurture_enrollments_lead_sequence", columnNames = {"lead_id", "sequence_id"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NurtureEnrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "lead_id", nullable = false)
    private UUID leadId;

    @Column(name = "sequence_id", nullable = false)
    private UUID sequenceId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "current_step")
    @Builder.Default
    private Integer currentStep = 1;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private NurtureStatus status = NurtureStatus.ACTIVE;

    @Column(name = "next_step_at")
    private Instant nextStepAt;

    @Column(name = "last_step_completed_at")
    private Instant lastStepCompletedAt;

    @Column(name = "emails_sent")
    @Builder.Default
    private Integer emailsSent = 0;

    @Column(name = "emails_opened")
    @Builder.Default
    private Integer emailsOpened = 0;

    @Column(name = "emails_clicked")
    @Builder.Default
    private Integer emailsClicked = 0;

    @Column(name = "exit_reason")
    private String exitReason;

    @Column(name = "exited_at")
    private Instant exitedAt;

    @Column(name = "enrolled_at")
    private Instant enrolledAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @PrePersist
    protected void onCreate() {
        enrolledAt = Instant.now();
    }

    /**
     * Advance to next step.
     */
    public void advanceToStep(int stepNumber, Instant nextStepTime) {
        this.currentStep = stepNumber;
        this.lastStepCompletedAt = Instant.now();
        this.nextStepAt = nextStepTime;
    }

    /**
     * Mark as completed.
     */
    public void markCompleted() {
        this.status = NurtureStatus.COMPLETED;
        this.completedAt = Instant.now();
        this.nextStepAt = null;
    }

    /**
     * Exit sequence.
     */
    public void exit(String reason) {
        this.status = NurtureStatus.EXITED;
        this.exitReason = reason;
        this.exitedAt = Instant.now();
        this.nextStepAt = null;
    }

    /**
     * Pause sequence.
     */
    public void pause() {
        this.status = NurtureStatus.PAUSED;
    }

    /**
     * Resume sequence.
     */
    public void resume() {
        this.status = NurtureStatus.ACTIVE;
    }

    /**
     * Unsubscribe.
     */
    public void unsubscribe() {
        this.status = NurtureStatus.UNSUBSCRIBED;
        this.exitReason = "Unsubscribed";
        this.exitedAt = Instant.now();
        this.nextStepAt = null;
    }

    /**
     * Increment email sent count.
     */
    public void incrementEmailsSent() {
        this.emailsSent = (this.emailsSent != null ? this.emailsSent : 0) + 1;
    }

    /**
     * Increment email opened count.
     */
    public void incrementEmailsOpened() {
        this.emailsOpened = (this.emailsOpened != null ? this.emailsOpened : 0) + 1;
    }

    /**
     * Increment email clicked count.
     */
    public void incrementEmailsClicked() {
        this.emailsClicked = (this.emailsClicked != null ? this.emailsClicked : 0) + 1;
    }
}
