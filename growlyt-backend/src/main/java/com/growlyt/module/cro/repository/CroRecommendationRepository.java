package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.CroRecommendation;
import com.growlyt.module.cro.entity.RecommendationStatus;
import com.growlyt.module.cro.entity.RecommendationType;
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
 * Repository for CroRecommendation entities.
 */
@Repository
public interface CroRecommendationRepository extends JpaRepository<CroRecommendation, UUID> {

    Page<CroRecommendation> findByOrganizationIdOrderByPriorityDesc(UUID organizationId, Pageable pageable);

    Page<CroRecommendation> findByWebsiteIdOrderByPriorityDesc(UUID websiteId, Pageable pageable);

    List<CroRecommendation> findByWebsiteIdAndStatus(UUID websiteId, RecommendationStatus status);

    List<CroRecommendation> findByWebsiteIdAndStatusOrderByPriorityDesc(UUID websiteId, RecommendationStatus status);

    Optional<CroRecommendation> findByIdAndOrganizationId(UUID id, UUID organizationId);

    @Query("SELECT r FROM CroRecommendation r WHERE r.websiteId = :websiteId " +
           "AND r.status = 'PENDING' ORDER BY r.priority DESC")
    List<CroRecommendation> findPendingByWebsite(@Param("websiteId") UUID websiteId, Pageable pageable);

    @Query("SELECT r.recommendationType, COUNT(r) FROM CroRecommendation r " +
           "WHERE r.websiteId = :websiteId GROUP BY r.recommendationType")
    List<Object[]> countByType(@Param("websiteId") UUID websiteId);

    long countByWebsiteIdAndStatus(UUID websiteId, RecommendationStatus status);

    @Query("SELECT COUNT(r) FROM CroRecommendation r WHERE r.websiteId = :websiteId " +
           "AND r.status = 'PENDING' AND r.expectedImpact = 'HIGH'")
    long countHighImpactPending(@Param("websiteId") UUID websiteId);
}
