package com.growlyt.module.onboarding.repository;

import com.growlyt.module.onboarding.entity.BusinessProfile;
import com.growlyt.module.onboarding.entity.ProfileStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for BusinessProfile entities.
 */
@Repository
public interface BusinessProfileRepository extends JpaRepository<BusinessProfile, UUID> {

    /**
     * Find the active profile for an organization.
     */
    @Query("SELECT bp FROM BusinessProfile bp WHERE bp.organization.id = :organizationId AND bp.status = com.growlyt.module.onboarding.entity.ProfileStatus.ACTIVE")
    Optional<BusinessProfile> findActiveByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Find any profile for an organization (regardless of status).
     */
    @Query("SELECT bp FROM BusinessProfile bp WHERE bp.organization.id = :organizationId ORDER BY bp.createdAt DESC")
    List<BusinessProfile> findByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Find the latest profile for an organization.
     */
    @Query("SELECT bp FROM BusinessProfile bp WHERE bp.organization.id = :organizationId ORDER BY bp.createdAt DESC")
    Optional<BusinessProfile> findLatestByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Check if an active profile exists for an organization.
     */
    @Query("SELECT COUNT(bp) > 0 FROM BusinessProfile bp WHERE bp.organization.id = :organizationId AND bp.status = com.growlyt.module.onboarding.entity.ProfileStatus.ACTIVE")
    boolean existsActiveByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Find all profiles by status.
     */
    List<BusinessProfile> findByStatus(ProfileStatus status);

    /**
     * Find profiles with incomplete onboarding.
     */
    @Query("SELECT bp FROM BusinessProfile bp WHERE bp.organization.id = :organizationId AND bp.onboardingCompleted = false")
    Optional<BusinessProfile> findIncompleteByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Find profile with personas loaded.
     */
    @Query("SELECT DISTINCT bp FROM BusinessProfile bp LEFT JOIN FETCH bp.personas WHERE bp.id = :id")
    Optional<BusinessProfile> findByIdWithPersonas(@Param("id") UUID id);

    /**
     * Find profile with all relationships.
     */
    @Query("SELECT DISTINCT bp FROM BusinessProfile bp " +
           "LEFT JOIN FETCH bp.personas " +
           "LEFT JOIN FETCH bp.competitors " +
           "LEFT JOIN FETCH bp.industry " +
           "WHERE bp.id = :id")
    Optional<BusinessProfile> findByIdWithRelationships(@Param("id") UUID id);

    /**
     * Find profile for organization with all relationships.
     */
    @Query("SELECT DISTINCT bp FROM BusinessProfile bp " +
           "LEFT JOIN FETCH bp.personas " +
           "LEFT JOIN FETCH bp.competitors " +
           "LEFT JOIN FETCH bp.industry " +
           "WHERE bp.organization.id = :organizationId AND bp.status = com.growlyt.module.onboarding.entity.ProfileStatus.ACTIVE")
    Optional<BusinessProfile> findActiveByOrganizationIdWithRelationships(@Param("organizationId") UUID organizationId);

    /**
     * Count profiles by industry.
     */
    @Query("SELECT COUNT(bp) FROM BusinessProfile bp WHERE bp.industry.id = :industryId AND bp.status = com.growlyt.module.onboarding.entity.ProfileStatus.ACTIVE")
    long countByIndustryId(@Param("industryId") UUID industryId);

    /**
     * Find profile by ID and organization ID (for authorization).
     */
    @Query("SELECT bp FROM BusinessProfile bp WHERE bp.id = :id AND bp.organization.id = :organizationId")
    Optional<BusinessProfile> findByIdAndOrganizationId(@Param("id") UUID id, @Param("organizationId") UUID organizationId);
}
