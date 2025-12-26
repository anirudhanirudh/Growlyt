package com.growlyt.module.seo.repository;

import com.growlyt.module.seo.entity.CoreWebVitals;
import com.growlyt.module.seo.entity.DeviceType;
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
public interface CoreWebVitalsRepository extends JpaRepository<CoreWebVitals, UUID> {

    Page<CoreWebVitals> findByWebsiteIdOrderByMeasuredAtDesc(UUID websiteId, Pageable pageable);

    Optional<CoreWebVitals> findFirstByWebsiteIdAndDeviceTypeOrderByMeasuredAtDesc(UUID websiteId, DeviceType deviceType);

    Optional<CoreWebVitals> findFirstByWebsiteIdAndUrlAndDeviceTypeOrderByMeasuredAtDesc(
            UUID websiteId, String url, DeviceType deviceType);

    @Query("SELECT c FROM CoreWebVitals c WHERE c.website.id = :websiteId AND c.deviceType = :deviceType " +
           "AND c.measuredAt >= :since ORDER BY c.measuredAt DESC")
    List<CoreWebVitals> findHistoryByDeviceType(
            @Param("websiteId") UUID websiteId,
            @Param("deviceType") DeviceType deviceType,
            @Param("since") Instant since);

    @Query("SELECT c FROM CoreWebVitals c WHERE c.website.id = :websiteId AND c.url = :url " +
           "AND c.measuredAt >= :since ORDER BY c.measuredAt DESC")
    List<CoreWebVitals> findPageHistory(
            @Param("websiteId") UUID websiteId,
            @Param("url") String url,
            @Param("since") Instant since);

    @Query("SELECT AVG(c.lcpValue), AVG(c.fidValue), AVG(c.clsValue), AVG(c.inpValue), AVG(c.ttfbValue) " +
           "FROM CoreWebVitals c WHERE c.website.id = :websiteId AND c.deviceType = :deviceType " +
           "AND c.measuredAt >= :since")
    List<Object[]> getAverageVitals(
            @Param("websiteId") UUID websiteId,
            @Param("deviceType") DeviceType deviceType,
            @Param("since") Instant since);

    @Query("SELECT c FROM CoreWebVitals c WHERE c.website.id = :websiteId AND c.measuredAt = " +
           "(SELECT MAX(c2.measuredAt) FROM CoreWebVitals c2 WHERE c2.website.id = :websiteId)")
    List<CoreWebVitals> findLatestMeasurements(@Param("websiteId") UUID websiteId);

    long countByWebsiteId(UUID websiteId);
}
