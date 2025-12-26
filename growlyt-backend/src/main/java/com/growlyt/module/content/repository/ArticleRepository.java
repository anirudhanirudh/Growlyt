package com.growlyt.module.content.repository;

import com.growlyt.module.content.entity.Article;
import com.growlyt.module.content.entity.ContentStatus;
import com.growlyt.module.content.entity.ContentType;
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

@Repository
public interface ArticleRepository extends JpaRepository<Article, UUID> {

    // Find by organization
    Page<Article> findByOrganizationIdOrderByUpdatedAtDesc(UUID organizationId, Pageable pageable);

    List<Article> findByOrganizationId(UUID organizationId);

    // Find by website
    Page<Article> findByWebsiteIdOrderByUpdatedAtDesc(UUID websiteId, Pageable pageable);

    List<Article> findByWebsiteIdOrderByPublishedAtDesc(UUID websiteId);

    // Find by status
    Page<Article> findByOrganizationIdAndStatusOrderByUpdatedAtDesc(UUID organizationId, ContentStatus status, Pageable pageable);

    List<Article> findByOrganizationIdAndStatus(UUID organizationId, ContentStatus status);

    // Find by content type
    Page<Article> findByOrganizationIdAndContentTypeOrderByUpdatedAtDesc(UUID organizationId, ContentType contentType, Pageable pageable);

    // Find by cluster
    List<Article> findByClusterIdOrderByPublishedAtDesc(UUID clusterId);

    Page<Article> findByClusterId(UUID clusterId, Pageable pageable);

    // Find by ID and org
    Optional<Article> findByIdAndOrganizationId(UUID id, UUID organizationId);

    // Find by slug
    Optional<Article> findByWebsiteIdAndSlug(UUID websiteId, String slug);

    boolean existsByWebsiteIdAndSlug(UUID websiteId, String slug);

    // Find by keyword
    Optional<Article> findByTargetKeywordId(UUID keywordId);

    // Find published articles
    @Query("SELECT a FROM Article a WHERE a.organization.id = :orgId " +
           "AND a.status = 'PUBLISHED' ORDER BY a.publishedAt DESC")
    Page<Article> findPublishedArticles(@Param("orgId") UUID organizationId, Pageable pageable);

    // Find scheduled articles
    @Query("SELECT a FROM Article a WHERE a.organization.id = :orgId " +
           "AND a.status = 'SCHEDULED' AND a.scheduledAt <= :before " +
           "ORDER BY a.scheduledAt ASC")
    List<Article> findArticlesDueForPublishing(@Param("orgId") UUID organizationId, @Param("before") Instant before);

    // Search
    @Query("SELECT a FROM Article a WHERE a.organization.id = :orgId " +
           "AND (LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(a.content) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Article> searchArticles(@Param("orgId") UUID organizationId, @Param("search") String search, Pageable pageable);

    // Count
    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndStatus(UUID organizationId, ContentStatus status);

    long countByWebsiteId(UUID websiteId);

    // Recent articles
    @Query("SELECT a FROM Article a WHERE a.organization.id = :orgId ORDER BY a.updatedAt DESC")
    List<Article> findRecentArticles(@Param("orgId") UUID organizationId, Pageable pageable);

    // Top performing articles
    @Query("SELECT a FROM Article a WHERE a.organization.id = :orgId " +
           "AND a.status = 'PUBLISHED' ORDER BY a.totalViews DESC")
    List<Article> findTopPerformingArticles(@Param("orgId") UUID organizationId, Pageable pageable);

    // Articles needing refresh (old with traffic)
    @Query("SELECT a FROM Article a WHERE a.organization.id = :orgId " +
           "AND a.status = 'PUBLISHED' " +
           "AND a.publishedAt < :olderThan " +
           "ORDER BY a.totalViews DESC")
    List<Article> findArticlesNeedingRefresh(@Param("orgId") UUID organizationId, @Param("olderThan") Instant olderThan);

    // Advanced filter
    @Query("SELECT a FROM Article a WHERE a.organization.id = :orgId " +
           "AND (:websiteId IS NULL OR a.website.id = :websiteId) " +
           "AND (:status IS NULL OR a.status = :status) " +
           "AND (:contentType IS NULL OR a.contentType = :contentType) " +
           "AND (:clusterId IS NULL OR a.cluster.id = :clusterId) " +
           "ORDER BY a.updatedAt DESC")
    Page<Article> findWithFilters(
            @Param("orgId") UUID organizationId,
            @Param("websiteId") UUID websiteId,
            @Param("status") ContentStatus status,
            @Param("contentType") ContentType contentType,
            @Param("clusterId") UUID clusterId,
            Pageable pageable);

    // Stats
    @Query("SELECT AVG(a.seoScore) FROM Article a WHERE a.organization.id = :orgId AND a.seoScore IS NOT NULL")
    Double getAverageSeoScore(@Param("orgId") UUID organizationId);

    @Query("SELECT SUM(a.totalViews) FROM Article a WHERE a.organization.id = :orgId")
    Long getTotalViews(@Param("orgId") UUID organizationId);
}
