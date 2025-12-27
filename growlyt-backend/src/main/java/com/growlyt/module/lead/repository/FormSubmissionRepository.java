package com.growlyt.module.lead.repository;

import com.growlyt.module.lead.entity.FormSubmission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for FormSubmission entity.
 */
@Repository
public interface FormSubmissionRepository extends JpaRepository<FormSubmission, UUID> {

    /**
     * Find by form.
     */
    Page<FormSubmission> findByFormIdOrderByCreatedAtDesc(UUID formId, Pageable pageable);

    /**
     * Find by organization.
     */
    Page<FormSubmission> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find by lead.
     */
    List<FormSubmission> findByLeadIdOrderByCreatedAtDesc(UUID leadId);

    /**
     * Find unprocessed submissions.
     */
    List<FormSubmission> findByIsProcessedFalseOrderByCreatedAtAsc();

    /**
     * Count submissions by form.
     */
    long countByFormId(UUID formId);

    /**
     * Count submissions in date range.
     */
    @Query("SELECT COUNT(s) FROM FormSubmission s WHERE s.formId = :formId AND s.createdAt >= :startDate")
    long countByFormIdAfter(@Param("formId") UUID formId, @Param("startDate") Instant startDate);

    /**
     * Count submissions by organization in date range.
     */
    @Query("SELECT COUNT(s) FROM FormSubmission s WHERE s.organizationId = :orgId AND s.createdAt >= :startDate")
    long countByOrganizationIdAfter(@Param("orgId") UUID organizationId, @Param("startDate") Instant startDate);
}
