package com.growlyt.module.website.repository;

import com.growlyt.module.website.entity.PublishHistory;
import com.growlyt.module.website.entity.PublishStatus;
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
 * Repository for PublishHistory entity operations.
 */
@Repository
public interface PublishHistoryRepository extends JpaRepository<PublishHistory, UUID> {

    /**
     * Find publish history for a website.
     */
    Page<PublishHistory> findByWebsite_IdOrderByCreatedAtDesc(UUID websiteId, Pageable pageable);

    /**
     * Find recent publish history for a website.
     */
    List<PublishHistory> findTop10ByWebsite_IdOrderByCreatedAtDesc(UUID websiteId);

    /**
     * Find publish record by ID and website ID.
     */
    Optional<PublishHistory> findByIdAndWebsite_Id(UUID id, UUID websiteId);

    /**
     * Find the latest completed publish for a website.
     */
    @Query("SELECT ph FROM PublishHistory ph WHERE ph.website.id = :websiteId " +
           "AND ph.status = com.growlyt.module.website.entity.PublishStatus.COMPLETED ORDER BY ph.completedAt DESC LIMIT 1")
    Optional<PublishHistory> findLatestCompletedByWebsiteId(@Param("websiteId") UUID websiteId);

    /**
     * Find in-progress publish for a website.
     */
    @Query("SELECT ph FROM PublishHistory ph WHERE ph.website.id = :websiteId " +
           "AND ph.status IN (com.growlyt.module.website.entity.PublishStatus.PENDING, com.growlyt.module.website.entity.PublishStatus.IN_PROGRESS) ORDER BY ph.createdAt DESC LIMIT 1")
    Optional<PublishHistory> findInProgressByWebsiteId(@Param("websiteId") UUID websiteId);

    /**
     * Find publish history by status.
     */
    List<PublishHistory> findByWebsite_IdAndStatusOrderByCreatedAtDesc(UUID websiteId, PublishStatus status);

    /**
     * Count successful publishes for a website.
     */
    long countByWebsite_IdAndStatus(UUID websiteId, PublishStatus status);

    /**
     * Get the max version number for a website.
     */
    @Query("SELECT COALESCE(MAX(ph.version), 0) FROM PublishHistory ph WHERE ph.website.id = :websiteId")
    int getMaxVersion(@Param("websiteId") UUID websiteId);

    /**
     * Find stale in-progress publishes (for cleanup).
     */
    @Query("SELECT ph FROM PublishHistory ph WHERE ph.status = com.growlyt.module.website.entity.PublishStatus.IN_PROGRESS " +
           "AND ph.startedAt < :cutoff")
    List<PublishHistory> findStalePublishes(@Param("cutoff") Instant cutoff);

    /**
     * Find publish by website and version.
     */
    Optional<PublishHistory> findByWebsite_IdAndVersion(UUID websiteId, Integer version);
}
