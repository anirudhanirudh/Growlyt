package com.growlyt.module.seo.repository;

import com.growlyt.module.seo.entity.GscPerformanceData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface GscPerformanceDataRepository extends JpaRepository<GscPerformanceData, UUID> {

    @Query("SELECT g FROM GscPerformanceData g WHERE g.website.id = :websiteId " +
           "AND g.date BETWEEN :startDate AND :endDate AND g.query IS NULL AND g.page IS NULL " +
           "ORDER BY g.date DESC")
    List<GscPerformanceData> findOverallPerformance(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT g FROM GscPerformanceData g WHERE g.website.id = :websiteId " +
           "AND g.date BETWEEN :startDate AND :endDate AND g.query IS NOT NULL " +
           "ORDER BY g.clicks DESC")
    Page<GscPerformanceData> findTopQueries(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);

    @Query("SELECT g FROM GscPerformanceData g WHERE g.website.id = :websiteId " +
           "AND g.date BETWEEN :startDate AND :endDate AND g.page IS NOT NULL " +
           "ORDER BY g.clicks DESC")
    Page<GscPerformanceData> findTopPages(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);

    @Query("SELECT g.country, SUM(g.clicks), SUM(g.impressions) FROM GscPerformanceData g " +
           "WHERE g.website.id = :websiteId AND g.date BETWEEN :startDate AND :endDate " +
           "AND g.country IS NOT NULL GROUP BY g.country ORDER BY SUM(g.clicks) DESC")
    List<Object[]> getPerformanceByCountry(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);

    @Query("SELECT g.device, SUM(g.clicks), SUM(g.impressions) FROM GscPerformanceData g " +
           "WHERE g.website.id = :websiteId AND g.date BETWEEN :startDate AND :endDate " +
           "AND g.device IS NOT NULL GROUP BY g.device")
    List<Object[]> getPerformanceByDevice(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(g.clicks), SUM(g.impressions), AVG(g.ctr), AVG(g.position) FROM GscPerformanceData g " +
           "WHERE g.website.id = :websiteId AND g.date BETWEEN :startDate AND :endDate")
    List<Object[]> getAggregatedMetrics(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT g.date, SUM(g.clicks), SUM(g.impressions), AVG(g.position) FROM GscPerformanceData g " +
           "WHERE g.website.id = :websiteId AND g.date BETWEEN :startDate AND :endDate " +
           "GROUP BY g.date ORDER BY g.date")
    List<Object[]> getDailyTrend(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT g FROM GscPerformanceData g WHERE g.website.id = :websiteId AND g.query = :query " +
           "AND g.date BETWEEN :startDate AND :endDate ORDER BY g.date")
    List<GscPerformanceData> getQueryPerformance(
            @Param("websiteId") UUID websiteId,
            @Param("query") String query,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Modifying
    @Query("DELETE FROM GscPerformanceData g WHERE g.website.id = :websiteId AND g.date < :beforeDate")
    int deleteOldData(@Param("websiteId") UUID websiteId, @Param("beforeDate") LocalDate beforeDate);
}
