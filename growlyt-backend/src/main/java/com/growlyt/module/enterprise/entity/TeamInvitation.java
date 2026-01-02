package com.growlyt.module.enterprise.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.Role;
import com.growlyt.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Team invitation entity for enterprise team management.
 */
@Entity
@Table(name = "team_invitations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamInvitation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id")
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "custom_role_id")
    private CustomRole customRole;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invited_by", nullable = false)
    private User invitedBy;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @Column(length = 30)
    @Builder.Default
    private String status = "pending";

    @Column(columnDefinition = "text")
    private String message;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Check if invitation is still valid.
     */
    public boolean isValid() {
        return "pending".equals(status) &&
               Instant.now().isBefore(expiresAt) &&
               acceptedAt == null;
    }

    /**
     * Check if invitation has expired.
     */
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    /**
     * Mark invitation as accepted.
     */
    public void markAccepted() {
        this.acceptedAt = Instant.now();
        this.status = "accepted";
    }

    /**
     * Revoke the invitation.
     */
    public void revoke() {
        this.status = "revoked";
    }

    /**
     * Get the effective role (system role or custom role).
     */
    public String getEffectiveRoleName() {
        if (customRole != null) {
            return customRole.getName();
        }
        return role != null ? role.getName() : "VIEWER";
    }
}
