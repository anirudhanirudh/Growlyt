package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.VisitorVariantAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for VisitorVariantAssignment entities.
 */
@Repository
public interface VisitorVariantAssignmentRepository extends JpaRepository<VisitorVariantAssignment, UUID> {

    Optional<VisitorVariantAssignment> findByExperimentIdAndVisitorId(UUID experimentId, String visitorId);

    boolean existsByExperimentIdAndVisitorId(UUID experimentId, String visitorId);

    void deleteByExperimentId(UUID experimentId);
}
