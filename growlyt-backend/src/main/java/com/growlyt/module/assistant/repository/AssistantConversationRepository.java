package com.growlyt.module.assistant.repository;

import com.growlyt.module.assistant.entity.AssistantConversation;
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
 * Repository for AI assistant conversations.
 */
@Repository
public interface AssistantConversationRepository extends JpaRepository<AssistantConversation, UUID> {

    /**
     * Find a conversation by ID and organization ID.
     */
    Optional<AssistantConversation> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Find a conversation by ID, organization ID, and user ID.
     */
    Optional<AssistantConversation> findByIdAndOrganizationIdAndUserId(UUID id, UUID organizationId, UUID userId);

    /**
     * Find all conversations for a user, ordered by last message.
     */
    Page<AssistantConversation> findByUserIdAndStatusOrderByLastMessageAtDesc(
            UUID userId, String status, Pageable pageable);

    /**
     * Find all conversations for a user and organization.
     */
    Page<AssistantConversation> findByOrganizationIdAndUserIdAndStatusOrderByLastMessageAtDesc(
            UUID organizationId, UUID userId, String status, Pageable pageable);

    /**
     * Find starred conversations for a user.
     */
    List<AssistantConversation> findByUserIdAndIsStarredTrueOrderByLastMessageAtDesc(UUID userId);

    /**
     * Find recent conversations for a user.
     */
    @Query("SELECT c FROM AssistantConversation c WHERE c.userId = :userId AND c.status = :status " +
           "ORDER BY c.lastMessageAt DESC NULLS LAST")
    List<AssistantConversation> findRecentByUserId(@Param("userId") UUID userId,
                                                    @Param("status") String status,
                                                    Pageable pageable);

    /**
     * Search conversations by title.
     */
    @Query("SELECT c FROM AssistantConversation c WHERE c.userId = :userId AND c.status = :status " +
           "AND LOWER(c.title) LIKE LOWER(CONCAT('%', :query, '%')) ORDER BY c.lastMessageAt DESC")
    Page<AssistantConversation> searchByTitle(@Param("userId") UUID userId,
                                               @Param("status") String status,
                                               @Param("query") String query,
                                               Pageable pageable);

    /**
     * Count conversations for a user.
     */
    long countByUserIdAndStatus(UUID userId, String status);

    /**
     * Count conversations for an organization.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, String status);

    /**
     * Find conversations older than a specified date.
     */
    @Query("SELECT c FROM AssistantConversation c WHERE c.status = :status " +
           "AND c.lastMessageAt < :cutoffDate")
    List<AssistantConversation> findOldConversations(@Param("status") String status,
                                                      @Param("cutoffDate") Instant cutoffDate);
}
