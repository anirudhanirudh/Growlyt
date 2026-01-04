package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.IndustryBenchmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for IndustryBenchmark entity.
 */
@Repository
public interface IndustryBenchmarkRepository extends JpaRepository<IndustryBenchmark, UUID> {

    Optional<IndustryBenchmark> findByIndustry_IdAndPeriodTypeAndPeriodStart(
            UUID industryId, IndustryBenchmark.PeriodType periodType, LocalDate periodStart);

    @Query("SELECT ib FROM IndustryVerticalBenchmark ib WHERE ib.industry.id = :industryId " +
           "AND ib.periodType = :periodType ORDER BY ib.periodStart DESC")
    List<IndustryBenchmark> findByIndustryAndPeriodTypeOrderByPeriodStartDesc(
            UUID industryId, IndustryBenchmark.PeriodType periodType);

    @Query("SELECT ib FROM IndustryVerticalBenchmark ib WHERE ib.industry.id = :industryId " +
           "AND ib.periodType = :periodType ORDER BY ib.periodStart DESC LIMIT 1")
    Optional<IndustryBenchmark> findLatestByIndustryAndPeriodType(
            UUID industryId, IndustryBenchmark.PeriodType periodType);

    @Query("SELECT ib FROM IndustryVerticalBenchmark ib WHERE ib.industry.id = :industryId " +
           "AND ib.periodStart >= :startDate ORDER BY ib.periodStart DESC")
    List<IndustryBenchmark> findByIndustrySince(UUID industryId, LocalDate startDate);

    boolean existsByIndustry_IdAndPeriodTypeAndPeriodStart(
            UUID industryId, IndustryBenchmark.PeriodType periodType, LocalDate periodStart);
}
