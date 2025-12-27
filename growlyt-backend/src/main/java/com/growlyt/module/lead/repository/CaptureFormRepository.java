package com.growlyt.module.lead.repository;

import com.growlyt.module.lead.entity.CaptureForm;
import com.growlyt.module.lead.entity.FormType;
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
 * Repository for CaptureForm entity.
 */
@Repository
public interface CaptureFormRepository extends JpaRepository<CaptureForm, UUID> {

    /**
     * Find by organization.
     */
    Page<CaptureForm> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find all by organization.
     */
    List<CaptureForm> findByOrganizationIdOrderByName(UUID organizationId);

    /**
     * Find active forms by organization.
     */
    List<CaptureForm> findByOrganizationIdAndIsActiveTrueOrderByName(UUID organizationId);

    /**
     * Find by website.
     */
    List<CaptureForm> findByWebsiteIdOrderByName(UUID websiteId);

    /**
     * Find active forms by website.
     */
    List<CaptureForm> findByWebsiteIdAndIsActiveTrueOrderByName(UUID websiteId);

    /**
     * Find by form type.
     */
    List<CaptureForm> findByOrganizationIdAndFormType(UUID organizationId, FormType formType);

    /**
     * Find by ID and organization.
     */
    Optional<CaptureForm> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Increment submission count.
     */
    @Modifying
    @Query("UPDATE CaptureForm f SET f.submissionCount = f.submissionCount + 1, f.updatedAt = CURRENT_TIMESTAMP WHERE f.id = :formId")
    void incrementSubmissionCount(@Param("formId") UUID formId);

    /**
     * Count forms by organization.
     */
    long countByOrganizationId(UUID organizationId);

    /**
     * Count active forms by organization.
     */
    long countByOrganizationIdAndIsActiveTrue(UUID organizationId);
}
