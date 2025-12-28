package com.growlyt.module.localseo.repository;

import com.growlyt.module.localseo.entity.ReviewResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Review Response operations.
 */
@Repository
public interface ReviewResponseRepository extends JpaRepository<ReviewResponse, UUID> {

    List<ReviewResponse> findByReviewIdOrderByCreatedAtDesc(UUID reviewId);

    @Query("SELECT r FROM ReviewResponse r WHERE r.reviewId = :reviewId AND r.responseType = 'draft' ORDER BY r.createdAt DESC")
    List<ReviewResponse> findDraftsByReviewId(@Param("reviewId") UUID reviewId);

    @Query("SELECT r FROM ReviewResponse r WHERE r.reviewId = :reviewId AND r.responseType = 'published' ORDER BY r.createdAt DESC")
    Optional<ReviewResponse> findLatestPublishedByReviewId(@Param("reviewId") UUID reviewId);

    @Query("SELECT COUNT(r) FROM ReviewResponse r WHERE r.reviewId = :reviewId")
    long countByReviewId(@Param("reviewId") UUID reviewId);

    @Query("SELECT COUNT(r) FROM ReviewResponse r WHERE r.isAiGenerated = true AND r.createdBy = :userId")
    long countAiGeneratedByUser(@Param("userId") UUID userId);
}
