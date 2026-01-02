package com.growlyt.module.agency.repository;

import com.growlyt.module.agency.entity.AgencyClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AgencyClient entities.
 */
@Repository
public interface AgencyClientRepository extends JpaRepository<AgencyClient, UUID> {

    /**
     * Find all clients for an agency.
     */
    Page<AgencyClient> findByAgencyId(UUID agencyId, Pageable pageable);

    /**
     * Find all clients for an agency (unpaged).
     */
    List<AgencyClient> findByAgencyId(UUID agencyId);

    /**
     * Find clients by status.
     */
    Page<AgencyClient> findByAgencyIdAndStatus(UUID agencyId, String status, Pageable pageable);

    /**
     * Find clients by plan tier.
     */
    Page<AgencyClient> findByAgencyIdAndPlanTier(UUID agencyId, String planTier, Pageable pageable);

    /**
     * Find client by agency and client organization.
     */
    Optional<AgencyClient> findByAgencyIdAndClientOrganizationId(UUID agencyId, UUID clientOrganizationId);

    /**
     * Find client by slug.
     */
    Optional<AgencyClient> findByAgencyIdAndClientSlug(UUID agencyId, String clientSlug);

    /**
     * Check if client organization is already linked to agency.
     */
    boolean existsByAgencyIdAndClientOrganizationId(UUID agencyId, UUID clientOrganizationId);

    /**
     * Check if slug exists for agency.
     */
    boolean existsByAgencyIdAndClientSlug(UUID agencyId, String clientSlug);

    /**
     * Count active clients for agency.
     */
    long countByAgencyIdAndStatus(UUID agencyId, String status);

    /**
     * Count clients by plan tier.
     */
    @Query("SELECT c.planTier, COUNT(c) FROM AgencyClient c WHERE c.agency.id = :agencyId GROUP BY c.planTier")
    List<Object[]> countByPlanTier(@Param("agencyId") UUID agencyId);

    /**
     * Find clients with recent activity.
     */
    @Query("SELECT c FROM AgencyClient c WHERE c.agency.id = :agencyId AND c.lastActivityAt > :since ORDER BY c.lastActivityAt DESC")
    List<AgencyClient> findActiveClients(@Param("agencyId") UUID agencyId, @Param("since") Instant since, Pageable pageable);

    /**
     * Search clients by name.
     */
    @Query("SELECT c FROM AgencyClient c WHERE c.agency.id = :agencyId AND LOWER(c.clientName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<AgencyClient> searchByName(@Param("agencyId") UUID agencyId, @Param("search") String search, Pageable pageable);

    /**
     * Find clients by tag.
     */
    @Query(value = "SELECT * FROM agency_clients WHERE agency_id = :agencyId AND tags @> :tag::jsonb", nativeQuery = true)
    List<AgencyClient> findByTag(@Param("agencyId") UUID agencyId, @Param("tag") String tagJson);

    /**
     * Find all client IDs for agency.
     */
    @Query("SELECT c.id FROM AgencyClient c WHERE c.agency.id = :agencyId")
    List<UUID> findIdsByAgencyId(@Param("agencyId") UUID agencyId);

    /**
     * Find client with agency details.
     */
    @Query("SELECT c FROM AgencyClient c JOIN FETCH c.agency WHERE c.id = :id")
    Optional<AgencyClient> findByIdWithAgency(@Param("id") UUID id);

    /**
     * Find client by client organization ID.
     */
    Optional<AgencyClient> findByClientOrganizationId(UUID clientOrganizationId);
}
