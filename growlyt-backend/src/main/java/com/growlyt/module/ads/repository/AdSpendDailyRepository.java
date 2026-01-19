package com.growlyt.module.ads.repository;

import com.growlyt.module.ads.entity.AdSpendDaily;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdSpendDailyRepository extends JpaRepository<AdSpendDaily, UUID> {

    List<AdSpendDaily> findByOrganizationIdAndDateBetween(
        UUID organizationId, LocalDate startDate, LocalDate endDate);

    Optional<AdSpendDaily> findByOrganizationIdAndDateAndPlatform(
        UUID organizationId, LocalDate date, String platform);

    @Query("SELECT s.date, SUM(s.spend), SUM(s.revenue) FROM AdSpendDaily s " +
           "WHERE s.organization.id = :orgId AND s.date BETWEEN :startDate AND :endDate " +
           "GROUP BY s.date ORDER BY s.date")
    List<Object[]> getDailySpend(
        @Param("orgId") UUID organizationId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(s.spend) FROM AdSpendDaily s WHERE s.organization.id = :orgId " +
           "AND s.date BETWEEN :startDate AND :endDate")
    BigDecimal sumSpendByDateRange(
        @Param("orgId") UUID organizationId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);

    @Query("SELECT s.platform, SUM(s.spend) FROM AdSpendDaily s " +
           "WHERE s.organization.id = :orgId AND s.date BETWEEN :startDate AND :endDate " +
           "GROUP BY s.platform")
    List<Object[]> getSpendByPlatform(
        @Param("orgId") UUID organizationId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);
}
