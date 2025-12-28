package com.growlyt.module.localseo.repository;

import com.growlyt.module.localseo.entity.GbpPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for GBP Post operations.
 */
@Repository
public interface GbpPostRepository extends JpaRepository<GbpPost, UUID> {

    Page<GbpPost> findByGbpProfileIdOrderByCreatedAtDesc(UUID gbpProfileId, Pageable pageable);

    List<GbpPost> findByGbpProfileIdAndStatusOrderByCreatedAtDesc(UUID gbpProfileId, String status);

    @Query("SELECT p FROM GbpPost p WHERE p.gbpProfileId = :profileId AND p.postType = :type ORDER BY p.createdAt DESC")
    List<GbpPost> findByGbpProfileIdAndPostType(
            @Param("profileId") UUID gbpProfileId,
            @Param("type") String postType);

    @Query("SELECT p FROM GbpPost p WHERE p.status = 'scheduled' AND p.scheduledAt <= :now")
    List<GbpPost> findScheduledPostsDue(@Param("now") Instant now);

    @Query("SELECT p FROM GbpPost p WHERE p.status = 'published' AND p.expiresAt IS NOT NULL AND p.expiresAt <= :now")
    List<GbpPost> findExpiredPosts(@Param("now") Instant now);

    @Query("SELECT COUNT(p) FROM GbpPost p WHERE p.gbpProfileId = :profileId AND p.status = 'published'")
    long countPublishedPosts(@Param("profileId") UUID gbpProfileId);

    @Query("SELECT SUM(p.views) FROM GbpPost p WHERE p.gbpProfileId = :profileId AND p.status = 'published'")
    Long getTotalViews(@Param("profileId") UUID gbpProfileId);

    @Query("SELECT SUM(p.clicks) FROM GbpPost p WHERE p.gbpProfileId = :profileId AND p.status = 'published'")
    Long getTotalClicks(@Param("profileId") UUID gbpProfileId);
}
