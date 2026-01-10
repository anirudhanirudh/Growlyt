package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalPage;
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
 * Repository for ExternalPage entity operations.
 */
@Repository
public interface ExternalPageRepository extends JpaRepository<ExternalPage, UUID> {

    /**
     * Find page by ID and organization.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.id = :id AND p.organization.id = :orgId")
    Optional<ExternalPage> findByIdAndOrganizationId(@Param("id") UUID id, @Param("orgId") UUID organizationId);

    /**
     * Find pages for an organization.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.organization.id = :orgId")
    Page<ExternalPage> findByOrganizationId(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find pages for a site.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.externalSite.id = :siteId")
    Page<ExternalPage> findByExternalSiteId(@Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Find all pages for a site (without pagination).
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.externalSite.id = :siteId")
    List<ExternalPage> findListByExternalSiteId(@Param("siteId") UUID siteId);

    /**
     * Find all pages for a site (alias without pagination).
     */
    default List<ExternalPage> findByExternalSiteId(UUID siteId) {
        return findListByExternalSiteId(siteId);
    }

    /**
     * Find pages for a site in an organization.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.organization.id = :orgId AND p.externalSite.id = :siteId")
    Page<ExternalPage> findByOrganizationIdAndExternalSiteId(
            @Param("orgId") UUID organizationId, @Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Find pages for an audit.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.audit.id = :auditId")
    Page<ExternalPage> findByAuditId(@Param("auditId") UUID auditId, Pageable pageable);

    /**
     * Find page by URL and site.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.externalSite.id = :siteId AND p.url = :url")
    Optional<ExternalPage> findByExternalSiteIdAndUrl(@Param("siteId") UUID siteId, @Param("url") String url);

    /**
     * Find pages with issues.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.externalSite.id = :siteId " +
            "AND p.issueCount > 0 ORDER BY p.issueCount DESC")
    Page<ExternalPage> findPagesWithIssues(@Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Find pages with broken links.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.externalSite.id = :siteId " +
            "AND p.brokenLinks > 0")
    List<ExternalPage> findPagesWithBrokenLinks(@Param("siteId") UUID siteId);

    /**
     * Find pages missing titles.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.externalSite.id = :siteId " +
            "AND (p.title IS NULL OR p.title = '')")
    List<ExternalPage> findPagesMissingTitle(@Param("siteId") UUID siteId);

    /**
     * Find pages missing meta descriptions.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.externalSite.id = :siteId " +
            "AND (p.metaDescription IS NULL OR p.metaDescription = '')")
    List<ExternalPage> findPagesMissingMetaDescription(@Param("siteId") UUID siteId);

    /**
     * Find non-indexable pages.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.externalSite.id = :siteId " +
            "AND p.isIndexable = false")
    List<ExternalPage> findNonIndexablePages(@Param("siteId") UUID siteId);

    /**
     * Find slow pages.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.externalSite.id = :siteId " +
            "AND p.responseTimeMs > :threshold")
    List<ExternalPage> findSlowPages(
            @Param("siteId") UUID siteId,
            @Param("threshold") Integer thresholdMs);

    /**
     * Find pages with images missing alt text.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.externalSite.id = :siteId " +
            "AND p.imagesWithoutAlt > 0")
    List<ExternalPage> findPagesWithMissingAltText(@Param("siteId") UUID siteId);

    /**
     * Count pages for a site.
     */
    @Query("SELECT COUNT(p) FROM ExternalPage p WHERE p.externalSite.id = :siteId")
    long countByExternalSiteId(@Param("siteId") UUID siteId);

    /**
     * Count pages for an audit.
     */
    @Query("SELECT COUNT(p) FROM ExternalPage p WHERE p.audit.id = :auditId")
    long countByAuditId(@Param("auditId") UUID auditId);

    /**
     * Count pages with issues for a site.
     */
    @Query("SELECT COUNT(p) FROM ExternalPage p WHERE p.externalSite.id = :siteId " +
            "AND p.issueCount > 0")
    long countPagesWithIssues(@Param("siteId") UUID siteId);

    /**
     * Get average response time for a site.
     */
    @Query("SELECT AVG(p.responseTimeMs) FROM ExternalPage p WHERE p.externalSite.id = :siteId")
    Double getAverageResponseTime(@Param("siteId") UUID siteId);

    /**
     * Get total word count for a site.
     */
    @Query("SELECT SUM(p.wordCount) FROM ExternalPage p WHERE p.externalSite.id = :siteId")
    Long getTotalWordCount(@Param("siteId") UUID siteId);

    /**
     * Delete pages for a site.
     */
    @Modifying
    @Query("DELETE FROM ExternalPage p WHERE p.externalSite.id = :siteId")
    void deleteByExternalSiteId(@Param("siteId") UUID siteId);

    /**
     * Delete pages for an audit.
     */
    @Modifying
    @Query("DELETE FROM ExternalPage p WHERE p.audit.id = :auditId")
    void deleteByAuditId(@Param("auditId") UUID auditId);

    /**
     * Find pages by status code range.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.externalSite.id = :siteId " +
            "AND p.statusCode >= :minStatus AND p.statusCode < :maxStatus")
    List<ExternalPage> findByStatusCodeRange(
            @Param("siteId") UUID siteId,
            @Param("minStatus") Integer minStatus,
            @Param("maxStatus") Integer maxStatus);

    /**
     * Search pages by URL pattern.
     */
    @Query("SELECT p FROM ExternalPage p WHERE p.externalSite.id = :siteId " +
            "AND LOWER(p.url) LIKE LOWER(CONCAT('%', :pattern, '%'))")
    Page<ExternalPage> searchByUrlPattern(
            @Param("siteId") UUID siteId,
            @Param("pattern") String pattern,
            Pageable pageable);
}
