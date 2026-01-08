package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExternalCroRecommendation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for External CRO Recommendations (BE-352).
 */
@Repository
public interface ExternalCroRecommendationRepository extends JpaRepository<ExternalCroRecommendation, UUID> {

    List<ExternalCroRecommendation> findByExternalSiteId(UUID externalSiteId);

    Page<ExternalCroRecommendation> findByExternalSiteId(UUID externalSiteId, Pageable pageable);

    List<ExternalCroRecommendation> findByExternalSiteIdAndStatus(UUID externalSiteId, String status);

    List<ExternalCroRecommendation> findByExternalSiteIdAndImpactLevel(UUID externalSiteId, String impactLevel);

    @Query("SELECT r FROM ExternalCroRecommendation r WHERE r.externalSiteId = :siteId " +
            "AND r.status = :status AND r.impactLevel = 'HIGH'")
    List<ExternalCroRecommendation> findHighImpactPendingRecommendations(
            @Param("siteId") UUID externalSiteId,
            @Param("status") String status);

    long countByExternalSiteIdAndStatus(UUID externalSiteId, String status);

    long countByExternalSiteIdAndImpactLevel(UUID externalSiteId, String impactLevel);
}
