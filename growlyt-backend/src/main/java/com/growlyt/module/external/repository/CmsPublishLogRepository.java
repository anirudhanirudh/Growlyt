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
    @Query("SELECT p FROM CmsPublishLog p WHERE p.organization.id = :orgId")
    Page<CmsPublishLog> findByOrganizationId(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find publish logs by external site.
     */
    @Query("SELECT p FROM CmsPublishLog p WHERE p.externalSite.id = :siteId")
    Page<CmsPublishLog> findByExternalSiteId(@Param("siteId") UUID externalSiteId, Pageable pageable);

    /**
     * Find all publish logs by external site (no pagination).
     */
    @Query("SELECT p FROM CmsPublishLog p WHERE p.externalSite.id = :siteId")
    List<CmsPublishLog> findByExternalSiteId(@Param("siteId") UUID externalSiteId);

    /**
     * Find publish logs by organization and external site.
     */
    @Query("SELECT p FROM CmsPublishLog p WHERE p.organization.id = :orgId AND p.externalSite.id = :siteId")
    Page<CmsPublishLog> findByOrganizationIdAndExternalSiteId(@Param("orgId") UUID organizationId, @Param("siteId") UUID siteId, Pageable pageable);

    /**
     * Find publish log by ID and organization.
     */
    @Query("SELECT p FROM CmsPublishLog p WHERE p.id = :id AND p.organization.id = :orgId")
    Optional<CmsPublishLog> findByIdAndOrganizationId(@Param("id") UUID id, @Param("orgId") UUID organizationId);

    /**
     * Find publish log by organization ID and ID.
     */
    default Optional<CmsPublishLog> findByOrganizationIdAndId(UUID organizationId, UUID id) {
        return findByIdAndOrganizationId(id, organizationId);
    }

    /**
     * Find publish logs by source article.
     */
    @Query("SELECT p FROM CmsPublishLog p WHERE p.sourceArticle.id = :articleId")
    List<CmsPublishLog> findBySourceArticleId(@Param("articleId") UUID articleId);

    /**
     * Find the latest successful publish log by source article and external site.
     * Returns the most recent successful publish to check for updates.
     */
    Optional<CmsPublishLog> findFirstBySourceArticle_IdAndExternalSite_IdAndStatusInOrderByCreatedAtDesc(
            UUID articleId, UUID siteId, List<String> statuses);

    /**
     * Find publish logs by external post ID and site.
     */
    @Query("SELECT p FROM CmsPublishLog p WHERE p.externalPostId = :externalPostId AND p.externalSite.id = :siteId")
    Optional<CmsPublishLog> findByExternalPostIdAndExternalSiteId(@Param("externalPostId") String externalPostId, @Param("siteId") UUID siteId);

    /**
     * Find publish logs by status.
     */
    @Query("SELECT p FROM CmsPublishLog p WHERE p.organization.id = :orgId AND p.status = :status")
    List<CmsPublishLog> findByOrganizationIdAndStatus(@Param("orgId") UUID organizationId, @Param("status") String status);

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
    @Query("SELECT COUNT(p) FROM CmsPublishLog p WHERE p.organization.id = :orgId AND p.status = :status")
    long countByOrganizationIdAndStatus(@Param("orgId") UUID organizationId, @Param("status") String status);

    /**
     * Count total publishes for an organization.
     */
    @Query("SELECT COUNT(p) FROM CmsPublishLog p WHERE p.organization.id = :orgId")
    long countByOrganizationId(@Param("orgId") UUID organizationId);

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
