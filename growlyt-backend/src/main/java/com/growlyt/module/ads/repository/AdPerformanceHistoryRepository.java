package com.growlyt.module.ads.repository;

import com.growlyt.module.ads.entity.AdPerformanceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface AdPerformanceHistoryRepository extends JpaRepository<AdPerformanceHistory, UUID> {

    List<AdPerformanceHistory> findByOrganizationIdAndDateBetween(
        UUID organizationId, LocalDate startDate, LocalDate endDate);

    List<AdPerformanceHistory> findByCampaignIdAndDateBetween(
        UUID campaignId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT p.date, SUM(p.spend), SUM(p.impressions), SUM(p.clicks), SUM(p.conversions), SUM(p.conversionValue) " +
           "FROM AdPerformanceHistory p WHERE p.organization.id = :orgId " +
           "AND p.date BETWEEN :startDate AND :endDate " +
           "GROUP BY p.date ORDER BY p.date")
    List<Object[]> getDailyAggregates(
        @Param("orgId") UUID organizationId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);

    @Query("SELECT p.platform, SUM(p.spend), SUM(p.impressions), SUM(p.clicks), SUM(p.conversions), SUM(p.conversionValue) " +
           "FROM AdPerformanceHistory p WHERE p.organization.id = :orgId " +
           "AND p.date BETWEEN :startDate AND :endDate " +
           "GROUP BY p.platform")
    List<Object[]> getPlatformAggregates(
        @Param("orgId") UUID organizationId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(p.spend) FROM AdPerformanceHistory p WHERE p.organization.id = :orgId " +
           "AND p.date BETWEEN :startDate AND :endDate")
    BigDecimal sumSpendByOrganizationIdAndDateRange(
        @Param("orgId") UUID organizationId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);
}
