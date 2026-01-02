package com.growlyt.module.agency.entity;

import com.growlyt.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * ClientSeat entity for client user management.
 */
@Entity
@Table(name = "client_seats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientSeat {

    public enum Role {
        CLIENT_ADMIN("client_admin"),
        CLIENT_EDITOR("client_editor"),
        CLIENT_VIEWER("client_viewer");

        private final String value;

        Role(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static Role fromValue(String value) {
            for (Role role : values()) {
                if (role.value.equals(value)) {
                    return role;
                }
            }
            throw new IllegalArgumentException("Unknown client seat role: " + value);
        }
    }

    public enum Status {
        INVITED("invited"),
        ACTIVE("active"),
        REVOKED("revoked");

        private final String value;

        Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static Status fromValue(String value) {
            for (Status status : values()) {
                if (status.value.equals(value)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown client seat status: " + value);
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private AgencyClient client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 30)
    private String role;

    @Column(nullable = false)
    private String email;

    private String name;

    @Column(name = "invited_at")
    @Builder.Default
    private Instant invitedAt = Instant.now();

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @Column(length = 30)
    @Builder.Default
    private String status = "invited";

    @Column(name = "invitation_token_hash")
    private String invitationTokenHash;

    @Column(name = "invitation_expires_at")
    private Instant invitationExpiresAt;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Get role as enum.
     */
    public Role getRoleEnum() {
        return Role.fromValue(role);
    }

    /**
     * Set role from enum.
     */
    public void setRoleEnum(Role roleEnum) {
        this.role = roleEnum.getValue();
    }

    /**
     * Get status as enum.
     */
    public Status getStatusEnum() {
        return Status.fromValue(status);
    }

    /**
     * Set status from enum.
     */
    public void setStatusEnum(Status statusEnum) {
        this.status = statusEnum.getValue();
    }

    /**
     * Accept the invitation.
     */
    public void accept(User user) {
        this.user = user;
        this.status = Status.ACTIVE.getValue();
        this.acceptedAt = Instant.now();
        this.invitationTokenHash = null;
        this.invitationExpiresAt = null;
    }

    /**
     * Revoke the seat.
     */
    public void revoke() {
        this.status = Status.REVOKED.getValue();
    }

    /**
     * Check if invitation is valid.
     */
    public boolean isInvitationValid() {
        return "invited".equals(status) &&
               invitationExpiresAt != null &&
               Instant.now().isBefore(invitationExpiresAt);
    }

    /**
     * Check if the seat is active.
     */
    public boolean isActive() {
        return "active".equals(status);
    }
}
