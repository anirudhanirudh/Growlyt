package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalIndexStatus;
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
 * Repository for ExternalIndexStatus entity operations.
 */
@Repository
public interface ExternalIndexStatusRepository extends JpaRepository<ExternalIndexStatus, UUID> {

    /**
     * Find index status for a site.
     */
    Page<ExternalIndexStatus> findByExternalSiteId(UUID externalSiteId, Pageable pageable);

    /**
     * Find index status by site and URL.
     */
    Optional<ExternalIndexStatus> findByExternalSiteIdAndPageUrl(UUID externalSiteId, String pageUrl);

    /**
     * Find all index statuses for a site.
     */
    List<ExternalIndexStatus> findByExternalSiteId(UUID externalSiteId);

    /**
     * Find indexed pages.
     */
    @Query("SELECT i FROM ExternalIndexStatus i WHERE i.externalSiteId = :siteId " +
            "AND i.coverageState LIKE '%indexed%'")
    List<ExternalIndexStatus> findIndexedPages(@Param("siteId") UUID externalSiteId);

    /**
     * Find non-indexed pages.
     */
    @Query("SELECT i FROM ExternalIndexStatus i WHERE i.externalSiteId = :siteId " +
            "AND (i.coverageState IS NULL OR i.coverageState NOT LIKE '%indexed%')")
    List<ExternalIndexStatus> findNonIndexedPages(@Param("siteId") UUID externalSiteId);

    /**
     * Find blocked pages.
     */
    @Query("SELECT i FROM ExternalIndexStatus i WHERE i.externalSiteId = :siteId " +
            "AND i.indexingState LIKE '%BLOCKED%'")
    List<ExternalIndexStatus> findBlockedPages(@Param("siteId") UUID externalSiteId);

    /**
     * Find pages needing recheck.
     */
    @Query("SELECT i FROM ExternalIndexStatus i WHERE i.externalSiteId = :siteId " +
            "AND (i.lastCheckedAt IS NULL OR i.lastCheckedAt < :threshold)")
    List<ExternalIndexStatus> findPagesNeedingCheck(
            @Param("siteId") UUID externalSiteId,
            @Param("threshold") Instant threshold);

    /**
     * Find pages with pending indexing requests.
     */
    @Query("SELECT i FROM ExternalIndexStatus i WHERE i.externalSiteId = :siteId " +
            "AND i.indexingRequestedAt IS NOT NULL")
    List<ExternalIndexStatus> findPagesWithIndexingRequests(@Param("siteId") UUID externalSiteId);

    /**
     * Count indexed pages for a site.
     */
    @Query("SELECT COUNT(i) FROM ExternalIndexStatus i WHERE i.externalSiteId = :siteId " +
            "AND i.coverageState LIKE '%indexed%'")
    long countIndexedPages(@Param("siteId") UUID externalSiteId);

    /**
     * Count total pages for a site.
     */
    long countByExternalSiteId(UUID externalSiteId);

    /**
     * Delete index status by site.
     */
    void deleteByExternalSiteId(UUID externalSiteId);
}
