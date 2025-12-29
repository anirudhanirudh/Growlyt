package com.growlyt.module.integration.repository;

import com.growlyt.module.integration.entity.ImportJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for ImportJob entity.
 */
@Repository
public interface ImportJobRepository extends JpaRepository<ImportJob, UUID> {

    /**
     * Find import jobs for an organization.
     */
    Page<ImportJob> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find recent import jobs for an organization.
     */
    List<ImportJob> findTop10ByOrganization_IdOrderByCreatedAtDesc(UUID organizationId);

    /**
     * Find import jobs by status.
     */
    List<ImportJob> findByStatus(String status);

    /**
     * Find import jobs by type.
     */
    List<ImportJob> findByOrganization_IdAndImportType(UUID organizationId, String importType);

    /**
     * Find pending or processing jobs.
     */
    @Query("SELECT j FROM ImportJob j WHERE j.status IN ('pending', 'processing') ORDER BY j.createdAt")
    List<ImportJob> findActiveJobs();

    /**
     * Count jobs by status for an organization.
     */
    @Query("SELECT j.status, COUNT(j) FROM ImportJob j WHERE j.organization.id = :orgId GROUP BY j.status")
    List<Object[]> countByStatus(@Param("orgId") UUID organizationId);

    /**
     * Get total records imported for an organization.
     */
    @Query("SELECT COALESCE(SUM(j.successfulRecords), 0) FROM ImportJob j " +
           "WHERE j.organization.id = :orgId AND j.status = 'completed'")
    long getTotalRecordsImported(@Param("orgId") UUID organizationId);
}
