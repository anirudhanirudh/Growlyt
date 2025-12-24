package com.growlyt.module.onboarding.repository;

import com.growlyt.module.onboarding.entity.OnboardingProgress;
import com.growlyt.module.onboarding.entity.OnboardingStepType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for OnboardingProgress entities.
 */
@Repository
public interface OnboardingProgressRepository extends JpaRepository<OnboardingProgress, UUID> {

    /**
     * Find progress for an organization.
     */
    Optional<OnboardingProgress> findByOrganization_Id(UUID organizationId);

    /**
     * Check if onboarding is complete for an organization.
     */
    @Query("SELECT CASE WHEN op.completedAt IS NOT NULL THEN true ELSE false END FROM OnboardingProgress op WHERE op.organization.id = :organizationId")
    boolean isCompletedByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Find incomplete onboarding progress records.
     */
    @Query("SELECT op FROM OnboardingProgress op WHERE op.completedAt IS NULL ORDER BY op.lastActiveAt DESC")
    List<OnboardingProgress> findIncomplete();

    /**
     * Find progress records at a specific step.
     */
    @Query("SELECT op FROM OnboardingProgress op WHERE op.currentStep = :step AND op.completedAt IS NULL")
    List<OnboardingProgress> findByCurrentStep(@Param("step") OnboardingStepType step);

    /**
     * Find stale progress records (not updated in N days).
     */
    @Query("SELECT op FROM OnboardingProgress op WHERE op.completedAt IS NULL AND op.lastActiveAt < :since")
    List<OnboardingProgress> findStaleProgress(@Param("since") Instant since);

    /**
     * Count completed onboarding.
     */
    @Query("SELECT COUNT(op) FROM OnboardingProgress op WHERE op.completedAt IS NOT NULL")
    long countCompleted();

    /**
     * Count in-progress onboarding.
     */
    @Query("SELECT COUNT(op) FROM OnboardingProgress op WHERE op.completedAt IS NULL")
    long countInProgress();

    /**
     * Delete progress for an organization.
     */
    void deleteByOrganization_Id(UUID organizationId);
}
