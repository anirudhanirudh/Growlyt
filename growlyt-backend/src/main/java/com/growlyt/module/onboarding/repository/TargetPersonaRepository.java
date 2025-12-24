package com.growlyt.module.onboarding.repository;

import com.growlyt.module.onboarding.entity.TargetPersona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for TargetPersona entities.
 */
@Repository
public interface TargetPersonaRepository extends JpaRepository<TargetPersona, UUID> {

    /**
     * Find all active personas for a business profile.
     */
    @Query("SELECT tp FROM TargetPersona tp WHERE tp.businessProfile.id = :profileId AND tp.isActive = true ORDER BY tp.priority")
    List<TargetPersona> findActiveByProfileId(@Param("profileId") UUID profileId);

    /**
     * Find all personas for a business profile (including inactive).
     */
    @Query("SELECT tp FROM TargetPersona tp WHERE tp.businessProfile.id = :profileId ORDER BY tp.priority")
    List<TargetPersona> findByProfileId(@Param("profileId") UUID profileId);

    /**
     * Find persona by ID and profile ID.
     */
    @Query("SELECT tp FROM TargetPersona tp WHERE tp.id = :id AND tp.businessProfile.id = :profileId")
    Optional<TargetPersona> findByIdAndProfileId(@Param("id") UUID id, @Param("profileId") UUID profileId);

    /**
     * Find primary persona for a profile.
     */
    @Query("SELECT tp FROM TargetPersona tp WHERE tp.businessProfile.id = :profileId AND tp.priority = 1 AND tp.isActive = true")
    Optional<TargetPersona> findPrimaryByProfileId(@Param("profileId") UUID profileId);

    /**
     * Count active personas for a profile.
     */
    @Query("SELECT COUNT(tp) FROM TargetPersona tp WHERE tp.businessProfile.id = :profileId AND tp.isActive = true")
    long countActiveByProfileId(@Param("profileId") UUID profileId);

    /**
     * Count all personas for a profile.
     */
    long countByBusinessProfile_Id(UUID profileId);

    /**
     * Find AI-generated personas for a profile.
     */
    @Query("SELECT tp FROM TargetPersona tp WHERE tp.businessProfile.id = :profileId AND tp.aiGenerated = true ORDER BY tp.priority")
    List<TargetPersona> findAiGeneratedByProfileId(@Param("profileId") UUID profileId);

    /**
     * Update persona priority.
     */
    @Modifying
    @Query("UPDATE TargetPersona tp SET tp.priority = :priority WHERE tp.id = :id")
    void updatePriority(@Param("id") UUID id, @Param("priority") Integer priority);

    /**
     * Deactivate all personas for a profile.
     */
    @Modifying
    @Query("UPDATE TargetPersona tp SET tp.isActive = false WHERE tp.businessProfile.id = :profileId")
    void deactivateAllByProfileId(@Param("profileId") UUID profileId);

    /**
     * Delete all personas for a profile.
     */
    @Modifying
    @Query("DELETE FROM TargetPersona tp WHERE tp.businessProfile.id = :profileId")
    void deleteByProfileId(@Param("profileId") UUID profileId);

    /**
     * Get search terms for all active personas of a profile.
     */
    @Query("SELECT DISTINCT unnest(tp.searchTerms) FROM TargetPersona tp WHERE tp.businessProfile.id = :profileId AND tp.isActive = true")
    List<String> findAllSearchTermsByProfileId(@Param("profileId") UUID profileId);

    /**
     * Check if persona exists by name for a profile.
     */
    @Query("SELECT COUNT(tp) > 0 FROM TargetPersona tp WHERE tp.businessProfile.id = :profileId AND LOWER(tp.name) = LOWER(:name)")
    boolean existsByProfileIdAndName(@Param("profileId") UUID profileId, @Param("name") String name);
}
