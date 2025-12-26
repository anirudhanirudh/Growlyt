package com.growlyt.module.seo.repository;

import com.growlyt.module.seo.entity.SeoHealthHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SeoHealthHistoryRepository extends JpaRepository<SeoHealthHistory, UUID> {

    List<SeoHealthHistory> findByWebsiteIdOrderByRecordedDateDesc(UUID websiteId);

    Optional<SeoHealthHistory> findByWebsiteIdAndRecordedDate(UUID websiteId, LocalDate recordedDate);

    @Query("SELECT h FROM SeoHealthHistory h WHERE h.website.id = :websiteId " +
           "AND h.recordedDate BETWEEN :startDate AND :endDate ORDER BY h.recordedDate")
    List<SeoHealthHistory> findByDateRange(
            @Param("websiteId") UUID websiteId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT h FROM SeoHealthHistory h WHERE h.website.id = :websiteId ORDER BY h.recordedDate DESC")
    List<SeoHealthHistory> findRecentHistory(@Param("websiteId") UUID websiteId, org.springframework.data.domain.Pageable pageable);
}
