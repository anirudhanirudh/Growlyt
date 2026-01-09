package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalSeoHealthHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ExternalSeoHealthHistory entity operations.
 */
@Repository
public interface ExternalSeoHealthHistoryRepository extends JpaRepository<ExternalSeoHealthHistory, UUID> {

    /**
     * Find health history for a site.
     */
    Page<ExternalSeoHealthHistory> findByExternalSiteIdOrderBySnapshotDateDesc(
            UUID externalSiteId, Pageable pageable);

    /**
     * Find health history for a site in a date range.
     */
    @Query("SELECT h FROM ExternalSeoHealthHistory h WHERE h.externalSiteId = :siteId " +
            "AND h.snapshotDate BETWEEN :startDate AND :endDate ORDER BY h.snapshotDate ASC")
    List<ExternalSeoHealthHistory> findByExternalSiteIdAndDateRange(
            @Param("siteId") UUID externalSiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Find latest health snapshot for a site.
     */
    Optional<ExternalSeoHealthHistory> findFirstByExternalSiteIdOrderBySnapshotDateDesc(UUID externalSiteId);

    /**
     * Find health snapshot by site and date.
     */
    Optional<ExternalSeoHealthHistory> findByExternalSiteIdAndSnapshotDate(
            UUID externalSiteId, LocalDate snapshotDate);

    /**
     * Get average scores for a site over time.
     */
    @Query("SELECT AVG(h.overallScore) FROM ExternalSeoHealthHistory h " +
            "WHERE h.externalSiteId = :siteId AND h.snapshotDate >= :since")
    Double getAverageOverallScore(@Param("siteId") UUID externalSiteId, @Param("since") LocalDate since);

    /**
     * Get score trend for a site.
     */
    @Query("SELECT h FROM ExternalSeoHealthHistory h WHERE h.externalSiteId = :siteId " +
            "ORDER BY h.snapshotDate DESC")
    List<ExternalSeoHealthHistory> findRecentHistory(@Param("siteId") UUID externalSiteId, Pageable pageable);

    /**
     * Check if snapshot exists for a site on a date.
     */
    boolean existsByExternalSiteIdAndSnapshotDate(UUID externalSiteId, LocalDate snapshotDate);

    /**
     * Count history entries for a site.
     */
    long countByExternalSiteId(UUID externalSiteId);

    /**
     * Delete old history entries.
     */
    @Query("DELETE FROM ExternalSeoHealthHistory h WHERE h.snapshotDate < :beforeDate")
    void deleteOldHistory(@Param("beforeDate") LocalDate beforeDate);
}
