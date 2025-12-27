package com.growlyt.module.lead.repository;

import com.growlyt.module.lead.entity.NurtureSequence;
import com.growlyt.module.lead.entity.TriggerType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for NurtureSequence entity.
 */
@Repository
public interface NurtureSequenceRepository extends JpaRepository<NurtureSequence, UUID> {

    /**
     * Find by organization.
     */
    Page<NurtureSequence> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find all by organization.
     */
    List<NurtureSequence> findByOrganizationIdOrderByName(UUID organizationId);

    /**
     * Find active sequences.
     */
    List<NurtureSequence> findByOrganizationIdAndIsActiveTrueOrderByName(UUID organizationId);

    /**
     * Find by trigger type.
     */
    List<NurtureSequence> findByOrganizationIdAndTriggerTypeAndIsActiveTrue(UUID organizationId, TriggerType triggerType);

    /**
     * Find by ID and organization.
     */
    Optional<NurtureSequence> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Update step count.
     */
    @Modifying
    @Query("UPDATE NurtureSequence s SET s.stepCount = :count, s.updatedAt = CURRENT_TIMESTAMP WHERE s.id = :sequenceId")
    void updateStepCount(@Param("sequenceId") UUID sequenceId, @Param("count") int count);

    /**
     * Increment enrolled count.
     */
    @Modifying
    @Query("UPDATE NurtureSequence s SET s.enrolledCount = s.enrolledCount + 1, s.updatedAt = CURRENT_TIMESTAMP WHERE s.id = :sequenceId")
    void incrementEnrolledCount(@Param("sequenceId") UUID sequenceId);

    /**
     * Increment completed count.
     */
    @Modifying
    @Query("UPDATE NurtureSequence s SET s.completedCount = s.completedCount + 1, s.updatedAt = CURRENT_TIMESTAMP WHERE s.id = :sequenceId")
    void incrementCompletedCount(@Param("sequenceId") UUID sequenceId);

    /**
     * Find all active sequences (for scheduled processing).
     */
    List<NurtureSequence> findByIsActiveTrue();

    /**
     * Count sequences by organization.
     */
    long countByOrganizationId(UUID organizationId);
}
