package com.growlyt.module.enterprise.entity;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Custom role entity for granular permission management.
 */
@Entity
@Table(name = "custom_roles", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"organization_id", "name"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomRole {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "base_role", length = 30)
    private String baseRole;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @OneToMany(mappedBy = "customRole", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RolePermission> permissions = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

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
     * Check if this role has a specific permission.
     */
    public boolean hasPermission(String permission) {
        return permissions.stream()
                .anyMatch(p -> p.getPermission().equals(permission) && p.getGranted());
    }

    /**
     * Get list of granted permission codes.
     */
    public List<String> getGrantedPermissions() {
        return permissions.stream()
                .filter(RolePermission::getGranted)
                .map(RolePermission::getPermission)
                .toList();
    }

    /**
     * Add a permission to this role.
     */
    public void addPermission(String permissionCode, boolean granted) {
        RolePermission permission = RolePermission.builder()
                .customRole(this)
                .permission(permissionCode)
                .granted(granted)
                .build();
        this.permissions.add(permission);
    }

    /**
     * Clear all permissions.
     */
    public void clearPermissions() {
        this.permissions.clear();
    }
}
