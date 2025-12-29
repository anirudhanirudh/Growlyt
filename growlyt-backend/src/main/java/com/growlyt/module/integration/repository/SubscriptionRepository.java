package com.growlyt.module.integration.repository;

import com.growlyt.module.integration.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Subscription entity.
 */
@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    /**
     * Find by organization ID.
     */
    Optional<Subscription> findByOrganization_Id(UUID organizationId);

    /**
     * Find by Stripe subscription ID.
     */
    Optional<Subscription> findByStripeSubscriptionId(String stripeSubscriptionId);

    /**
     * Find active subscription for organization.
     */
    @Query("SELECT s FROM Subscription s WHERE s.organization.id = :orgId AND s.status IN ('active', 'trialing')")
    Optional<Subscription> findActiveByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find subscriptions by status.
     */
    List<Subscription> findByStatus(String status);

    /**
     * Find subscriptions by plan.
     */
    List<Subscription> findByPlanId(String planId);

    /**
     * Count subscriptions by plan.
     */
    @Query("SELECT s.planId, COUNT(s) FROM Subscription s WHERE s.status IN ('active', 'trialing') GROUP BY s.planId")
    List<Object[]> countByPlan();

    /**
     * Find subscriptions scheduled for cancellation.
     */
    @Query("SELECT s FROM Subscription s WHERE s.cancelAtPeriodEnd = true AND s.status = 'active'")
    List<Subscription> findScheduledForCancellation();

    /**
     * Find past due subscriptions.
     */
    List<Subscription> findByStatusOrderByUpdatedAtDesc(String status);
}
