package com.growlyt.module.competitor.repository;

import com.growlyt.module.competitor.entity.CompetitorCrawlJob;
import com.growlyt.module.competitor.entity.CrawlJobStatus;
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
 * Repository for CompetitorCrawlJob entity operations.
 */
@Repository
public interface CompetitorCrawlJobRepository extends JpaRepository<CompetitorCrawlJob, UUID> {

    /**
     * Find crawl jobs by competitor with pagination.
     */
    Page<CompetitorCrawlJob> findByCompetitorIdOrderByCreatedAtDesc(UUID competitorId, Pageable pageable);

    /**
     * Find the latest crawl job for a competitor.
     */
    Optional<CompetitorCrawlJob> findFirstByCompetitorIdOrderByCreatedAtDesc(UUID competitorId);

    /**
     * Find active (in-progress) crawl jobs for a competitor.
     */
    @Query("SELECT j FROM CompetitorCrawlJob j WHERE j.competitor.id = :competitorId " +
           "AND j.status IN ('PENDING', 'DISCOVERING', 'CRAWLING', 'ANALYZING')")
    List<CompetitorCrawlJob> findActiveJobsByCompetitorId(@Param("competitorId") UUID competitorId);

    /**
     * Find all active crawl jobs.
     */
    @Query("SELECT j FROM CompetitorCrawlJob j WHERE j.status IN ('PENDING', 'DISCOVERING', 'CRAWLING', 'ANALYZING') " +
           "ORDER BY j.createdAt ASC")
    List<CompetitorCrawlJob> findAllActiveJobs();

    /**
     * Find pending jobs that can be started.
     */
    @Query("SELECT j FROM CompetitorCrawlJob j WHERE j.status = 'PENDING' ORDER BY j.createdAt ASC")
    List<CompetitorCrawlJob> findPendingJobs(Pageable pageable);

    /**
     * Find completed jobs by competitor.
     */
    @Query("SELECT j FROM CompetitorCrawlJob j WHERE j.competitor.id = :competitorId " +
           "AND j.status = 'COMPLETED' ORDER BY j.completedAt DESC")
    List<CompetitorCrawlJob> findCompletedJobsByCompetitorId(@Param("competitorId") UUID competitorId, Pageable pageable);

    /**
     * Find failed jobs since a date.
     */
    @Query("SELECT j FROM CompetitorCrawlJob j WHERE j.status = 'FAILED' " +
           "AND j.completedAt >= :since ORDER BY j.completedAt DESC")
    List<CompetitorCrawlJob> findRecentFailedJobs(@Param("since") Instant since);

    /**
     * Count active jobs for a competitor.
     */
    @Query("SELECT COUNT(j) FROM CompetitorCrawlJob j WHERE j.competitor.id = :competitorId " +
           "AND j.status IN ('PENDING', 'DISCOVERING', 'CRAWLING', 'ANALYZING')")
    long countActiveJobsByCompetitorId(@Param("competitorId") UUID competitorId);

    /**
     * Count total active jobs (for rate limiting).
     */
    @Query("SELECT COUNT(j) FROM CompetitorCrawlJob j WHERE j.status IN ('DISCOVERING', 'CRAWLING', 'ANALYZING')")
    long countTotalActiveJobs();

    /**
     * Find jobs by status.
     */
    List<CompetitorCrawlJob> findByStatus(CrawlJobStatus status);

    /**
     * Find jobs for organization.
     */
    @Query("SELECT j FROM CompetitorCrawlJob j WHERE j.competitor.organization.id = :orgId " +
           "ORDER BY j.createdAt DESC")
    Page<CompetitorCrawlJob> findByOrganizationId(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Check if a crawl is currently in progress for a competitor.
     */
    @Query("SELECT CASE WHEN COUNT(j) > 0 THEN true ELSE false END FROM CompetitorCrawlJob j " +
           "WHERE j.competitor.id = :competitorId AND j.status IN ('PENDING', 'DISCOVERING', 'CRAWLING', 'ANALYZING')")
    boolean hasCrawlInProgress(@Param("competitorId") UUID competitorId);

    /**
     * Find crawl job history for a competitor (no pagination).
     */
    @Query("SELECT j FROM CompetitorCrawlJob j WHERE j.competitor.id = :competitorId ORDER BY j.createdAt DESC")
    List<CompetitorCrawlJob> findByCompetitorIdOrderByCreatedAtDesc(@Param("competitorId") UUID competitorId);

    /**
     * Find crawl job by ID with competitor eagerly loaded.
     * Use this for async operations where no Hibernate session is available.
     */
    @Query("SELECT j FROM CompetitorCrawlJob j JOIN FETCH j.competitor c JOIN FETCH c.organization WHERE j.id = :jobId")
    Optional<CompetitorCrawlJob> findByIdWithCompetitor(@Param("jobId") UUID jobId);
}
