package com.growlyt.module.sales.repository;

import com.growlyt.module.sales.entity.EmailOutreach;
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
 * Repository for EmailOutreach entity.
 */
@Repository
public interface EmailOutreachRepository extends JpaRepository<EmailOutreach, UUID> {

    Page<EmailOutreach> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<EmailOutreach> findByIdAndOrganizationId(UUID id, UUID organizationId);

    Page<EmailOutreach> findBySalesLeadId(UUID salesLeadId, Pageable pageable);

    @Query("SELECT e FROM EmailOutreach e WHERE e.organization.id = :orgId AND e.status = 'QUEUED' " +
            "AND (e.scheduledAt IS NULL OR e.scheduledAt <= :now)")
    List<EmailOutreach> findEmailsReadyToSend(
            @Param("orgId") UUID organizationId,
            @Param("now") Instant now);

    @Query("SELECT COUNT(e) FROM EmailOutreach e WHERE e.organization.id = :orgId " +
            "AND e.sentAt >= :since")
    long countSentSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT COUNT(e) FROM EmailOutreach e WHERE e.organization.id = :orgId " +
            "AND e.openedAt IS NOT NULL AND e.sentAt >= :since")
    long countOpenedSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT COUNT(e) FROM EmailOutreach e WHERE e.organization.id = :orgId " +
            "AND e.repliedAt IS NOT NULL AND e.sentAt >= :since")
    long countRepliedSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT e FROM EmailOutreach e WHERE e.salesLead.id = :leadId AND e.sequence.id = :seqId " +
            "ORDER BY e.stepNumber DESC")
    Optional<EmailOutreach> findLastEmailInSequence(
            @Param("leadId") UUID salesLeadId,
            @Param("seqId") UUID sequenceId);

    Optional<EmailOutreach> findByProviderMessageId(String providerMessageId);
}
