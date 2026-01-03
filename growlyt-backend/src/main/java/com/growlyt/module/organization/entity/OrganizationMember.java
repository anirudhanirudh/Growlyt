package com.growlyt.module.organization.entity;

import com.growlyt.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Organization member entity linking users to organizations with roles.
 */
@Entity
@Table(name = "organization_members", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"organization_id", "user_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizationMember {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(name = "custom_role_id")
    private UUID customRoleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invited_by")
    private User invitedBy;

    @Column(name = "invited_at")
    @Builder.Default
    private Instant invitedAt = Instant.now();

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @Column(name = "is_primary")
    @Builder.Default
    private Boolean isPrimary = false;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    /**
     * Check if the membership invitation has been accepted.
     */
    public boolean isAccepted() {
        return acceptedAt != null;
    }

    /**
     * Accept the membership invitation.
     */
    public void accept() {
        this.acceptedAt = Instant.now();
    }

    /**
     * Check if this member has a specific permission.
     */
    public boolean hasPermission(String permission) {
        return role != null && role.hasPermission(permission);
    }

    /**
     * Check if this is the organization owner.
     */
    public boolean isOwner() {
        return role != null && "OWNER".equals(role.getName());
    }

    /**
     * Check if this is an admin.
     */
    public boolean isAdmin() {
        return role != null && ("OWNER".equals(role.getName()) || "ADMIN".equals(role.getName()));
    }
}
