package com.growlyt.module.organization.repository;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.SubscriptionStatus;
import com.growlyt.module.organization.entity.SubscriptionTier;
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
 * Repository for Organization entity operations.
 */
@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    /**
     * Find organization by slug.
     */
    Optional<Organization> findBySlug(String slug);

    /**
     * Check if an organization exists with the given slug.
     */
    boolean existsBySlug(String slug);

    /**
     * Find organization by Stripe customer ID.
     */
    Optional<Organization> findByStripeCustomerId(String stripeCustomerId);

    /**
     * Find organization by Stripe subscription ID.
     */
    Optional<Organization> findByStripeSubscriptionId(String stripeSubscriptionId);

    /**
     * Find organizations by subscription tier.
     */
    List<Organization> findBySubscriptionTier(SubscriptionTier tier);

    /**
     * Find organizations by subscription status.
     */
    List<Organization> findBySubscriptionStatus(SubscriptionStatus status);

    /**
     * Find organizations with trial ending before a date.
     */
    @Query("SELECT o FROM Organization o WHERE o.subscriptionStatus = 'TRIALING' AND o.trialEndsAt <= :date")
    List<Organization> findTrialsEndingBefore(@Param("date") Instant date);

    /**
     * Find organizations by name pattern.
     */
    @Query("SELECT o FROM Organization o WHERE LOWER(o.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Organization> searchByName(@Param("query") String query, Pageable pageable);

    /**
     * Find organizations a user is a member of.
     */
    @Query("SELECT o FROM Organization o JOIN OrganizationMember om ON o.id = om.organization.id " +
           "WHERE om.user.id = :userId")
    List<Organization> findByUserId(@Param("userId") UUID userId);

    /**
     * Find organizations a user is a member of with pagination.
     */
    @Query("SELECT o FROM Organization o JOIN OrganizationMember om ON o.id = om.organization.id " +
           "WHERE om.user.id = :userId")
    Page<Organization> findByUserId(@Param("userId") UUID userId, Pageable pageable);

    /**
     * Count organizations by subscription tier.
     */
    long countBySubscriptionTier(SubscriptionTier tier);

    /**
     * Count organizations by subscription status.
     */
    long countBySubscriptionStatus(SubscriptionStatus status);

    /**
     * Find organizations created in a date range.
     */
    @Query("SELECT o FROM Organization o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    List<Organization> findCreatedBetween(@Param("startDate") Instant startDate,
                                          @Param("endDate") Instant endDate);
}
