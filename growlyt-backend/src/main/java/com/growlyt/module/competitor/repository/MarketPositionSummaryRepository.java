package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.MarketPositionSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for MarketPositionSummary entity operations.
 */
@Repository
public interface MarketPositionSummaryRepository extends JpaRepository<MarketPositionSummary, UUID> {

    /**
     * Find latest summary for organization.
     */
    Optional<MarketPositionSummary> findFirstByOrganizationIdOrderBySummaryDateDesc(UUID organizationId);

    /**
     * Find summary by date.
     */
    Optional<MarketPositionSummary> findByOrganizationIdAndSummaryDate(UUID organizationId, LocalDate summaryDate);

    /**
     * Find summaries in date range.
     */
    @Query("SELECT s FROM MarketPositionSummary s WHERE s.organization.id = :orgId " +
           "AND s.summaryDate BETWEEN :startDate AND :endDate ORDER BY s.summaryDate ASC")
    List<MarketPositionSummary> findByDateRange(
        @Param("orgId") UUID organizationId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /**
     * Find recent summaries.
     */
    @Query("SELECT s FROM MarketPositionSummary s WHERE s.organization.id = :orgId " +
           "AND s.summaryDate >= :since ORDER BY s.summaryDate DESC")
    List<MarketPositionSummary> findRecentSummaries(
        @Param("orgId") UUID organizationId,
        @Param("since") LocalDate since
    );

    /**
     * Get average share of voice over period.
     */
    @Query("SELECT AVG(s.shareOfVoicePercent) FROM MarketPositionSummary s WHERE s.organization.id = :orgId " +
           "AND s.summaryDate >= :since")
    java.math.BigDecimal getAverageShareOfVoice(@Param("orgId") UUID organizationId, @Param("since") LocalDate since);
}
