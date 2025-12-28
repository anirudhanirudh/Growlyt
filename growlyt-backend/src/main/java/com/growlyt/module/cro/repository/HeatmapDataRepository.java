package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.DeviceType;
import com.growlyt.module.cro.entity.HeatmapData;
import com.growlyt.module.cro.entity.HeatmapType;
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
 * Repository for HeatmapData entities.
 */
@Repository
public interface HeatmapDataRepository extends JpaRepository<HeatmapData, UUID> {

    List<HeatmapData> findByWebsiteIdAndPageUrlHash(UUID websiteId, String pageUrlHash);

    List<HeatmapData> findByWebsiteIdAndPageUrlHashAndHeatmapType(
            UUID websiteId, String pageUrlHash, HeatmapType heatmapType);

    List<HeatmapData> findByWebsiteIdAndPageUrlHashAndHeatmapTypeAndDeviceType(
            UUID websiteId, String pageUrlHash, HeatmapType heatmapType, DeviceType deviceType);

    @Query("SELECT h FROM HeatmapData h WHERE h.websiteId = :websiteId AND h.pageUrlHash = :pageUrlHash " +
           "AND h.heatmapType = :type AND h.deviceType = :device " +
           "AND h.dateBucket BETWEEN :startDate AND :endDate ORDER BY h.dateBucket DESC")
    List<HeatmapData> findByWebsiteAndPageAndTypeAndDeviceAndDateRange(
            @Param("websiteId") UUID websiteId,
            @Param("pageUrlHash") String pageUrlHash,
            @Param("type") HeatmapType type,
            @Param("device") DeviceType device,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    Optional<HeatmapData> findByWebsiteIdAndPageUrlHashAndHeatmapTypeAndDeviceTypeAndDateBucket(
            UUID websiteId, String pageUrlHash, HeatmapType heatmapType, DeviceType deviceType, LocalDate dateBucket);

    @Query("SELECT DISTINCT h.pageUrl FROM HeatmapData h WHERE h.websiteId = :websiteId ORDER BY h.pageUrl")
    List<String> findDistinctPageUrlsByWebsite(@Param("websiteId") UUID websiteId);

    @Query("SELECT SUM(h.totalSessions) FROM HeatmapData h WHERE h.websiteId = :websiteId " +
           "AND h.pageUrlHash = :pageUrlHash AND h.dateBucket BETWEEN :startDate AND :endDate")
    Long sumSessionsByPageAndDateRange(@Param("websiteId") UUID websiteId,
                                       @Param("pageUrlHash") String pageUrlHash,
                                       @Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate);

    void deleteByDateBucketBefore(LocalDate date);
}
