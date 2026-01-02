package com.growlyt.module.agency.repository;

import com.growlyt.module.agency.entity.BulkActionJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for BulkActionJob entities.
 */
@Repository
public interface BulkActionJobRepository extends JpaRepository<BulkActionJob, UUID> {

    /**
     * Find jobs for agency.
     */
    Page<BulkActionJob> findByAgencyIdOrderByCreatedAtDesc(UUID agencyId, Pageable pageable);

    /**
     * Find pending jobs.
     */
    List<BulkActionJob> findByStatusOrderByCreatedAtAsc(String status);

    /**
     * Find processing jobs for agency.
     */
    @Query("SELECT j FROM BulkActionJob j WHERE j.agency.id = :agencyId AND j.status IN ('pending', 'processing') " +
           "ORDER BY j.createdAt ASC")
    List<BulkActionJob> findActiveByAgencyId(@Param("agencyId") UUID agencyId);

    /**
     * Find jobs by action type.
     */
    Page<BulkActionJob> findByAgencyIdAndActionTypeOrderByCreatedAtDesc(UUID agencyId, String actionType, Pageable pageable);

    /**
     * Find recent jobs for agency.
     */
    @Query("SELECT j FROM BulkActionJob j WHERE j.agency.id = :agencyId ORDER BY j.createdAt DESC")
    List<BulkActionJob> findRecentByAgencyId(@Param("agencyId") UUID agencyId, Pageable pageable);

    /**
     * Count jobs by status for agency.
     */
    @Query("SELECT j.status, COUNT(j) FROM BulkActionJob j WHERE j.agency.id = :agencyId GROUP BY j.status")
    List<Object[]> countByStatusForAgency(@Param("agencyId") UUID agencyId);

    /**
     * Find stale processing jobs (running for too long).
     */
    @Query("SELECT j FROM BulkActionJob j WHERE j.status = 'processing' AND j.startedAt < :threshold")
    List<BulkActionJob> findStaleProcessingJobs(@Param("threshold") Instant threshold);

    /**
     * Find job with agency details.
     */
    @Query("SELECT j FROM BulkActionJob j JOIN FETCH j.agency WHERE j.id = :id")
    Optional<BulkActionJob> findByIdWithAgency(@Param("id") UUID id);

    /**
     * Check if agency has pending jobs of type.
     */
    @Query("SELECT COUNT(j) > 0 FROM BulkActionJob j WHERE j.agency.id = :agencyId AND j.actionType = :actionType " +
           "AND j.status IN ('pending', 'processing')")
    boolean hasPendingJobOfType(@Param("agencyId") UUID agencyId, @Param("actionType") String actionType);
}
