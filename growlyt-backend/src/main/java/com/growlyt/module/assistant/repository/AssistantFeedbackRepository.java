package com.growlyt.module.assistant.repository;

import com.growlyt.module.assistant.entity.AssistantFeedback;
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
 * Repository for AI assistant feedback.
 */
@Repository
public interface AssistantFeedbackRepository extends JpaRepository<AssistantFeedback, UUID> {

    /**
     * Find feedback for a message.
     */
    List<AssistantFeedback> findByMessageId(UUID messageId);

    /**
     * Find feedback for a conversation.
     */
    List<AssistantFeedback> findByConversationIdOrderByCreatedAtDesc(UUID conversationId);

    /**
     * Find feedback by type.
     */
    Page<AssistantFeedback> findByOrganizationIdAndFeedbackTypeOrderByCreatedAtDesc(
            UUID organizationId, String feedbackType, Pageable pageable);

    /**
     * Find unprocessed feedback.
     */
    @Query("SELECT f FROM AssistantFeedback f WHERE f.isProcessed = false ORDER BY f.createdAt ASC")
    List<AssistantFeedback> findUnprocessedFeedback(Pageable pageable);

    /**
     * Find feedback with corrections.
     */
    @Query("SELECT f FROM AssistantFeedback f WHERE f.organizationId = :orgId " +
           "AND f.correction IS NOT NULL AND f.correction <> '' ORDER BY f.createdAt DESC")
    List<AssistantFeedback> findFeedbackWithCorrections(@Param("orgId") UUID organizationId);

    /**
     * Count feedback by type for an organization.
     */
    long countByOrganizationIdAndFeedbackType(UUID organizationId, String feedbackType);

    /**
     * Calculate average rating for an organization.
     */
    @Query("SELECT AVG(f.rating) FROM AssistantFeedback f WHERE f.organizationId = :orgId AND f.rating IS NOT NULL")
    Double getAverageRating(@Param("orgId") UUID organizationId);

    /**
     * Count positive feedback.
     */
    @Query("SELECT COUNT(f) FROM AssistantFeedback f WHERE f.organizationId = :orgId " +
           "AND f.feedbackType = 'helpful'")
    long countPositiveFeedback(@Param("orgId") UUID organizationId);

    /**
     * Count negative feedback.
     */
    @Query("SELECT COUNT(f) FROM AssistantFeedback f WHERE f.organizationId = :orgId " +
           "AND f.feedbackType IN ('not_helpful', 'incorrect')")
    long countNegativeFeedback(@Param("orgId") UUID organizationId);

    /**
     * Find recent feedback.
     */
    @Query("SELECT f FROM AssistantFeedback f WHERE f.organizationId = :orgId " +
           "AND f.createdAt > :since ORDER BY f.createdAt DESC")
    List<AssistantFeedback> findRecentFeedback(@Param("orgId") UUID organizationId,
                                                @Param("since") Instant since);
}
