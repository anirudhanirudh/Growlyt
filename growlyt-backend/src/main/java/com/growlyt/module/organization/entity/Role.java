package com.growlyt.module.organization.entity;

import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Role entity representing permission roles for organization members.
 */
@Entity
@Table(name = "roles", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"name", "organization_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    @Type(ListArrayType.class)
    @Column(name = "permissions", columnDefinition = "text[]")
    @Builder.Default
    private List<String> permissions = new ArrayList<>();

    @Column(name = "is_system")
    @Builder.Default
    private Boolean isSystem = false;

    @Column(name = "organization_id")
    private UUID organizationId;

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
        if (permissions.contains("*")) {
            return true;
        }
        return permissions.contains(permission);
    }

    /**
     * Check if this role has any of the specified permissions.
     */
    public boolean hasAnyPermission(String... requiredPermissions) {
        if (permissions.contains("*")) {
            return true;
        }
        for (String permission : requiredPermissions) {
            if (permissions.contains(permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if this role has all of the specified permissions.
     */
    public boolean hasAllPermissions(String... requiredPermissions) {
        if (permissions.contains("*")) {
            return true;
        }
        for (String permission : requiredPermissions) {
            if (!permissions.contains(permission)) {
                return false;
            }
        }
        return true;
    }
}
