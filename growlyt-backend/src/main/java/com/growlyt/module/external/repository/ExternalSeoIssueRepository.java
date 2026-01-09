package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalSeoIssue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ExternalSeoIssue entity operations.
 */
@Repository
public interface ExternalSeoIssueRepository extends JpaRepository<ExternalSeoIssue, UUID> {

    /**
     * Find issue by ID and organization.
     */
    Optional<ExternalSeoIssue> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Find issues for an organization.
     */
    Page<ExternalSeoIssue> findByOrganizationId(UUID organizationId, Pageable pageable);

    /**
     * Find issues for a site.
     */
    Page<ExternalSeoIssue> findByExternalSiteId(UUID siteId, Pageable pageable);

    /**
     * Find issues for a site in an organization.
     */
    Page<ExternalSeoIssue> findByOrganizationIdAndExternalSiteId(
            UUID organizationId, UUID siteId, Pageable pageable);

    /**
     * Find issues for an audit.
     */
    Page<ExternalSeoIssue> findByAuditId(UUID auditId, Pageable pageable);

    /**
     * Find issues for a page.
     */
    List<ExternalSeoIssue> findByPageId(UUID pageId);

    /**
     * Find open issues for a site.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.externalSite.id = :siteId " +
            "AND i.status = 'OPEN' ORDER BY " +
            "CASE i.severity WHEN 'CRITICAL' THEN 1 WHEN 'HIGH' THEN 2 " +
            "WHEN 'MEDIUM' THEN 3 WHEN 'LOW' THEN 4 ELSE 5 END")
    Page<ExternalSeoIssue> findOpenIssuesBySite(@Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Find issues by severity.
     */
    Page<ExternalSeoIssue> findByOrganizationIdAndSeverity(
            UUID organizationId, String severity, Pageable pageable);

    /**
     * Find issues by category.
     */
    Page<ExternalSeoIssue> findByOrganizationIdAndCategory(
            UUID organizationId, String category, Pageable pageable);

    /**
     * Find issues by status.
     */
    Page<ExternalSeoIssue> findByOrganizationIdAndStatus(
            UUID organizationId, String status, Pageable pageable);

    /**
     * Find issues by type.
     */
    Page<ExternalSeoIssue> findByOrganizationIdAndIssueType(
            UUID organizationId, String issueType, Pageable pageable);

    /**
     * Find critical issues for a site.
     */
    List<ExternalSeoIssue> findByExternalSiteIdAndSeverity(UUID siteId, String severity);

    /**
     * Find issues by page and type.
     */
    Optional<ExternalSeoIssue> findByPageIdAndIssueType(UUID pageId, String issueType);

    /**
     * Count issues by severity for a site.
     */
    long countByExternalSiteIdAndSeverity(UUID siteId, String severity);

    /**
     * Count issues by status for a site.
     */
    long countByExternalSiteIdAndStatus(UUID siteId, String status);

    /**
     * Count issues by category for a site.
     */
    long countByExternalSiteIdAndCategory(UUID siteId, String category);

    /**
     * Count total issues for a site.
     */
    long countByExternalSiteId(UUID siteId);

    /**
     * Count open issues for a site.
     */
    @Query("SELECT COUNT(i) FROM ExternalSeoIssue i WHERE i.externalSite.id = :siteId " +
            "AND i.status = 'OPEN'")
    long countOpenIssuesBySite(@Param("siteId") UUID siteId);

    /**
     * Get issue counts by severity for a site.
     */
    @Query("SELECT i.severity, COUNT(i) FROM ExternalSeoIssue i " +
            "WHERE i.externalSite.id = :siteId AND i.status = 'OPEN' " +
            "GROUP BY i.severity")
    List<Object[]> countBySeverityForSite(@Param("siteId") UUID siteId);

    /**
     * Get issue counts by category for a site.
     */
    @Query("SELECT i.category, COUNT(i) FROM ExternalSeoIssue i " +
            "WHERE i.externalSite.id = :siteId AND i.status = 'OPEN' " +
            "GROUP BY i.category")
    List<Object[]> countByCategoryForSite(@Param("siteId") UUID siteId);

    /**
     * Get issue counts by type for a site.
     */
    @Query("SELECT i.issueType, COUNT(i) FROM ExternalSeoIssue i " +
            "WHERE i.externalSite.id = :siteId AND i.status = 'OPEN' " +
            "GROUP BY i.issueType ORDER BY COUNT(i) DESC")
    List<Object[]> countByTypeForSite(@Param("siteId") UUID siteId);

    /**
     * Find top issues by occurrence count.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.externalSite.id = :siteId " +
            "AND i.status = 'OPEN' ORDER BY i.occurrences DESC")
    List<ExternalSeoIssue> findTopIssuesByOccurrences(
            @Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Delete issues for a site.
     */
    void deleteByExternalSiteId(UUID siteId);

    /**
     * Delete issues for an audit.
     */
    void deleteByAuditId(UUID auditId);

    /**
     * Filter issues with multiple criteria.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.organization.id = :orgId " +
            "AND (:siteId IS NULL OR i.externalSite.id = :siteId) " +
            "AND (:severity IS NULL OR i.severity = :severity) " +
            "AND (:category IS NULL OR i.category = :category) " +
            "AND (:status IS NULL OR i.status = :status)")
    Page<ExternalSeoIssue> findWithFilters(
            @Param("orgId") UUID organizationId,
            @Param("siteId") UUID siteId,
            @Param("severity") String severity,
            @Param("category") String category,
            @Param("status") String status,
            Pageable pageable);
}
