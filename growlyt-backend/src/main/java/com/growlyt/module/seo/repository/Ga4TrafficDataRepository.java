package com.growlyt.module.seo.repository;

import com.growlyt.module.seo.entity.Ga4TrafficData;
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
public interface Ga4TrafficDataRepository extends JpaRepository<Ga4TrafficData, UUID> {

    @Query("SELECT g FROM Ga4TrafficData g WHERE g.website.id = :websiteId " +
           "AND g.date BETWEEN :startDate AND :endDate ORDER BY g.date DESC")
    List<Ga4TrafficData> findByDateRange(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT g.date, SUM(g.sessions), SUM(g.users), SUM(g.pageviews) FROM Ga4TrafficData g " +
           "WHERE g.website.id = :websiteId AND g.date BETWEEN :startDate AND :endDate " +
           "GROUP BY g.date ORDER BY g.date")
    List<Object[]> getDailyTrend(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT g.source, g.medium, SUM(g.sessions), SUM(g.users) FROM Ga4TrafficData g " +
           "WHERE g.website.id = :websiteId AND g.date BETWEEN :startDate AND :endDate " +
           "GROUP BY g.source, g.medium ORDER BY SUM(g.sessions) DESC")
    Page<Object[]> getTrafficBySource(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);

    @Query("SELECT g.pagePath, SUM(g.pageviews), AVG(g.avgSessionDuration), AVG(g.bounceRate) " +
           "FROM Ga4TrafficData g WHERE g.website.id = :websiteId " +
           "AND g.date BETWEEN :startDate AND :endDate AND g.pagePath IS NOT NULL " +
           "GROUP BY g.pagePath ORDER BY SUM(g.pageviews) DESC")
    Page<Object[]> getTopPages(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);

    @Query("SELECT g.country, SUM(g.sessions), SUM(g.users) FROM Ga4TrafficData g " +
           "WHERE g.website.id = :websiteId AND g.date BETWEEN :startDate AND :endDate " +
           "AND g.country IS NOT NULL GROUP BY g.country ORDER BY SUM(g.sessions) DESC")
    List<Object[]> getTrafficByCountry(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);

    @Query("SELECT g.deviceCategory, SUM(g.sessions), SUM(g.users) FROM Ga4TrafficData g " +
           "WHERE g.website.id = :websiteId AND g.date BETWEEN :startDate AND :endDate " +
           "AND g.deviceCategory IS NOT NULL GROUP BY g.deviceCategory")
    List<Object[]> getTrafficByDevice(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(g.sessions), SUM(g.users), SUM(g.newUsers), SUM(g.pageviews), " +
           "AVG(g.avgSessionDuration), AVG(g.bounceRate), AVG(g.pagesPerSession) FROM Ga4TrafficData g " +
           "WHERE g.website.id = :websiteId AND g.date BETWEEN :startDate AND :endDate")
    List<Object[]> getAggregatedMetrics(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Modifying
    @Query("DELETE FROM Ga4TrafficData g WHERE g.website.id = :websiteId AND g.date < :beforeDate")
    int deleteOldData(@Param("websiteId") UUID websiteId, @Param("beforeDate") LocalDate beforeDate);
}
