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
    @Query("SELECT w FROM CustomSiteWebhook w WHERE w.externalSite.id = :siteId")
    Optional<CustomSiteWebhook> findByExternalSiteId(@Param("siteId") UUID externalSiteId);

    /**
     * Find all webhooks for an organization.
     */
    @Query("SELECT w FROM CustomSiteWebhook w WHERE w.organization.id = :orgId")
    List<CustomSiteWebhook> findByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find active webhooks for an organization.
     */
    @Query("SELECT w FROM CustomSiteWebhook w WHERE w.organization.id = :orgId AND w.isActive = true")
    List<CustomSiteWebhook> findByOrganizationIdAndIsActiveTrue(@Param("orgId") UUID organizationId);

    /**
     * Find webhook by ID and organization.
     */
    @Query("SELECT w FROM CustomSiteWebhook w WHERE w.id = :id AND w.organization.id = :orgId")
    Optional<CustomSiteWebhook> findByIdAndOrganizationId(@Param("id") UUID id, @Param("orgId") UUID organizationId);

    /**
     * Find webhook by external site ID and organization.
     */
    @Query("SELECT w FROM CustomSiteWebhook w WHERE w.externalSite.id = :siteId AND w.organization.id = :orgId")
    Optional<CustomSiteWebhook> findByExternalSiteIdAndOrganizationId(@Param("siteId") UUID externalSiteId, @Param("orgId") UUID organizationId);

    /**
     * Check if webhook exists for an external site.
     */
    @Query("SELECT CASE WHEN COUNT(w) > 0 THEN true ELSE false END FROM CustomSiteWebhook w WHERE w.externalSite.id = :siteId")
    boolean existsByExternalSiteId(@Param("siteId") UUID externalSiteId);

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
    @Query("SELECT COUNT(w) FROM CustomSiteWebhook w WHERE w.organization.id = :orgId AND w.isActive = true")
    long countByOrganizationIdAndIsActiveTrue(@Param("orgId") UUID organizationId);
}
