package com.growlyt.module.distribution.repository;

import com.growlyt.module.distribution.entity.SyndicationSubmission;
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
 * Repository for SyndicationSubmission entity.
 */
@Repository
public interface SyndicationSubmissionRepository extends JpaRepository<SyndicationSubmission, UUID> {

    Page<SyndicationSubmission> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<SyndicationSubmission> findByOrganizationIdAndId(UUID organizationId, UUID id);

    List<SyndicationSubmission> findByArticleId(UUID articleId);

    Page<SyndicationSubmission> findByOrganizationIdAndStatus(UUID organizationId, String status, Pageable pageable);

    @Query("SELECT ss FROM SyndicationSubmission ss WHERE ss.organizationId = :orgId AND ss.status IN ('submitted', 'pending') ORDER BY ss.submittedAt DESC")
    List<SyndicationSubmission> findPendingSubmissions(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(ss) FROM SyndicationSubmission ss WHERE ss.organizationId = :orgId AND ss.status IN ('submitted', 'pending')")
    long countPending(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(ss) FROM SyndicationSubmission ss WHERE ss.organizationId = :orgId AND ss.status = 'published'")
    long countPublished(@Param("orgId") UUID organizationId);

    @Query("SELECT ss.channelId, COUNT(ss) FROM SyndicationSubmission ss WHERE ss.organizationId = :orgId GROUP BY ss.channelId")
    List<Object[]> countByChannel(@Param("orgId") UUID organizationId);

    boolean existsByOrganizationIdAndArticleIdAndChannelId(UUID organizationId, UUID articleId, UUID channelId);

    void deleteByOrganizationIdAndId(UUID organizationId, UUID id);
}
