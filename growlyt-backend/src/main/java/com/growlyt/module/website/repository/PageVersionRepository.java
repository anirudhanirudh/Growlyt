package com.growlyt.module.website.repository;

import com.growlyt.module.website.entity.PageVersion;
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
 * Repository for PageVersion entity operations.
 */
@Repository
public interface PageVersionRepository extends JpaRepository<PageVersion, UUID> {

    /**
     * Find all versions for a page ordered by version descending.
     */
    List<PageVersion> findByPage_IdOrderByVersionDesc(UUID pageId);

    /**
     * Find versions for a page with pagination.
     */
    Page<PageVersion> findByPage_Id(UUID pageId, Pageable pageable);

    /**
     * Find a specific version by page and version number.
     */
    Optional<PageVersion> findByPage_IdAndVersion(UUID pageId, Integer version);

    /**
     * Find the latest version for a page.
     */
    @Query("SELECT pv FROM PageVersion pv WHERE pv.page.id = :pageId " +
           "ORDER BY pv.version DESC LIMIT 1")
    Optional<PageVersion> findLatestByPageId(@Param("pageId") UUID pageId);

    /**
     * Find the latest published snapshot for a page.
     */
    @Query("SELECT pv FROM PageVersion pv WHERE pv.page.id = :pageId " +
           "AND pv.isPublishedSnapshot = true ORDER BY pv.version DESC LIMIT 1")
    Optional<PageVersion> findLatestPublishedByPageId(@Param("pageId") UUID pageId);

    /**
     * Find published snapshots for a page.
     */
    List<PageVersion> findByPage_IdAndIsPublishedSnapshotTrueOrderByVersionDesc(UUID pageId);

    /**
     * Get the max version number for a page.
     */
    @Query("SELECT COALESCE(MAX(pv.version), 0) FROM PageVersion pv WHERE pv.page.id = :pageId")
    int getMaxVersion(@Param("pageId") UUID pageId);

    /**
     * Count versions for a page.
     */
    long countByPage_Id(UUID pageId);

    /**
     * Delete old versions keeping only the most recent N versions.
     */
    @Query("DELETE FROM PageVersion pv WHERE pv.page.id = :pageId " +
           "AND pv.version NOT IN " +
           "(SELECT pv2.version FROM PageVersion pv2 WHERE pv2.page.id = :pageId " +
           "ORDER BY pv2.version DESC LIMIT :keepCount)")
    void deleteOldVersions(@Param("pageId") UUID pageId, @Param("keepCount") int keepCount);
}
