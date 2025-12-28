package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.DeviceType;
import com.growlyt.module.cro.entity.HeatmapEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repository for HeatmapEvent entities.
 */
@Repository
public interface HeatmapEventRepository extends JpaRepository<HeatmapEvent, UUID> {

    List<HeatmapEvent> findByWebsiteIdAndPageUrlHash(UUID websiteId, String pageUrlHash);

    @Query("SELECT h FROM HeatmapEvent h WHERE h.websiteId = :websiteId AND h.pageUrlHash = :pageUrlHash " +
           "AND h.createdAt >= :since")
    List<HeatmapEvent> findByWebsiteAndPageSince(@Param("websiteId") UUID websiteId,
                                                  @Param("pageUrlHash") String pageUrlHash,
                                                  @Param("since") Instant since);

    @Query("SELECT h.deviceType, h.eventType, COUNT(h), h.xPosition, h.yPosition " +
           "FROM HeatmapEvent h WHERE h.websiteId = :websiteId AND h.pageUrlHash = :pageUrlHash " +
           "AND h.createdAt >= :since GROUP BY h.deviceType, h.eventType, h.xPosition, h.yPosition")
    List<Object[]> aggregateEventsByPage(@Param("websiteId") UUID websiteId,
                                         @Param("pageUrlHash") String pageUrlHash,
                                         @Param("since") Instant since);

    @Modifying
    @Query("DELETE FROM HeatmapEvent h WHERE h.createdAt < :before")
    void deleteOldEvents(@Param("before") Instant before);
}
