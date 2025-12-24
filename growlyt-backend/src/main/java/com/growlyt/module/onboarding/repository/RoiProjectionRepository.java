package com.growlyt.module.onboarding.repository;

import com.growlyt.module.onboarding.entity.RoiProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for RoiProjection entities.
 */
@Repository
public interface RoiProjectionRepository extends JpaRepository<RoiProjection, UUID> {

    /**
     * Find all projections for an organization.
     */
    @Query("SELECT rp FROM RoiProjection rp WHERE rp.organization.id = :organizationId ORDER BY rp.createdAt DESC")
    List<RoiProjection> findByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Find the latest projection for an organization.
     */
    @Query("SELECT rp FROM RoiProjection rp WHERE rp.organization.id = :organizationId ORDER BY rp.createdAt DESC LIMIT 1")
    Optional<RoiProjection> findLatestByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Find projections for a business profile.
     */
    @Query("SELECT rp FROM RoiProjection rp WHERE rp.businessProfile.id = :profileId ORDER BY rp.createdAt DESC")
    List<RoiProjection> findByProfileId(@Param("profileId") UUID profileId);

    /**
     * Find the latest projection for a business profile.
     */
    @Query("SELECT rp FROM RoiProjection rp WHERE rp.businessProfile.id = :profileId ORDER BY rp.createdAt DESC LIMIT 1")
    Optional<RoiProjection> findLatestByProfileId(@Param("profileId") UUID profileId);

    /**
     * Count projections for an organization.
     */
    long countByOrganization_Id(UUID organizationId);

    /**
     * Find projections with positive ROI.
     */
    @Query("SELECT rp FROM RoiProjection rp WHERE rp.organization.id = :organizationId AND rp.estimatedRoiPercent > 0 ORDER BY rp.estimatedRoiPercent DESC")
    List<RoiProjection> findPositiveRoiByOrganizationId(@Param("organizationId") UUID organizationId);
}
