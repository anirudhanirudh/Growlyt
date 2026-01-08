package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.WebhookDeliveryLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for WebhookDeliveryLog entity operations.
 */
@Repository
public interface WebhookDeliveryLogRepository extends JpaRepository<WebhookDeliveryLog, UUID> {

    /**
     * Find delivery logs for a webhook.
     */
    Page<WebhookDeliveryLog> findByWebhookId(UUID webhookId, Pageable pageable);

    /**
     * Find delivery logs for an organization.
     */
    Page<WebhookDeliveryLog> findByOrganizationId(UUID organizationId, Pageable pageable);

    /**
     * Find pending deliveries.
     */
    @Query("SELECT d FROM WebhookDeliveryLog d WHERE d.status = 'PENDING' AND d.scheduledAt <= :now")
    List<WebhookDeliveryLog> findPendingDeliveries(@Param("now") Instant now);

    /**
     * Find deliveries that need retry.
     */
    @Query("SELECT d FROM WebhookDeliveryLog d WHERE d.status = 'RETRYING' AND d.nextRetryAt <= :now")
    List<WebhookDeliveryLog> findDeliveriesNeedingRetry(@Param("now") Instant now);

    /**
     * Find recent deliveries for a webhook.
     */
    @Query("SELECT d FROM WebhookDeliveryLog d WHERE d.webhook.id = :webhookId ORDER BY d.createdAt DESC")
    List<WebhookDeliveryLog> findRecentByWebhook(@Param("webhookId") UUID webhookId, Pageable pageable);

    /**
     * Count deliveries by status for a webhook.
     */
    long countByWebhookIdAndStatus(UUID webhookId, String status);

    /**
     * Count failed deliveries for an organization.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, String status);

    /**
     * Delete old delivered logs (cleanup).
     */
    @Query("DELETE FROM WebhookDeliveryLog d WHERE d.status = 'DELIVERED' AND d.createdAt < :threshold")
    void deleteOldDeliveredLogs(@Param("threshold") Instant threshold);
}
