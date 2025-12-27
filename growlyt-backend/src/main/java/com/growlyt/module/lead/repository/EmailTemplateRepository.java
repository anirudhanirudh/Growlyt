package com.growlyt.module.lead.repository;

import com.growlyt.module.lead.entity.EmailTemplate;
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
 * Repository for EmailTemplate entity.
 */
@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, UUID> {

    /**
     * Find by organization.
     */
    Page<EmailTemplate> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find all by organization.
     */
    List<EmailTemplate> findByOrganizationIdOrderByName(UUID organizationId);

    /**
     * Find active templates.
     */
    List<EmailTemplate> findByOrganizationIdAndIsActiveTrueOrderByName(UUID organizationId);

    /**
     * Find by template type.
     */
    List<EmailTemplate> findByOrganizationIdAndTemplateType(UUID organizationId, String templateType);

    /**
     * Find by ID and organization.
     */
    Optional<EmailTemplate> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Increment send count.
     */
    @Modifying
    @Query("UPDATE EmailTemplate t SET t.sendCount = t.sendCount + 1, t.updatedAt = CURRENT_TIMESTAMP WHERE t.id = :templateId")
    void incrementSendCount(@Param("templateId") UUID templateId);

    /**
     * Increment open count.
     */
    @Modifying
    @Query("UPDATE EmailTemplate t SET t.openCount = t.openCount + 1, t.updatedAt = CURRENT_TIMESTAMP WHERE t.id = :templateId")
    void incrementOpenCount(@Param("templateId") UUID templateId);

    /**
     * Increment click count.
     */
    @Modifying
    @Query("UPDATE EmailTemplate t SET t.clickCount = t.clickCount + 1, t.updatedAt = CURRENT_TIMESTAMP WHERE t.id = :templateId")
    void incrementClickCount(@Param("templateId") UUID templateId);

    /**
     * Count templates by organization.
     */
    long countByOrganizationId(UUID organizationId);

    /**
     * Search templates by name.
     */
    @Query("SELECT t FROM EmailTemplate t WHERE t.organizationId = :orgId AND LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<EmailTemplate> searchByName(@Param("orgId") UUID organizationId, @Param("search") String search);
}
