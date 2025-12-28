package com.growlyt.module.distribution.repository;

import com.growlyt.module.distribution.entity.SocialPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SocialPost entity.
 */
@Repository
public interface SocialPostRepository extends JpaRepository<SocialPost, UUID>, JpaSpecificationExecutor<SocialPost> {

    Page<SocialPost> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<SocialPost> findByOrganizationIdAndId(UUID organizationId, UUID id);

    List<SocialPost> findBySocialAccountId(UUID socialAccountId);

    Page<SocialPost> findByOrganizationIdAndStatus(UUID organizationId, String status, Pageable pageable);

    Page<SocialPost> findByOrganizationIdAndPlatform(UUID organizationId, String platform, Pageable pageable);

    @Query("SELECT sp FROM SocialPost sp WHERE sp.status = 'scheduled' AND sp.scheduledAt <= :now ORDER BY sp.scheduledAt ASC")
    List<SocialPost> findPostsDueForPublishing(@Param("now") Instant now);

    @Query("SELECT sp FROM SocialPost sp WHERE sp.status = 'failed' AND sp.retryCount < 3 ORDER BY sp.updatedAt ASC")
    List<SocialPost> findPostsForRetry();

    @Query("SELECT sp FROM SocialPost sp WHERE sp.organizationId = :orgId AND sp.scheduledAt BETWEEN :start AND :end ORDER BY sp.scheduledAt ASC")
    List<SocialPost> findScheduledPostsInRange(
            @Param("orgId") UUID organizationId,
            @Param("start") Instant start,
            @Param("end") Instant end);

    @Query("SELECT sp FROM SocialPost sp WHERE sp.organizationId = :orgId AND sp.status = 'published' ORDER BY sp.publishedAt DESC")
    List<SocialPost> findRecentPublishedPosts(@Param("orgId") UUID organizationId, Pageable pageable);

    @Query("SELECT COUNT(sp) FROM SocialPost sp WHERE sp.organizationId = :orgId AND sp.status = 'published' AND sp.publishedAt >= :since")
    long countPublishedSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT sp.platform, COUNT(sp) FROM SocialPost sp WHERE sp.organizationId = :orgId AND sp.status = 'published' AND sp.publishedAt >= :since GROUP BY sp.platform")
    List<Object[]> countPublishedByPlatformSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    List<SocialPost> findBySourceArticleId(UUID articleId);

    @Query("SELECT sp FROM SocialPost sp WHERE sp.organizationId = :orgId AND sp.status = 'scheduled' ORDER BY sp.scheduledAt ASC")
    List<SocialPost> findUpcomingPosts(@Param("orgId") UUID organizationId, Pageable pageable);

    void deleteByOrganizationIdAndId(UUID organizationId, UUID id);
}
