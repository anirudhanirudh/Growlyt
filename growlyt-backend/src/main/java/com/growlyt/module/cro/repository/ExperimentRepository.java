package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.Experiment;
import com.growlyt.module.cro.entity.ExperimentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Experiment entities.
 */
@Repository
public interface ExperimentRepository extends JpaRepository<Experiment, UUID> {

    Page<Experiment> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    Page<Experiment> findByOrganizationIdAndStatusOrderByCreatedAtDesc(
            UUID organizationId, ExperimentStatus status, Pageable pageable);

    Page<Experiment> findByWebsiteIdOrderByCreatedAtDesc(UUID websiteId, Pageable pageable);

    List<Experiment> findByOrganizationIdAndStatus(UUID organizationId, ExperimentStatus status);

    List<Experiment> findByWebsiteIdAndStatus(UUID websiteId, ExperimentStatus status);

    Optional<Experiment> findByIdAndOrganizationId(UUID id, UUID organizationId);

    @Query("SELECT e FROM Experiment e WHERE e.organizationId = :orgId AND e.status = 'RUNNING'")
    List<Experiment> findRunningExperiments(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(e) FROM Experiment e WHERE e.organizationId = :orgId AND e.status = :status")
    long countByOrganizationIdAndStatus(@Param("orgId") UUID organizationId, @Param("status") ExperimentStatus status);

    @Query(value = "SELECT * FROM experiments e WHERE e.website_id = :websiteId AND e.status = 'RUNNING' " +
           "AND (e.target_pages IS NULL OR e.target_pages::text = '[]' OR " +
           "e.target_pages::jsonb @> to_jsonb(:pageUrl::text))", nativeQuery = true)
    List<Experiment> findActiveExperimentsForPage(@Param("websiteId") UUID websiteId, @Param("pageUrl") String pageUrl);

    boolean existsByWebsiteIdAndNameAndStatusNot(UUID websiteId, String name, ExperimentStatus status);
}
