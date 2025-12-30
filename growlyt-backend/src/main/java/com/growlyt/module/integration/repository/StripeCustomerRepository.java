package com.growlyt.module.integration.repository;

import com.growlyt.module.integration.entity.StripeCustomer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for StripeCustomer entity.
 */
@Repository
public interface StripeCustomerRepository extends JpaRepository<StripeCustomer, UUID> {

    /**
     * Find by organization ID.
     */
    Optional<StripeCustomer> findByOrganization_Id(UUID organizationId);

    /**
     * Find by Stripe customer ID.
     */
    Optional<StripeCustomer> findByStripeCustomerId(String stripeCustomerId);

    /**
     * Check if organization has a Stripe customer.
     */
    boolean existsByOrganization_Id(UUID organizationId);

    /**
     * Find by email.
     */
    Optional<StripeCustomer> findByEmail(String email);
}
