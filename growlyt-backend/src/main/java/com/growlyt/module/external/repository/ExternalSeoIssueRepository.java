package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalSeoIssue;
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
 * Repository for ExternalSeoIssue entity operations.
 */
@Repository
public interface ExternalSeoIssueRepository extends JpaRepository<ExternalSeoIssue, UUID> {

    /**
     * Find issue by ID and organization.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.id = :id AND i.organization.id = :orgId")
    Optional<ExternalSeoIssue> findByIdAndOrganizationId(@Param("id") UUID id, @Param("orgId") UUID organizationId);

    /**
     * Find issues for an organization.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.organization.id = :orgId")
    Page<ExternalSeoIssue> findByOrganizationId(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find issues for a site.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.externalSite.id = :siteId")
    Page<ExternalSeoIssue> findByExternalSiteId(@Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Find issues for a site in an organization.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.organization.id = :orgId AND i.externalSite.id = :siteId")
    Page<ExternalSeoIssue> findByOrganizationIdAndExternalSiteId(
            @Param("orgId") UUID organizationId, @Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Find issues for an audit.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.audit.id = :auditId")
    Page<ExternalSeoIssue> findByAuditId(@Param("auditId") UUID auditId, Pageable pageable);

    /**
     * Find issues for a page.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.page.id = :pageId")
    List<ExternalSeoIssue> findByPageId(@Param("pageId") UUID pageId);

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
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.organization.id = :orgId AND i.severity = :severity")
    Page<ExternalSeoIssue> findByOrganizationIdAndSeverity(
            @Param("orgId") UUID organizationId, @Param("severity") String severity, Pageable pageable);

    /**
     * Find issues by category.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.organization.id = :orgId AND i.category = :category")
    Page<ExternalSeoIssue> findByOrganizationIdAndCategory(
            @Param("orgId") UUID organizationId, @Param("category") String category, Pageable pageable);

    /**
     * Find issues by status.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.organization.id = :orgId AND i.status = :status")
    Page<ExternalSeoIssue> findByOrganizationIdAndStatus(
            @Param("orgId") UUID organizationId, @Param("status") String status, Pageable pageable);

    /**
     * Find issues by type.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.organization.id = :orgId AND i.issueType = :issueType")
    Page<ExternalSeoIssue> findByOrganizationIdAndIssueType(
            @Param("orgId") UUID organizationId, @Param("issueType") String issueType, Pageable pageable);

    /**
     * Find critical issues for a site.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.externalSite.id = :siteId AND i.severity = :severity")
    List<ExternalSeoIssue> findByExternalSiteIdAndSeverity(@Param("siteId") UUID siteId, @Param("severity") String severity);

    /**
     * Find issues by page and type.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.page.id = :pageId AND i.issueType = :issueType")
    Optional<ExternalSeoIssue> findByPageIdAndIssueType(@Param("pageId") UUID pageId, @Param("issueType") String issueType);

    /**
     * Count issues by severity for a site.
     */
    @Query("SELECT COUNT(i) FROM ExternalSeoIssue i WHERE i.externalSite.id = :siteId AND i.severity = :severity")
    long countByExternalSiteIdAndSeverity(@Param("siteId") UUID siteId, @Param("severity") String severity);

    /**
     * Count issues by status for a site.
     */
    @Query("SELECT COUNT(i) FROM ExternalSeoIssue i WHERE i.externalSite.id = :siteId AND i.status = :status")
    long countByExternalSiteIdAndStatus(@Param("siteId") UUID siteId, @Param("status") String status);

    /**
     * Count issues by category for a site.
     */
    @Query("SELECT COUNT(i) FROM ExternalSeoIssue i WHERE i.externalSite.id = :siteId AND i.category = :category")
    long countByExternalSiteIdAndCategory(@Param("siteId") UUID siteId, @Param("category") String category);

    /**
     * Count total issues for a site.
     */
    @Query("SELECT COUNT(i) FROM ExternalSeoIssue i WHERE i.externalSite.id = :siteId")
    long countByExternalSiteId(@Param("siteId") UUID siteId);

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
     * Find top issues for a site (limited).
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.externalSite.id = :siteId " +
            "AND i.status = 'OPEN' ORDER BY " +
            "CASE i.severity WHEN 'CRITICAL' THEN 1 WHEN 'HIGH' THEN 2 " +
            "WHEN 'MEDIUM' THEN 3 WHEN 'LOW' THEN 4 ELSE 5 END")
    List<ExternalSeoIssue> findTopIssuesBySite(@Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Find issues by external site ID and status.
     */
    @Query("SELECT i FROM ExternalSeoIssue i WHERE i.externalSite.id = :siteId AND i.status = :status")
    List<ExternalSeoIssue> findByExternalSiteIdAndStatus(@Param("siteId") UUID externalSiteId, @Param("status") String status);

    /**
     * Delete issues for a site.
     */
    @Modifying
    @Query("DELETE FROM ExternalSeoIssue i WHERE i.externalSite.id = :siteId")
    void deleteByExternalSiteId(@Param("siteId") UUID siteId);

    /**
     * Delete issues for an audit.
     */
    @Modifying
    @Query("DELETE FROM ExternalSeoIssue i WHERE i.audit.id = :auditId")
    void deleteByAuditId(@Param("auditId") UUID auditId);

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
