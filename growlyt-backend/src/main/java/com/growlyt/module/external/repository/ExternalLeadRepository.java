package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalLead;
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
 * Repository for ExternalLead entity.
 */
@Repository
public interface ExternalLeadRepository extends JpaRepository<ExternalLead, UUID> {

    List<ExternalLead> findByOrganizationId(UUID organizationId);

    Page<ExternalLead> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<ExternalLead> findByOrganizationIdAndId(UUID organizationId, UUID id);

    List<ExternalLead> findByOrganizationIdAndEmbedFormId(UUID organizationId, UUID embedFormId);

    Page<ExternalLead> findByOrganizationIdAndEmbedFormId(UUID organizationId, UUID embedFormId, Pageable pageable);

    List<ExternalLead> findByOrganizationIdAndExternalSiteId(UUID organizationId, UUID externalSiteId);

    Page<ExternalLead> findByOrganizationIdAndExternalSiteId(UUID organizationId, UUID externalSiteId, Pageable pageable);

    List<ExternalLead> findByOrganizationIdAndStatus(UUID organizationId, String status);

    Page<ExternalLead> findByOrganizationIdAndStatus(UUID organizationId, String status, Pageable pageable);

    Optional<ExternalLead> findByOrganizationIdAndEmail(UUID organizationId, String email);

    @Query("SELECT el FROM ExternalLead el WHERE el.organizationId = :organizationId " +
            "AND el.syncedToMainLeads = false")
    List<ExternalLead> findUnsyncedLeads(@Param("organizationId") UUID organizationId);

    @Query("SELECT el FROM ExternalLead el WHERE el.organizationId = :organizationId " +
            "AND el.createdAt >= :since ORDER BY el.createdAt DESC")
    List<ExternalLead> findRecentLeads(
            @Param("organizationId") UUID organizationId,
            @Param("since") Instant since);

    @Query("SELECT COUNT(el) FROM ExternalLead el WHERE el.organizationId = :organizationId " +
            "AND el.status = :status")
    long countByOrganizationIdAndStatus(
            @Param("organizationId") UUID organizationId,
            @Param("status") String status);

    @Query("SELECT COUNT(el) FROM ExternalLead el WHERE el.embedFormId = :formId")
    long countByEmbedFormId(@Param("formId") UUID formId);

    @Query("SELECT el.status, COUNT(el) FROM ExternalLead el " +
            "WHERE el.organizationId = :organizationId GROUP BY el.status")
    List<Object[]> countByStatus(@Param("organizationId") UUID organizationId);

    @Query("SELECT DATE(el.createdAt), COUNT(el) FROM ExternalLead el " +
            "WHERE el.organizationId = :organizationId AND el.createdAt >= :since " +
            "GROUP BY DATE(el.createdAt) ORDER BY DATE(el.createdAt)")
    List<Object[]> getLeadsByDay(
            @Param("organizationId") UUID organizationId,
            @Param("since") Instant since);

    boolean existsByOrganizationIdAndEmailAndEmbedFormId(UUID organizationId, String email, UUID embedFormId);

    // Additional methods for Lead Management Integration (BE-350)

    Page<ExternalLead> findByOrganizationIdAndExternalSiteIdAndStatus(
            UUID organizationId, UUID externalSiteId, String status, Pageable pageable);

    Optional<ExternalLead> findByIdAndOrganizationId(UUID id, UUID organizationId);

    long countByOrganizationIdAndExternalSiteId(UUID organizationId, UUID externalSiteId);

    long countByExternalSiteIdAndStatus(UUID externalSiteId, String status);

    /**
     * Find leads by external site and date range.
     */
    @Query("SELECT el FROM ExternalLead el WHERE el.externalSiteId = :siteId " +
            "AND el.createdAt BETWEEN :startDate AND :endDate")
    List<ExternalLead> findByExternalSiteIdAndDateRange(
            @Param("siteId") UUID siteId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    /**
     * Get leads by day for a specific site.
     */
    @Query("SELECT DATE(el.createdAt), COUNT(el) FROM ExternalLead el " +
            "WHERE el.externalSiteId = :siteId AND el.createdAt >= :since " +
            "GROUP BY DATE(el.createdAt) ORDER BY DATE(el.createdAt)")
    List<Object[]> getLeadsByDayForSite(
            @Param("siteId") UUID siteId,
            @Param("since") Instant since);
}
