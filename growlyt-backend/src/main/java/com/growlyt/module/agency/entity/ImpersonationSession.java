package com.growlyt.module.agency.entity;

import com.growlyt.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * ImpersonationSession entity for tracking client impersonation.
 */
@Entity
@Table(name = "impersonation_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImpersonationSession {

    private static final int MAX_SESSION_DURATION_HOURS = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id", nullable = false)
    private Agency agency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private AgencyClient client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_user_id", nullable = false)
    private User agencyUser;

    @Column(name = "session_token_hash", nullable = false, unique = true)
    private String sessionTokenHash;

    @Column(name = "started_at")
    @Builder.Default
    private Instant startedAt = Instant.now();

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "actions_performed")
    @Builder.Default
    private Integer actionsPerformed = 0;

    /**
     * Check if the session is still active.
     */
    public boolean isActive() {
        return endedAt == null && Instant.now().isBefore(expiresAt);
    }

    /**
     * Check if the session has expired.
     */
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    /**
     * End the session.
     */
    public void end() {
        this.endedAt = Instant.now();
    }

    /**
     * Increment the action counter.
     */
    public void recordAction() {
        this.actionsPerformed++;
    }

    /**
     * Calculate session duration in minutes.
     */
    public long getDurationMinutes() {
        Instant end = endedAt != null ? endedAt : Instant.now();
        return ChronoUnit.MINUTES.between(startedAt, end);
    }

    /**
     * Get remaining session time in minutes.
     */
    public long getRemainingMinutes() {
        if (!isActive()) {
            return 0;
        }
        return ChronoUnit.MINUTES.between(Instant.now(), expiresAt);
    }

    /**
     * Create a new impersonation session.
     */
    public static ImpersonationSession create(Agency agency, AgencyClient client, User agencyUser,
                                               String sessionTokenHash, String ipAddress, String userAgent) {
        return ImpersonationSession.builder()
                .agency(agency)
                .client(client)
                .agencyUser(agencyUser)
                .sessionTokenHash(sessionTokenHash)
                .startedAt(Instant.now())
                .expiresAt(Instant.now().plus(MAX_SESSION_DURATION_HOURS, ChronoUnit.HOURS))
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .actionsPerformed(0)
                .build();
    }
}
