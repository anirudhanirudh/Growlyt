package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.AggregatedInsight;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repository for AggregatedInsight entity.
 */
@Repository
public interface AggregatedInsightRepository extends JpaRepository<AggregatedInsight, UUID> {

    List<AggregatedInsight> findByIndustry_Id(UUID industryId);

    Page<AggregatedInsight> findByIndustry_Id(UUID industryId, Pageable pageable);

    @Query("SELECT ai FROM AggregatedInsight ai WHERE ai.isFeatured = true " +
           "AND (ai.validUntil IS NULL OR ai.validUntil >= :today) ORDER BY ai.createdAt DESC")
    List<AggregatedInsight> findFeaturedInsights(LocalDate today);

    @Query("SELECT ai FROM AggregatedInsight ai WHERE ai.insightType = :type " +
           "AND (ai.validUntil IS NULL OR ai.validUntil >= :today) ORDER BY ai.createdAt DESC")
    List<AggregatedInsight> findByTypeAndValid(AggregatedInsight.InsightType type, LocalDate today, Pageable pageable);

    @Query("SELECT ai FROM AggregatedInsight ai WHERE ai.industry.id = :industryId " +
           "AND (ai.validUntil IS NULL OR ai.validUntil >= :today) ORDER BY ai.createdAt DESC")
    List<AggregatedInsight> findValidByIndustry(UUID industryId, LocalDate today);

    @Query("SELECT ai FROM AggregatedInsight ai WHERE " +
           "(ai.industry.id = :industryId OR ai.industry IS NULL) " +
           "AND (ai.validUntil IS NULL OR ai.validUntil >= :today) " +
           "ORDER BY ai.statisticalSignificance DESC NULLS LAST, ai.createdAt DESC")
    List<AggregatedInsight> findRelevantInsights(UUID industryId, LocalDate today, Pageable pageable);
}
