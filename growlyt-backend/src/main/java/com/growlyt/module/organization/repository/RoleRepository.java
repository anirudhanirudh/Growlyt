package com.growlyt.module.organization.repository;

import com.growlyt.module.organization.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Role entity operations.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {

    /**
     * Find system role by name (organization_id is null for system roles).
     */
    @Query("SELECT r FROM Role r WHERE r.name = :name AND r.organizationId IS NULL AND r.isSystem = true")
    Optional<Role> findSystemRoleByName(@Param("name") String name);

    /**
     * Find role by name and organization ID.
     */
    Optional<Role> findByNameAndOrganizationId(String name, UUID organizationId);

    /**
     * Find all system roles.
     */
    List<Role> findByIsSystemTrue();

    /**
     * Find all roles for an organization (including system roles).
     */
    @Query("SELECT r FROM Role r WHERE r.organizationId = :organizationId OR r.isSystem = true")
    List<Role> findAllForOrganization(@Param("organizationId") UUID organizationId);

    /**
     * Find custom roles for an organization (excluding system roles).
     */
    List<Role> findByOrganizationIdAndIsSystemFalse(UUID organizationId);

    /**
     * Check if a role name exists in an organization.
     */
    boolean existsByNameAndOrganizationId(String name, UUID organizationId);

    /**
     * Find OWNER system role.
     */
    @Query("SELECT r FROM Role r WHERE r.name = 'OWNER' AND r.isSystem = true")
    Optional<Role> findOwnerRole();

    /**
     * Find ADMIN system role.
     */
    @Query("SELECT r FROM Role r WHERE r.name = 'ADMIN' AND r.isSystem = true")
    Optional<Role> findAdminRole();

    /**
     * Find EDITOR system role.
     */
    @Query("SELECT r FROM Role r WHERE r.name = 'EDITOR' AND r.isSystem = true")
    Optional<Role> findEditorRole();

    /**
     * Find VIEWER system role.
     */
    @Query("SELECT r FROM Role r WHERE r.name = 'VIEWER' AND r.isSystem = true")
    Optional<Role> findViewerRole();
}
