package com.growlyt.module.assistant.repository;

import com.growlyt.module.assistant.entity.AssistantSuggestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AI assistant suggestions.
 */
@Repository
public interface AssistantSuggestionRepository extends JpaRepository<AssistantSuggestion, UUID> {

    /**
     * Find a suggestion by ID and organization ID.
     */
    Optional<AssistantSuggestion> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /**
     * Find pending suggestions for an organization.
     */
    @Query("SELECT s FROM AssistantSuggestion s WHERE s.organizationId = :orgId AND s.status = 'pending' " +
           "AND (s.expiresAt IS NULL OR s.expiresAt > :now) ORDER BY s.priority DESC, s.createdAt ASC")
    List<AssistantSuggestion> findPendingSuggestions(@Param("orgId") UUID organizationId,
                                                      @Param("now") Instant now);

    /**
     * Find pending suggestions with limit.
     */
    @Query("SELECT s FROM AssistantSuggestion s WHERE s.organizationId = :orgId AND s.status = 'pending' " +
           "AND (s.expiresAt IS NULL OR s.expiresAt > :now) ORDER BY s.priority DESC, s.createdAt ASC")
    List<AssistantSuggestion> findPendingSuggestions(@Param("orgId") UUID organizationId,
                                                      @Param("now") Instant now,
                                                      Pageable pageable);

    /**
     * Find suggestions by category.
     */
    Page<AssistantSuggestion> findByOrganizationIdAndCategoryOrderByCreatedAtDesc(
            UUID organizationId, String category, Pageable pageable);

    /**
     * Find suggestions by type.
     */
    Page<AssistantSuggestion> findByOrganizationIdAndSuggestionTypeOrderByPriorityDesc(
            UUID organizationId, String suggestionType, Pageable pageable);

    /**
     * Find high priority alerts.
     */
    @Query("SELECT s FROM AssistantSuggestion s WHERE s.organizationId = :orgId " +
           "AND s.suggestionType = 'alert' AND s.status = 'pending' AND s.priority >= 75 " +
           "ORDER BY s.priority DESC")
    List<AssistantSuggestion> findHighPriorityAlerts(@Param("orgId") UUID organizationId);

    /**
     * Count pending suggestions.
     */
    @Query("SELECT COUNT(s) FROM AssistantSuggestion s WHERE s.organizationId = :orgId " +
           "AND s.status = 'pending' AND (s.expiresAt IS NULL OR s.expiresAt > :now)")
    long countPendingSuggestions(@Param("orgId") UUID organizationId, @Param("now") Instant now);

    /**
     * Check for duplicate suggestions by trigger.
     */
    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM AssistantSuggestion s " +
           "WHERE s.organizationId = :orgId AND s.triggerType = :triggerType " +
           "AND s.status = 'pending' AND s.createdAt > :since")
    boolean existsRecentSuggestionByTrigger(@Param("orgId") UUID organizationId,
                                             @Param("triggerType") String triggerType,
                                             @Param("since") Instant since);

    /**
     * Expire old pending suggestions.
     */
    @Modifying
    @Query("DELETE FROM AssistantSuggestion s WHERE s.status = 'pending' " +
           "AND (s.expiresAt < :now OR s.createdAt < :oldCutoff)")
    int expireOldSuggestions(@Param("now") Instant now, @Param("oldCutoff") Instant oldCutoff);

    /**
     * Find suggestions by related entity.
     */
    List<AssistantSuggestion> findByRelatedEntityTypeAndRelatedEntityIdOrderByCreatedAtDesc(
            String entityType, UUID entityId);

    /**
     * Delete suggestions for an organization.
     */
    void deleteByOrganizationId(UUID organizationId);
}
