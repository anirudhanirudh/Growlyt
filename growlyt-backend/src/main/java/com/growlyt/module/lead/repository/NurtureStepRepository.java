package com.growlyt.module.lead.repository;

import com.growlyt.module.lead.entity.NurtureStep;
import com.growlyt.module.lead.entity.StepType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for NurtureStep entity.
 */
@Repository
public interface NurtureStepRepository extends JpaRepository<NurtureStep, UUID> {

    /**
     * Find steps by sequence.
     */
    List<NurtureStep> findBySequenceIdOrderByStepNumberAsc(UUID sequenceId);

    /**
     * Find active steps by sequence.
     */
    List<NurtureStep> findBySequenceIdAndIsActiveTrueOrderByStepNumberAsc(UUID sequenceId);

    /**
     * Find step by sequence and number.
     */
    Optional<NurtureStep> findBySequenceIdAndStepNumber(UUID sequenceId, int stepNumber);

    /**
     * Find steps by type.
     */
    List<NurtureStep> findBySequenceIdAndStepType(UUID sequenceId, StepType stepType);

    /**
     * Count steps in sequence.
     */
    long countBySequenceId(UUID sequenceId);

    /**
     * Get max step number.
     */
    @Query("SELECT COALESCE(MAX(s.stepNumber), 0) FROM NurtureStep s WHERE s.sequenceId = :sequenceId")
    int getMaxStepNumber(@Param("sequenceId") UUID sequenceId);

    /**
     * Delete all steps for sequence.
     */
    void deleteBySequenceId(UUID sequenceId);

    /**
     * Reorder steps after deletion.
     */
    @Modifying
    @Query("UPDATE NurtureStep s SET s.stepNumber = s.stepNumber - 1 WHERE s.sequenceId = :sequenceId AND s.stepNumber > :deletedStepNumber")
    void reorderAfterDeletion(@Param("sequenceId") UUID sequenceId, @Param("deletedStepNumber") int deletedStepNumber);
}
