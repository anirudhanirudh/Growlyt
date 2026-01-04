package com.growlyt.module.onboarding.repository;

import com.growlyt.module.onboarding.entity.IndustryBenchmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for IndustryBenchmark entities for onboarding.
 */
@Repository("onboardingIndustryBenchmarkRepository")
public interface IndustryBenchmarkRepository extends JpaRepository<IndustryBenchmark, UUID> {

    /**
     * Find benchmark for an industry.
     */
    Optional<IndustryBenchmark> findByIndustry_Id(UUID industryId);

    /**
     * Find benchmark by industry slug.
     */
    @Query("SELECT ib FROM IndustryBenchmark ib WHERE ib.industry.slug = :slug")
    Optional<IndustryBenchmark> findByIndustrySlug(@Param("slug") String slug);

    /**
     * Find all benchmarks with industry info.
     */
    @Query("SELECT ib FROM IndustryBenchmark ib JOIN FETCH ib.industry ORDER BY ib.industry.displayOrder")
    List<IndustryBenchmark> findAllWithIndustry();

    /**
     * Check if benchmark exists for an industry.
     */
    boolean existsByIndustry_Id(UUID industryId);
}
