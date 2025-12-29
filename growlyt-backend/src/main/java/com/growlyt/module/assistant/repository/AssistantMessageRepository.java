package com.growlyt.module.assistant.repository;

import com.growlyt.module.assistant.entity.AssistantMessage;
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
 * Repository for AI assistant messages.
 */
@Repository
public interface AssistantMessageRepository extends JpaRepository<AssistantMessage, UUID> {

    /**
     * Find all messages in a conversation, ordered by creation time.
     */
    List<AssistantMessage> findByConversationIdOrderByCreatedAtAsc(UUID conversationId);

    /**
     * Find messages in a conversation with pagination.
     */
    Page<AssistantMessage> findByConversationIdOrderByCreatedAtDesc(UUID conversationId, Pageable pageable);

    /**
     * Find the last N messages in a conversation.
     */
    @Query("SELECT m FROM AssistantMessage m WHERE m.conversationId = :conversationId " +
           "ORDER BY m.createdAt DESC")
    List<AssistantMessage> findLastMessages(@Param("conversationId") UUID conversationId, Pageable pageable);

    /**
     * Find messages by role.
     */
    List<AssistantMessage> findByConversationIdAndRoleOrderByCreatedAtAsc(UUID conversationId, String role);

    /**
     * Find the most recent message in a conversation.
     */
    Optional<AssistantMessage> findFirstByConversationIdOrderByCreatedAtDesc(UUID conversationId);

    /**
     * Count messages in a conversation.
     */
    long countByConversationId(UUID conversationId);

    /**
     * Count user messages in a conversation.
     */
    long countByConversationIdAndRole(UUID conversationId, String role);

    /**
     * Find messages with feedback.
     */
    @Query("SELECT m FROM AssistantMessage m WHERE m.conversationId = :conversationId " +
           "AND m.feedbackType IS NOT NULL ORDER BY m.createdAt DESC")
    List<AssistantMessage> findMessagesWithFeedback(@Param("conversationId") UUID conversationId);

    /**
     * Calculate total tokens used in a conversation.
     */
    @Query("SELECT COALESCE(SUM(m.tokensUsed), 0) FROM AssistantMessage m " +
           "WHERE m.conversationId = :conversationId AND m.role = 'assistant'")
    Integer getTotalTokensUsed(@Param("conversationId") UUID conversationId);

    /**
     * Find messages created after a timestamp.
     */
    List<AssistantMessage> findByConversationIdAndCreatedAtAfterOrderByCreatedAtAsc(
            UUID conversationId, Instant after);

    /**
     * Delete all messages in a conversation.
     */
    void deleteByConversationId(UUID conversationId);
}
