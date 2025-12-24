package com.growlyt.module.organization.repository;

import com.growlyt.module.organization.entity.OrganizationInvitation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for OrganizationInvitation entity operations.
 */
@Repository
public interface OrganizationInvitationRepository extends JpaRepository<OrganizationInvitation, UUID> {

    /**
     * Find invitation by token hash.
     */
    Optional<OrganizationInvitation> findByTokenHash(String tokenHash);

    /**
     * Find invitation by organization and email.
     */
    Optional<OrganizationInvitation> findByOrganizationIdAndEmail(UUID organizationId, String email);

    /**
     * Check if an invitation exists for organization and email.
     */
    boolean existsByOrganizationIdAndEmail(UUID organizationId, String email);

    /**
     * Find all pending invitations for an organization.
     */
    @Query("SELECT i FROM OrganizationInvitation i WHERE i.organization.id = :organizationId AND i.acceptedAt IS NULL AND i.expiresAt > :now")
    List<OrganizationInvitation> findPendingByOrganizationId(@Param("organizationId") UUID organizationId,
                                                             @Param("now") Instant now);

    /**
     * Find all pending invitations for an organization with pagination.
     */
    @Query("SELECT i FROM OrganizationInvitation i WHERE i.organization.id = :organizationId AND i.acceptedAt IS NULL AND i.expiresAt > :now")
    Page<OrganizationInvitation> findPendingByOrganizationId(@Param("organizationId") UUID organizationId,
                                                             @Param("now") Instant now,
                                                             Pageable pageable);

    /**
     * Find all invitations for an email address.
     */
    @Query("SELECT i FROM OrganizationInvitation i WHERE LOWER(i.email) = LOWER(:email) AND i.acceptedAt IS NULL AND i.expiresAt > :now")
    List<OrganizationInvitation> findPendingByEmail(@Param("email") String email, @Param("now") Instant now);

    /**
     * Count pending invitations for an organization.
     */
    @Query("SELECT COUNT(i) FROM OrganizationInvitation i WHERE i.organization.id = :organizationId AND i.acceptedAt IS NULL AND i.expiresAt > :now")
    long countPendingByOrganizationId(@Param("organizationId") UUID organizationId, @Param("now") Instant now);

    /**
     * Delete expired invitations.
     */
    @Modifying
    @Query("DELETE FROM OrganizationInvitation i WHERE i.expiresAt < :now AND i.acceptedAt IS NULL")
    int deleteExpiredInvitations(@Param("now") Instant now);

    /**
     * Delete invitations for an email address in an organization.
     */
    @Modifying
    void deleteByOrganizationIdAndEmail(UUID organizationId, String email);

    /**
     * Delete all invitations for an organization.
     */
    @Modifying
    void deleteByOrganizationId(UUID organizationId);
}
