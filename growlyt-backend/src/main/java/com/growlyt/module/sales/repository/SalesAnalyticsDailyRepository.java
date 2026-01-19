package com.growlyt.module.sales.repository;

import com.growlyt.module.sales.entity.SalesAnalyticsDaily;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SalesAnalyticsDaily entity.
 */
@Repository
public interface SalesAnalyticsDailyRepository extends JpaRepository<SalesAnalyticsDaily, UUID> {

    Optional<SalesAnalyticsDaily> findByOrganizationIdAndDate(UUID organizationId, LocalDate date);

    @Query("SELECT s FROM SalesAnalyticsDaily s WHERE s.organization.id = :orgId " +
            "AND s.date >= :startDate AND s.date <= :endDate ORDER BY s.date ASC")
    List<SalesAnalyticsDaily> findByOrganizationIdAndDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(s.leadsImported), 0) FROM SalesAnalyticsDaily s " +
            "WHERE s.organization.id = :orgId AND s.date >= :startDate AND s.date <= :endDate")
    long sumLeadsImported(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(s.callsMade), 0) FROM SalesAnalyticsDaily s " +
            "WHERE s.organization.id = :orgId AND s.date >= :startDate AND s.date <= :endDate")
    long sumCallsMade(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(s.meetingsBooked), 0) FROM SalesAnalyticsDaily s " +
            "WHERE s.organization.id = :orgId AND s.date >= :startDate AND s.date <= :endDate")
    long sumMeetingsBooked(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(s.revenueGenerated), 0) FROM SalesAnalyticsDaily s " +
            "WHERE s.organization.id = :orgId AND s.date >= :startDate AND s.date <= :endDate")
    java.math.BigDecimal sumRevenue(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
