package com.growlyt.module.billing.repository;

import com.growlyt.module.billing.entity.StripeEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for StripeEvent entity operations.
 */
@Repository
public interface StripeEventRepository extends JpaRepository<StripeEvent, UUID> {

    /**
     * Find event by Stripe event ID.
     */
    Optional<StripeEvent> findByStripeEventId(String stripeEventId);

    /**
     * Check if event has already been processed.
     */
    boolean existsByStripeEventId(String stripeEventId);
}
