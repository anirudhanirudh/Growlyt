package com.growlyt.module.assistant.repository;

import com.growlyt.module.assistant.entity.AssistantAction;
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
 * Repository for AI assistant actions.
 */
@Repository
public interface AssistantActionRepository extends JpaRepository<AssistantAction, UUID> {

    /**
     * Find an action by ID and organization ID.
     */
    Optional<AssistantAction> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Find actions in a conversation.
     */
    List<AssistantAction> findByConversationIdOrderByCreatedAtDesc(UUID conversationId);

    /**
     * Find pending actions in a conversation.
     */
    List<AssistantAction> findByConversationIdAndStatusOrderByCreatedAtAsc(UUID conversationId, String status);

    /**
     * Find all pending actions for an organization.
     */
    @Query("SELECT a FROM AssistantAction a WHERE a.organizationId = :orgId AND a.status = 'pending' " +
           "ORDER BY a.createdAt DESC")
    List<AssistantAction> findPendingActions(@Param("orgId") UUID organizationId);

    /**
     * Find actions by type.
     */
    Page<AssistantAction> findByOrganizationIdAndActionTypeOrderByCreatedAtDesc(
            UUID organizationId, String actionType, Pageable pageable);

    /**
     * Find recently completed actions.
     */
    @Query("SELECT a FROM AssistantAction a WHERE a.organizationId = :orgId AND a.status = 'completed' " +
           "AND a.completedAt > :since ORDER BY a.completedAt DESC")
    List<AssistantAction> findRecentlyCompleted(@Param("orgId") UUID organizationId,
                                                 @Param("since") Instant since);

    /**
     * Count pending actions in a conversation.
     */
    long countByConversationIdAndStatus(UUID conversationId, String status);

    /**
     * Count actions by status for an organization.
     */
    long countByOrganizationIdAndStatus(UUID organizationId, String status);

    /**
     * Find actions requiring confirmation.
     */
    @Query("SELECT a FROM AssistantAction a WHERE a.organizationId = :orgId " +
           "AND a.requiresConfirmation = true AND a.status = 'pending' " +
           "ORDER BY a.createdAt ASC")
    List<AssistantAction> findActionsAwaitingConfirmation(@Param("orgId") UUID organizationId);

    /**
     * Find failed actions.
     */
    @Query("SELECT a FROM AssistantAction a WHERE a.organizationId = :orgId AND a.status = 'failed' " +
           "ORDER BY a.createdAt DESC")
    List<AssistantAction> findFailedActions(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Delete old completed/cancelled/failed actions.
     */
    @Query("DELETE FROM AssistantAction a WHERE a.status IN ('completed', 'cancelled', 'failed') " +
           "AND a.createdAt < :cutoff")
    int deleteOldActions(@Param("cutoff") Instant cutoff);
}
