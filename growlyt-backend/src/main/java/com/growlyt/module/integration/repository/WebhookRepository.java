package com.growlyt.module.integration.repository;

import com.growlyt.module.integration.entity.Webhook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Webhook entity.
 */
@Repository
public interface WebhookRepository extends JpaRepository<Webhook, UUID> {

    /**
     * Find all webhooks for an organization.
     */
    List<Webhook> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId);

    /**
     * Find all webhooks for an organization (paginated).
     */
    Page<Webhook> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find active webhooks for an organization.
     */
    List<Webhook> findByOrganization_IdAndIsActiveTrue(UUID organizationId);

    /**
     * Find webhooks subscribed to a specific event type.
     * Uses JSONB containment to check if event is in the events array.
     */
    @Query(value = "SELECT * FROM webhooks w WHERE w.organization_id = :orgId " +
           "AND w.is_active = true AND w.events @> :eventJson::jsonb",
           nativeQuery = true)
    List<Webhook> findActiveWebhooksForEvent(@Param("orgId") UUID organizationId, @Param("eventJson") String eventJson);

    /**
     * Find all active webhooks that could receive a specific event pattern.
     */
    @Query("SELECT w FROM Webhook w WHERE w.organization.id = :orgId AND w.isActive = true")
    List<Webhook> findAllActiveForOrganization(@Param("orgId") UUID organizationId);

    /**
     * Count active webhooks for an organization.
     */
    @Query("SELECT COUNT(w) FROM Webhook w WHERE w.organization.id = :orgId AND w.isActive = true")
    long countActiveByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find webhooks with high failure rates.
     */
    @Query("SELECT w FROM Webhook w WHERE w.consecutiveFailures >= :threshold AND w.isActive = true")
    List<Webhook> findWebhooksWithHighFailures(@Param("threshold") int threshold);

    /**
     * Check if webhook name exists for organization.
     */
    boolean existsByOrganization_IdAndName(UUID organizationId, String name);
}
