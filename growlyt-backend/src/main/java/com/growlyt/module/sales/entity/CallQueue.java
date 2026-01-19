package com.growlyt.module.sales.entity;

import com.growlyt.module.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Call queue entity for managing scheduled calls.
 */
@Entity
@Table(name = "call_queue")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallQueue {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_lead_id", nullable = false)
    private SalesLead salesLead;

    // Queue Info
    @Column
    @Builder.Default
    private Integer priority = 0;

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    // Configuration
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private VoiceAgent agent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "script_id")
    private SalesScript script;

    @Column(name = "max_attempts")
    @Builder.Default
    private Integer maxAttempts = 3;

    @Column(name = "attempt_number")
    @Builder.Default
    private Integer attemptNumber = 0;

    // Status
    @Column
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "last_attempt_at")
    private Instant lastAttemptAt;

    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;

    // Result
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "result_call_id")
    private VoiceCall resultCall;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    // Business methods

    public QueueStatus getStatusEnum() {
        try {
            return QueueStatus.valueOf(status);
        } catch (Exception e) {
            return QueueStatus.PENDING;
        }
    }

    public boolean canRetry() {
        return attemptNumber < maxAttempts && !getStatusEnum().isTerminal();
    }

    public void incrementAttempt() {
        this.attemptNumber = (this.attemptNumber != null ? this.attemptNumber : 0) + 1;
        this.lastAttemptAt = Instant.now();
        this.status = QueueStatus.IN_PROGRESS.name();
    }

    public void complete(VoiceCall call) {
        this.status = QueueStatus.COMPLETED.name();
        this.resultCall = call;
    }

    public void fail() {
        this.status = QueueStatus.FAILED.name();
    }

    public void cancel() {
        this.status = QueueStatus.CANCELLED.name();
    }

    public void pause() {
        this.status = QueueStatus.PAUSED.name();
    }

    public void resume() {
        this.status = QueueStatus.PENDING.name();
    }

    public void scheduleNextAttempt(int delayMinutes) {
        this.nextAttemptAt = Instant.now().plusSeconds(delayMinutes * 60L);
        this.status = QueueStatus.PENDING.name();
    }

    public boolean isReadyToProcess() {
        if (!getStatusEnum().isActive()) {
            return false;
        }
        if (scheduledAt != null && scheduledAt.isAfter(Instant.now())) {
            return false;
        }
        if (nextAttemptAt != null && nextAttemptAt.isAfter(Instant.now())) {
            return false;
        }
        return true;
    }
}
