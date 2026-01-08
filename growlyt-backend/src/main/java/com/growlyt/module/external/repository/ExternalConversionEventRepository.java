package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalConversionEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for External Conversion Events (BE-352).
 */
@Repository
public interface ExternalConversionEventRepository extends JpaRepository<ExternalConversionEvent, UUID> {

    List<ExternalConversionEvent> findByExternalSiteId(UUID externalSiteId);

    Page<ExternalConversionEvent> findByExternalSiteId(UUID externalSiteId, Pageable pageable);

    List<ExternalConversionEvent> findByExternalSiteIdAndEventType(UUID externalSiteId, String eventType);

    @Query("SELECT e FROM ExternalConversionEvent e WHERE e.externalSiteId = :siteId " +
            "AND e.createdAt BETWEEN :startDate AND :endDate ORDER BY e.createdAt DESC")
    List<ExternalConversionEvent> findByExternalSiteIdAndDateRange(
            @Param("siteId") UUID externalSiteId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    @Query("SELECT COUNT(e) FROM ExternalConversionEvent e WHERE e.externalSiteId = :siteId " +
            "AND e.createdAt BETWEEN :startDate AND :endDate")
    long countByExternalSiteIdAndDateRange(
            @Param("siteId") UUID externalSiteId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    @Query("SELECT SUM(e.conversionValue) FROM ExternalConversionEvent e WHERE e.externalSiteId = :siteId " +
            "AND e.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal sumConversionValueByExternalSiteIdAndDateRange(
            @Param("siteId") UUID externalSiteId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    @Query("SELECT e.eventType, COUNT(e) FROM ExternalConversionEvent e WHERE e.externalSiteId = :siteId " +
            "GROUP BY e.eventType")
    List<Object[]> countByExternalSiteIdGroupByEventType(@Param("siteId") UUID externalSiteId);

    long countByExternalSiteId(UUID externalSiteId);
}
