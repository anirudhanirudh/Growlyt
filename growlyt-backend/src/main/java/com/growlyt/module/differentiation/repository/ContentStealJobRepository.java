package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.ContentStealJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for ContentStealJob entity.
 */
@Repository
public interface ContentStealJobRepository extends JpaRepository<ContentStealJob, UUID> {

    Page<ContentStealJob> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    @Query("SELECT csj FROM ContentStealJob csj WHERE csj.organization.id = :orgId " +
           "AND csj.status = :status ORDER BY csj.createdAt DESC")
    List<ContentStealJob> findByOrganizationAndStatus(UUID orgId, ContentStealJob.Status status);

    @Query("SELECT csj FROM ContentStealJob csj WHERE csj.status IN ('PENDING', 'ANALYZING', 'GENERATING')")
    List<ContentStealJob> findPendingJobs();

    boolean existsByOrganization_IdAndSourceUrl(UUID organizationId, String sourceUrl);

    @Query("SELECT csj FROM ContentStealJob csj WHERE csj.organization.id = :organizationId " +
           "AND csj.sourceUrl = :sourceUrl ORDER BY csj.createdAt DESC")
    List<ContentStealJob> findByOrganizationIdAndSourceUrl(UUID organizationId, String sourceUrl);

    long countByOrganization_Id(UUID organizationId);

    @Query("SELECT csj FROM ContentStealJob csj WHERE csj.competitor.id = :competitorId " +
           "ORDER BY csj.createdAt DESC")
    List<ContentStealJob> findByCompetitorId(UUID competitorId, Pageable pageable);
}
