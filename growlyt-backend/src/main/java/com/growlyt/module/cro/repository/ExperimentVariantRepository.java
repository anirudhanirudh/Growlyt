package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.ExperimentVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ExperimentVariant entities.
 */
@Repository
public interface ExperimentVariantRepository extends JpaRepository<ExperimentVariant, UUID> {

    List<ExperimentVariant> findByExperimentIdOrderByCreatedAtAsc(UUID experimentId);

    Optional<ExperimentVariant> findByExperimentIdAndIsControlTrue(UUID experimentId);

    Optional<ExperimentVariant> findByIdAndExperimentId(UUID id, UUID experimentId);

    long countByExperimentId(UUID experimentId);

    void deleteByExperimentId(UUID experimentId);
}
