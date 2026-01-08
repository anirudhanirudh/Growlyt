package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.CustomSiteWebhook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for CustomSiteWebhook entity operations.
 */
@Repository
public interface CustomSiteWebhookRepository extends JpaRepository<CustomSiteWebhook, UUID> {

    /**
     * Find webhook by external site ID.
     */
    Optional<CustomSiteWebhook> findByExternalSiteId(UUID externalSiteId);

    /**
     * Find all webhooks for an organization.
     */
    List<CustomSiteWebhook> findByOrganizationId(UUID organizationId);

    /**
     * Find active webhooks for an organization.
     */
    List<CustomSiteWebhook> findByOrganizationIdAndIsActiveTrue(UUID organizationId);

    /**
     * Find webhook by ID and organization.
     */
    Optional<CustomSiteWebhook> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Find webhook by external site ID and organization.
     */
    Optional<CustomSiteWebhook> findByExternalSiteIdAndOrganizationId(UUID externalSiteId, UUID organizationId);

    /**
     * Check if webhook exists for an external site.
     */
    boolean existsByExternalSiteId(UUID externalSiteId);

    /**
     * Find webhooks with failures.
     */
    @Query("SELECT w FROM CustomSiteWebhook w WHERE w.organization.id = :orgId AND w.failureCount > 0")
    List<CustomSiteWebhook> findWithFailures(@Param("orgId") UUID organizationId);

    /**
     * Find unhealthy webhooks (high failure count).
     */
    @Query("SELECT w FROM CustomSiteWebhook w WHERE w.isActive = true AND w.failureCount >= 5")
    List<CustomSiteWebhook> findUnhealthyWebhooks();

    /**
     * Count active webhooks for an organization.
     */
    long countByOrganizationIdAndIsActiveTrue(UUID organizationId);
}
