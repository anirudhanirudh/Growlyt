package com.growlyt.module.reporting.repository;

import com.growlyt.module.reporting.entity.KeywordRankingsHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface KeywordRankingsHistoryRepository extends JpaRepository<KeywordRankingsHistory, UUID> {

    Optional<KeywordRankingsHistory> findByKeywordIdAndSnapshotDate(UUID keywordId, LocalDate snapshotDate);

    @Query("SELECT k FROM KeywordRankingsHistory k WHERE k.keywordId = :keywordId ORDER BY k.snapshotDate DESC")
    List<KeywordRankingsHistory> findRecentByKeyword(@Param("keywordId") UUID keywordId, Pageable pageable);

    @Query("SELECT k FROM KeywordRankingsHistory k WHERE k.organizationId = :orgId AND k.snapshotDate = :date")
    List<KeywordRankingsHistory> findByOrganizationAndDate(
            @Param("orgId") UUID organizationId,
            @Param("date") LocalDate date);

    @Query("SELECT k FROM KeywordRankingsHistory k WHERE k.keywordId = :keywordId AND k.snapshotDate BETWEEN :startDate AND :endDate ORDER BY k.snapshotDate ASC")
    List<KeywordRankingsHistory> findByKeywordAndDateRange(
            @Param("keywordId") UUID keywordId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(k) FROM KeywordRankingsHistory k WHERE k.organizationId = :orgId AND k.snapshotDate = :date AND k.position <= 3")
    Long countTop3ByDate(@Param("orgId") UUID organizationId, @Param("date") LocalDate date);

    @Query("SELECT COUNT(k) FROM KeywordRankingsHistory k WHERE k.organizationId = :orgId AND k.snapshotDate = :date AND k.position <= 10")
    Long countTop10ByDate(@Param("orgId") UUID organizationId, @Param("date") LocalDate date);

    @Query("SELECT AVG(k.position) FROM KeywordRankingsHistory k WHERE k.organizationId = :orgId AND k.snapshotDate = :date AND k.position IS NOT NULL")
    Double avgPositionByDate(@Param("orgId") UUID organizationId, @Param("date") LocalDate date);

    void deleteByOrganizationIdAndSnapshotDateBefore(UUID organizationId, LocalDate date);
}
