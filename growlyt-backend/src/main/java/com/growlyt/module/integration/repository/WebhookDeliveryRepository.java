package com.growlyt.module.integration.repository;

import com.growlyt.module.integration.entity.WebhookDelivery;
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
 * Repository for WebhookDelivery entity.
 */
@Repository
public interface WebhookDeliveryRepository extends JpaRepository<WebhookDelivery, UUID> {

    /**
     * Find delivery logs for a webhook.
     */
    Page<WebhookDelivery> findByWebhook_IdOrderByCreatedAtDesc(UUID webhookId, Pageable pageable);

    /**
     * Find recent delivery logs for a webhook.
     */
    List<WebhookDelivery> findTop20ByWebhook_IdOrderByCreatedAtDesc(UUID webhookId);

    /**
     * Find deliveries pending retry.
     */
    @Query("SELECT d FROM WebhookDelivery d WHERE d.status = 'retrying' AND d.nextRetryAt <= :now")
    List<WebhookDelivery> findDeliveriesPendingRetry(@Param("now") Instant now);

    /**
     * Find deliveries by status.
     */
    List<WebhookDelivery> findByStatus(String status);

    /**
     * Find deliveries by event ID.
     */
    List<WebhookDelivery> findByEventId(String eventId);

    /**
     * Count successful deliveries for a webhook.
     */
    @Query("SELECT COUNT(d) FROM WebhookDelivery d WHERE d.webhook.id = :webhookId AND d.status = 'success'")
    long countSuccessfulDeliveries(@Param("webhookId") UUID webhookId);

    /**
     * Count failed deliveries for a webhook.
     */
    @Query("SELECT COUNT(d) FROM WebhookDelivery d WHERE d.webhook.id = :webhookId AND d.status = 'failed'")
    long countFailedDeliveries(@Param("webhookId") UUID webhookId);

    /**
     * Get delivery success rate for a webhook.
     */
    @Query("SELECT CAST(SUM(CASE WHEN d.status = 'success' THEN 1 ELSE 0 END) AS double) / COUNT(d) * 100 " +
           "FROM WebhookDelivery d WHERE d.webhook.id = :webhookId AND d.createdAt > :since")
    Double getSuccessRate(@Param("webhookId") UUID webhookId, @Param("since") Instant since);

    /**
     * Get average response time for a webhook.
     */
    @Query("SELECT AVG(d.responseTimeMs) FROM WebhookDelivery d WHERE d.webhook.id = :webhookId " +
           "AND d.status = 'success' AND d.createdAt > :since")
    Double getAverageResponseTime(@Param("webhookId") UUID webhookId, @Param("since") Instant since);

    /**
     * Delete old delivery logs.
     */
    @Query("DELETE FROM WebhookDelivery d WHERE d.createdAt < :threshold")
    void deleteOldLogs(@Param("threshold") Instant threshold);
}
