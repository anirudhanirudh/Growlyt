package com.growlyt.module.reporting.repository;

import com.growlyt.module.reporting.entity.ContentMetrics;
import org.springframework.data.domain.Pageable;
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
public interface ContentMetricsRepository extends JpaRepository<ContentMetrics, UUID> {

    Optional<ContentMetrics> findByArticleIdAndSnapshotDate(UUID articleId, LocalDate snapshotDate);

    @Query("SELECT c FROM ContentMetrics c WHERE c.articleId = :articleId ORDER BY c.snapshotDate DESC")
    List<ContentMetrics> findRecentByArticle(@Param("articleId") UUID articleId, Pageable pageable);

    @Query("SELECT c FROM ContentMetrics c WHERE c.articleId = :articleId AND c.snapshotDate BETWEEN :startDate AND :endDate ORDER BY c.snapshotDate ASC")
    List<ContentMetrics> findByArticleAndDateRange(
            @Param("articleId") UUID articleId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT c FROM ContentMetrics c WHERE c.organizationId = :orgId AND c.snapshotDate = :date ORDER BY c.pageViews DESC")
    List<ContentMetrics> findTopContentByDate(
            @Param("orgId") UUID organizationId,
            @Param("date") LocalDate date,
            Pageable pageable);

    @Query("SELECT COALESCE(SUM(c.pageViews), 0) FROM ContentMetrics c WHERE c.organizationId = :orgId AND c.snapshotDate BETWEEN :startDate AND :endDate")
    Long sumPageViewsByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(c.leadsGenerated), 0) FROM ContentMetrics c WHERE c.organizationId = :orgId AND c.snapshotDate BETWEEN :startDate AND :endDate")
    Long sumLeadsGeneratedByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(c.revenueAttributed), 0) FROM ContentMetrics c WHERE c.organizationId = :orgId AND c.snapshotDate BETWEEN :startDate AND :endDate")
    BigDecimal sumRevenueByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    void deleteByOrganizationIdAndSnapshotDateBefore(UUID organizationId, LocalDate date);
}
