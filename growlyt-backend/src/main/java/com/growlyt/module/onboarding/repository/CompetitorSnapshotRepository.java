package com.growlyt.module.onboarding.repository;

import com.growlyt.module.onboarding.entity.CompetitorSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for CompetitorSnapshot entities.
 */
@Repository
public interface CompetitorSnapshotRepository extends JpaRepository<CompetitorSnapshot, UUID> {

    /**
     * Find active competitors for a business profile.
     */
    @Query("SELECT cs FROM CompetitorSnapshot cs WHERE cs.businessProfile.id = :profileId AND cs.isActive = true ORDER BY cs.rankPosition")
    List<CompetitorSnapshot> findActiveByProfileId(@Param("profileId") UUID profileId);

    /**
     * Find all competitors for a business profile.
     */
    @Query("SELECT cs FROM CompetitorSnapshot cs WHERE cs.businessProfile.id = :profileId ORDER BY cs.rankPosition")
    List<CompetitorSnapshot> findByProfileId(@Param("profileId") UUID profileId);

    /**
     * Find competitor by ID and profile ID.
     */
    @Query("SELECT cs FROM CompetitorSnapshot cs WHERE cs.id = :id AND cs.businessProfile.id = :profileId")
    Optional<CompetitorSnapshot> findByIdAndProfileId(@Param("id") UUID id, @Param("profileId") UUID profileId);

    /**
     * Find competitor by URL for a profile.
     */
    @Query("SELECT cs FROM CompetitorSnapshot cs WHERE cs.businessProfile.id = :profileId AND cs.url = :url")
    Optional<CompetitorSnapshot> findByProfileIdAndUrl(@Param("profileId") UUID profileId, @Param("url") String url);

    /**
     * Count active competitors for a profile.
     */
    @Query("SELECT COUNT(cs) FROM CompetitorSnapshot cs WHERE cs.businessProfile.id = :profileId AND cs.isActive = true")
    long countActiveByProfileId(@Param("profileId") UUID profileId);

    /**
     * Update rank positions for competitors.
     */
    @Modifying
    @Query("UPDATE CompetitorSnapshot cs SET cs.rankPosition = :position WHERE cs.id = :id")
    void updateRankPosition(@Param("id") UUID id, @Param("position") Integer position);

    /**
     * Deactivate all competitors for a profile.
     */
    @Modifying
    @Query("UPDATE CompetitorSnapshot cs SET cs.isActive = false WHERE cs.businessProfile.id = :profileId")
    void deactivateAllByProfileId(@Param("profileId") UUID profileId);

    /**
     * Delete all competitors for a profile.
     */
    @Modifying
    @Query("DELETE FROM CompetitorSnapshot cs WHERE cs.businessProfile.id = :profileId")
    void deleteByProfileId(@Param("profileId") UUID profileId);

    /**
     * Check if competitor URL exists for profile.
     */
    @Query("SELECT COUNT(cs) > 0 FROM CompetitorSnapshot cs WHERE cs.businessProfile.id = :profileId AND cs.url = :url")
    boolean existsByProfileIdAndUrl(@Param("profileId") UUID profileId, @Param("url") String url);
}
