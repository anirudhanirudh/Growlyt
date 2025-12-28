package com.growlyt.module.localseo.repository;

import com.growlyt.module.localseo.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Review operations.
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID>, JpaSpecificationExecutor<Review> {

    Page<Review> findByOrganizationIdOrderByReviewDateDesc(UUID organizationId, Pageable pageable);

    Optional<Review> findByOrganizationIdAndId(UUID organizationId, UUID id);

    Optional<Review> findByPlatformAndPlatformReviewId(String platform, String platformReviewId);

    List<Review> findByOrganizationIdAndPlatformOrderByReviewDateDesc(UUID organizationId, String platform);

    List<Review> findByOrganizationIdAndStatusOrderByReviewDateDesc(UUID organizationId, String status);

    @Query("SELECT r FROM Review r WHERE r.organizationId = :orgId AND r.rating <= :rating ORDER BY r.reviewDate DESC")
    List<Review> findLowRatingReviews(@Param("orgId") UUID organizationId, @Param("rating") BigDecimal rating);

    @Query("SELECT r FROM Review r WHERE r.organizationId = :orgId AND r.needsAttention = true ORDER BY r.reviewDate DESC")
    List<Review> findNeedsAttention(@Param("orgId") UUID organizationId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.organizationId = :orgId")
    BigDecimal getAverageRating(@Param("orgId") UUID organizationId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.organizationId = :orgId AND r.platform = :platform")
    BigDecimal getAverageRatingByPlatform(@Param("orgId") UUID organizationId, @Param("platform") String platform);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.organizationId = :orgId")
    long countByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.organizationId = :orgId AND r.platform = :platform")
    long countByOrganizationIdAndPlatform(@Param("orgId") UUID organizationId, @Param("platform") String platform);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.organizationId = :orgId AND r.status = 'new'")
    long countNewReviews(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.organizationId = :orgId AND r.responseText IS NULL")
    long countPendingResponses(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.organizationId = :orgId AND r.reviewDate >= :since")
    long countReviewsSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT r.sentiment, COUNT(r) FROM Review r WHERE r.organizationId = :orgId GROUP BY r.sentiment")
    List<Object[]> countBySentiment(@Param("orgId") UUID organizationId);

    @Query("SELECT r.platform, COUNT(r), AVG(r.rating) FROM Review r WHERE r.organizationId = :orgId GROUP BY r.platform")
    List<Object[]> getStatsByPlatform(@Param("orgId") UUID organizationId);

    @Query("""
        SELECT FUNCTION('DATE_TRUNC', 'month', r.reviewDate) as month,
               r.sentiment, COUNT(r)
        FROM Review r
        WHERE r.organizationId = :orgId
          AND r.reviewDate >= :since
        GROUP BY FUNCTION('DATE_TRUNC', 'month', r.reviewDate), r.sentiment
        ORDER BY month
    """)
    List<Object[]> getSentimentTrend(@Param("orgId") UUID organizationId, @Param("since") Instant since);
}
