package com.growlyt.module.integration.repository;

import com.growlyt.module.integration.entity.ExportJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for ExportJob entity.
 */
@Repository
public interface ExportJobRepository extends JpaRepository<ExportJob, UUID> {

    /**
     * Find export jobs for an organization.
     */
    Page<ExportJob> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find recent export jobs for an organization.
     */
    List<ExportJob> findTop10ByOrganization_IdOrderByCreatedAtDesc(UUID organizationId);

    /**
     * Find export jobs by status.
     */
    List<ExportJob> findByStatus(String status);

    /**
     * Find completed exports that are still downloadable.
     */
    @Query("SELECT e FROM ExportJob e WHERE e.organization.id = :orgId AND e.status = 'completed' " +
           "AND (e.expiresAt IS NULL OR e.expiresAt > :now) ORDER BY e.createdAt DESC")
    List<ExportJob> findDownloadableExports(@Param("orgId") UUID organizationId, @Param("now") Instant now);

    /**
     * Find expired exports for cleanup.
     */
    @Query("SELECT e FROM ExportJob e WHERE e.expiresAt IS NOT NULL AND e.expiresAt < :now " +
           "AND e.fileUrl IS NOT NULL")
    List<ExportJob> findExpiredExports(@Param("now") Instant now);

    /**
     * Find pending or processing jobs.
     */
    @Query("SELECT e FROM ExportJob e WHERE e.status IN ('pending', 'processing') ORDER BY e.createdAt")
    List<ExportJob> findActiveJobs();

    /**
     * Count jobs by status for an organization.
     */
    @Query("SELECT e.status, COUNT(e) FROM ExportJob e WHERE e.organization.id = :orgId GROUP BY e.status")
    List<Object[]> countByStatus(@Param("orgId") UUID organizationId);
}
