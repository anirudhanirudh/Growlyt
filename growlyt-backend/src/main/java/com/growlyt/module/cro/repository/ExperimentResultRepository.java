package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.ExperimentResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ExperimentResult entities.
 */
@Repository
public interface ExperimentResultRepository extends JpaRepository<ExperimentResult, UUID> {

    List<ExperimentResult> findByExperimentIdOrderByCalculatedAtDesc(UUID experimentId);

    @Query("SELECT r FROM ExperimentResult r WHERE r.experimentId = :experimentId " +
           "AND r.calculatedAt = (SELECT MAX(r2.calculatedAt) FROM ExperimentResult r2 WHERE r2.experimentId = :experimentId AND r2.variantId = r.variantId)")
    List<ExperimentResult> findLatestResultsByExperiment(@Param("experimentId") UUID experimentId);

    Optional<ExperimentResult> findTopByExperimentIdAndVariantIdOrderByCalculatedAtDesc(UUID experimentId, UUID variantId);

    void deleteByExperimentId(UUID experimentId);
}
