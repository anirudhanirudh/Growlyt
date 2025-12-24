package com.growlyt.module.auth.entity;

import com.growlyt.module.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Session entity for managing user sessions and refresh tokens.
 */
@Entity
@Table(name = "sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "refresh_token_hash", nullable = false)
    private String refreshTokenHash;

    @Type(JsonType.class)
    @Column(name = "device_info", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> deviceInfo = new HashMap<>();

    @Column(name = "ip_address", columnDefinition = "inet")
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "revoked_at")
    private Instant revokedAt;

    /**
     * Check if the session is active (not revoked and not expired).
     */
    public boolean isActive() {
        return revokedAt == null && Instant.now().isBefore(expiresAt);
    }

    /**
     * Check if the session has expired.
     */
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    /**
     * Check if the session has been revoked.
     */
    public boolean isRevoked() {
        return revokedAt != null;
    }

    /**
     * Revoke this session.
     */
    public void revoke() {
        this.revokedAt = Instant.now();
    }
}
