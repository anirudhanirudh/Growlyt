package com.growlyt.module.lead.repository;

import com.growlyt.module.lead.entity.NurtureEnrollment;
import com.growlyt.module.lead.entity.NurtureStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for NurtureEnrollment entity.
 */
@Repository
public interface NurtureEnrollmentRepository extends JpaRepository<NurtureEnrollment, UUID> {

    /**
     * Find by lead and sequence.
     */
    Optional<NurtureEnrollment> findByLeadIdAndSequenceId(UUID leadId, UUID sequenceId);

    /**
     * Find by lead.
     */
    List<NurtureEnrollment> findByLeadId(UUID leadId);

    /**
     * Find active enrollment for lead.
     */
    Optional<NurtureEnrollment> findByLeadIdAndStatus(UUID leadId, NurtureStatus status);

    /**
     * Find enrollments ready for processing.
     */
    @Query("SELECT e FROM NurtureEnrollment e WHERE e.status = com.growlyt.module.lead.entity.NurtureStatus.ACTIVE AND e.nextStepAt <= :now")
    List<NurtureEnrollment> findReadyForProcessing(@Param("now") Instant now);

    /**
     * Find by sequence.
     */
    List<NurtureEnrollment> findBySequenceId(UUID sequenceId);

    /**
     * Find active enrollments by sequence.
     */
    List<NurtureEnrollment> findBySequenceIdAndStatus(UUID sequenceId, NurtureStatus status);

    /**
     * Count by sequence and status.
     */
    long countBySequenceIdAndStatus(UUID sequenceId, NurtureStatus status);

    /**
     * Count active enrollments.
     */
    long countBySequenceIdAndStatusIn(UUID sequenceId, List<NurtureStatus> statuses);

    /**
     * Check if lead is enrolled in sequence.
     */
    boolean existsByLeadIdAndSequenceIdAndStatusIn(UUID leadId, UUID sequenceId, List<NurtureStatus> statuses);
}
