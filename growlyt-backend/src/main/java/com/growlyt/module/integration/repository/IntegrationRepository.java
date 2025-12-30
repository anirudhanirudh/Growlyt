package com.growlyt.module.integration.repository;

import com.growlyt.module.integration.entity.Integration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Integration entity.
 */
@Repository
public interface IntegrationRepository extends JpaRepository<Integration, UUID> {

    /**
     * Find all integrations for an organization.
     */
    List<Integration> findByOrganization_Id(UUID organizationId);

    /**
     * Find all integrations for an organization (paginated).
     */
    Page<Integration> findByOrganization_Id(UUID organizationId, Pageable pageable);

    /**
     * Find all active integrations for an organization.
     */
    List<Integration> findByOrganization_IdAndStatus(UUID organizationId, String status);

    /**
     * Find integration by organization and provider.
     */
    Optional<Integration> findByOrganization_IdAndProvider(UUID organizationId, String provider);

    /**
     * Find integrations by type.
     */
    List<Integration> findByOrganization_IdAndIntegrationType(UUID organizationId, String integrationType);

    /**
     * Check if organization has a specific provider connected.
     */
    boolean existsByOrganization_IdAndProvider(UUID organizationId, String provider);

    /**
     * Count active integrations for an organization.
     */
    @Query("SELECT COUNT(i) FROM Integration i WHERE i.organization.id = :orgId AND i.status = 'active'")
    long countActiveByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find integrations that need syncing.
     */
    @Query("SELECT i FROM Integration i WHERE i.status = 'active' AND " +
           "(i.lastSyncAt IS NULL OR i.lastSyncAt < :threshold)")
    List<Integration> findIntegrationsNeedingSync(@Param("threshold") java.time.Instant threshold);

    /**
     * Find integrations by status.
     */
    List<Integration> findByStatus(String status);
}
