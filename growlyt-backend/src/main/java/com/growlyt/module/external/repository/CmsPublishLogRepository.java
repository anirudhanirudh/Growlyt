package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.CmsPublishLog;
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
 * Repository for CmsPublishLog entity operations.
 */
@Repository
public interface CmsPublishLogRepository extends JpaRepository<CmsPublishLog, UUID> {

    /**
     * Find all publish logs for an organization.
     */
    Page<CmsPublishLog> findByOrganizationId(UUID organizationId, Pageable pageable);

    /**
     * Find publish logs by external site.
     */
    Page<CmsPublishLog> findByExternalSiteId(UUID externalSiteId, Pageable pageable);

    /**
     * Find publish logs by organization and external site.
     */
    Page<CmsPublishLog> findByOrganizationIdAndExternalSiteId(UUID organizationId, UUID siteId, Pageable pageable);

    /**
     * Find publish log by ID and organization.
     */
    Optional<CmsPublishLog> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Find publish logs by source article.
     */
    List<CmsPublishLog> findBySourceArticleId(UUID articleId);

    /**
     * Find publish log by source article and external site.
     */
    Optional<CmsPublishLog> findBySourceArticleIdAndExternalSiteId(UUID articleId, UUID siteId);

    /**
     * Find publish logs by external post ID and site.
     */
    Optional<CmsPublishLog> findByExternalPostIdAndExternalSiteId(String externalPostId, UUID siteId);

    /**
     * Find publish logs by status.
     */
    List<CmsPublishLog> findByOrganizationIdAndStatus(UUID organizationId, String status);

    /**
     * Find scheduled publish logs.
     */
    @Query("SELECT p FROM CmsPublishLog p WHERE p.status = 'PENDING' AND p.scheduledAt IS NOT NULL AND p.scheduledAt <= :now")
    List<CmsPublishLog> findScheduledReady(@Param("now") Instant now);

    /**
     * Find pending publish logs for an organization.
     */
    @Query("SELECT p FROM CmsPublishLog p WHERE p.organization.id = :orgId AND p.status IN ('PENDING', 'PUBLISHING')")
    List<CmsPublishLog> findPendingByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find recent publish logs for an article.
     */
    @Query("SELECT p FROM CmsPublishLog p WHERE p.sourceArticle.id = :articleId ORDER BY p.createdAt DESC")
    List<CmsPublishLog> findRecentByArticle(@Param("articleId") UUID articleId, Pageable pageable);

    /**
     * Count publish logs by status for an organization.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, String status);

    /**
     * Count total publishes for an organization.
     */
    long countByOrganizationId(UUID organizationId);

    /**
     * Count successful publishes for an organization.
     */
    @Query("SELECT COUNT(p) FROM CmsPublishLog p WHERE p.organization.id = :orgId AND p.status = 'PUBLISHED'")
    long countSuccessfulByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find latest publish for each article.
     */
    @Query("SELECT p FROM CmsPublishLog p WHERE p.organization.id = :orgId " +
            "AND p.createdAt = (SELECT MAX(p2.createdAt) FROM CmsPublishLog p2 " +
            "WHERE p2.sourceArticle = p.sourceArticle AND p2.externalSite = p.externalSite)")
    List<CmsPublishLog> findLatestPublishPerArticle(@Param("orgId") UUID organizationId);
}
