package com.growlyt.module.agency.repository;

import com.growlyt.module.agency.entity.Agency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Agency entities.
 */
@Repository
public interface AgencyRepository extends JpaRepository<Agency, UUID> {

    /**
     * Find agency by organization ID.
     */
    Optional<Agency> findByOrganizationId(UUID organizationId);

    /**
     * Find agency by slug.
     */
    Optional<Agency> findByAgencySlug(String agencySlug);

    /**
     * Check if slug exists.
     */
    boolean existsByAgencySlug(String agencySlug);

    /**
     * Check if organization is already an agency.
     */
    boolean existsByOrganizationId(UUID organizationId);

    /**
     * Find verified agencies.
     */
    @Query("SELECT a FROM Agency a WHERE a.isVerified = true ORDER BY a.agencyName")
    java.util.List<Agency> findAllVerified();

    /**
     * Count total clients across all agencies.
     */
    @Query("SELECT SUM(a.currentClients) FROM Agency a")
    Long countTotalClients();

    /**
     * Find agency with organization details.
     */
    @Query("SELECT a FROM Agency a JOIN FETCH a.organization WHERE a.id = :id")
    Optional<Agency> findByIdWithOrganization(@Param("id") UUID id);

    /**
     * Find agency by organization ID with organization details.
     */
    @Query("SELECT a FROM Agency a JOIN FETCH a.organization WHERE a.organization.id = :orgId")
    Optional<Agency> findByOrganizationIdWithOrganization(@Param("orgId") UUID organizationId);
}
