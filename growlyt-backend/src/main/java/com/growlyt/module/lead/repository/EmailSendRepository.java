package com.growlyt.module.lead.repository;

import com.growlyt.module.lead.entity.EmailSend;
import com.growlyt.module.lead.entity.EmailSendStatus;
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
 * Repository for EmailSend entity.
 */
@Repository
public interface EmailSendRepository extends JpaRepository<EmailSend, UUID> {

    /**
     * Find by organization.
     */
    Page<EmailSend> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find by lead.
     */
    Page<EmailSend> findByLeadIdOrderByCreatedAtDesc(UUID leadId, Pageable pageable);

    /**
     * Find by sequence.
     */
    List<EmailSend> findBySequenceIdOrderByCreatedAtDesc(UUID sequenceId);

    /**
     * Find by tracking ID.
     */
    Optional<EmailSend> findByTrackingId(UUID trackingId);

    /**
     * Find pending sends.
     */
    List<EmailSend> findByStatusAndScheduledAtBeforeOrderByScheduledAtAsc(EmailSendStatus status, Instant now);

    /**
     * Find sends ready to send.
     */
    @Query("SELECT e FROM EmailSend e WHERE e.status = com.growlyt.module.lead.entity.EmailSendStatus.PENDING AND (e.scheduledAt IS NULL OR e.scheduledAt <= :now)")
    List<EmailSend> findReadyToSend(@Param("now") Instant now);

    /**
     * Count by lead and sequence.
     */
    long countByLeadIdAndSequenceId(UUID leadId, UUID sequenceId);

    /**
     * Count opens by lead.
     */
    @Query("SELECT COUNT(e) FROM EmailSend e WHERE e.leadId = :leadId AND e.openedAt IS NOT NULL")
    long countOpensByLead(@Param("leadId") UUID leadId);

    /**
     * Count clicks by lead.
     */
    @Query("SELECT COUNT(e) FROM EmailSend e WHERE e.leadId = :leadId AND e.clickedAt IS NOT NULL")
    long countClicksByLead(@Param("leadId") UUID leadId);

    /**
     * Get sequence email stats.
     */
    @Query("SELECT COUNT(e), SUM(CASE WHEN e.openedAt IS NOT NULL THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN e.clickedAt IS NOT NULL THEN 1 ELSE 0 END) " +
           "FROM EmailSend e WHERE e.sequenceId = :sequenceId")
    List<Object[]> getSequenceStats(@Param("sequenceId") UUID sequenceId);

    /**
     * Find recent sends for lead.
     */
    List<EmailSend> findTop10ByLeadIdOrderByCreatedAtDesc(UUID leadId);

    /**
     * Check if step email already sent to lead.
     */
    boolean existsByLeadIdAndStepIdAndStatusNot(UUID leadId, UUID stepId, EmailSendStatus status);
}
