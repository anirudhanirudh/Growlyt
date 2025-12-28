package com.growlyt.module.distribution.repository;

import com.growlyt.module.distribution.entity.PostingTimeInsight;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for PostingTimeInsight entity.
 */
@Repository
public interface PostingTimeInsightRepository extends JpaRepository<PostingTimeInsight, UUID> {

    List<PostingTimeInsight> findBySocialAccountId(UUID socialAccountId);

    Optional<PostingTimeInsight> findBySocialAccountIdAndDayOfWeekAndHourOfDay(
            UUID socialAccountId, Integer dayOfWeek, Integer hourOfDay);

    @Query("SELECT pti FROM PostingTimeInsight pti WHERE pti.socialAccountId = :accountId ORDER BY pti.engagementScore DESC")
    List<PostingTimeInsight> findTopTimesByAccountId(@Param("accountId") UUID accountId, Pageable pageable);

    @Query("SELECT pti FROM PostingTimeInsight pti WHERE pti.socialAccountId IN :accountIds ORDER BY pti.engagementScore DESC")
    List<PostingTimeInsight> findTopTimesByAccountIds(@Param("accountIds") List<UUID> accountIds, Pageable pageable);

    @Query("SELECT pti FROM PostingTimeInsight pti WHERE pti.socialAccountId = :accountId AND pti.dayOfWeek = :dayOfWeek ORDER BY pti.engagementScore DESC")
    List<PostingTimeInsight> findTopTimesForDay(
            @Param("accountId") UUID accountId,
            @Param("dayOfWeek") Integer dayOfWeek,
            Pageable pageable);

    void deleteBySocialAccountId(UUID socialAccountId);
}
