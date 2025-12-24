package com.growlyt.module.organization.repository;

import com.growlyt.module.organization.entity.OrganizationMember;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for OrganizationMember entity operations.
 */
@Repository
public interface OrganizationMemberRepository extends JpaRepository<OrganizationMember, UUID> {

    /**
     * Find member by organization and user.
     */
    Optional<OrganizationMember> findByOrganization_IdAndUser_Id(UUID organizationId, UUID userId);

    /**
     * Check if a user is a member of an organization.
     */
    boolean existsByOrganization_IdAndUser_Id(UUID organizationId, UUID userId);

    /**
     * Find all members of an organization.
     */
    List<OrganizationMember> findByOrganization_Id(UUID organizationId);

    /**
     * Find all members of an organization with pagination.
     */
    Page<OrganizationMember> findByOrganization_Id(UUID organizationId, Pageable pageable);

    /**
     * Find all memberships for a user.
     */
    List<OrganizationMember> findByUser_Id(UUID userId);

    /**
     * Find all memberships for a user with pagination.
     */
    Page<OrganizationMember> findByUser_Id(UUID userId, Pageable pageable);

    /**
     * Find user's primary organization membership.
     */
    Optional<OrganizationMember> findByUser_IdAndIsPrimaryTrue(UUID userId);

    /**
     * Count members in an organization.
     */
    long countByOrganization_Id(UUID organizationId);

    /**
     * Count members with a specific role in an organization.
     */
    long countByOrganization_IdAndRole_Id(UUID organizationId, UUID roleId);

    /**
     * Find all organization owners.
     */
    @Query("SELECT om FROM OrganizationMember om JOIN om.role r WHERE om.organization.id = :organizationId AND r.name = 'OWNER'")
    List<OrganizationMember> findOwners(@Param("organizationId") UUID organizationId);

    /**
     * Count organization owners.
     */
    @Query("SELECT COUNT(om) FROM OrganizationMember om JOIN om.role r WHERE om.organization.id = :organizationId AND r.name = 'OWNER'")
    long countOwners(@Param("organizationId") UUID organizationId);

    /**
     * Delete all memberships for a user.
     */
    @Modifying
    void deleteByUser_Id(UUID userId);

    /**
     * Delete all memberships for an organization.
     */
    @Modifying
    void deleteByOrganization_Id(UUID organizationId);

    /**
     * Find accepted members of an organization.
     */
    @Query("SELECT om FROM OrganizationMember om WHERE om.organization.id = :organizationId AND om.acceptedAt IS NOT NULL")
    List<OrganizationMember> findAcceptedMembers(@Param("organizationId") UUID organizationId);

    /**
     * Find pending members (invitations not yet accepted).
     */
    @Query("SELECT om FROM OrganizationMember om WHERE om.organization.id = :organizationId AND om.acceptedAt IS NULL")
    List<OrganizationMember> findPendingMembers(@Param("organizationId") UUID organizationId);

    /**
     * Search members by name or email.
     */
    @Query("SELECT om FROM OrganizationMember om JOIN om.user u WHERE om.organization.id = :organizationId " +
           "AND (LOWER(u.firstName) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<OrganizationMember> searchMembers(@Param("organizationId") UUID organizationId,
                                           @Param("query") String query,
                                           Pageable pageable);

    /**
     * Clear primary flag for all user's memberships.
     */
    @Modifying
    @Query("UPDATE OrganizationMember om SET om.isPrimary = false WHERE om.user.id = :userId")
    void clearPrimaryForUser(@Param("userId") UUID userId);
}
