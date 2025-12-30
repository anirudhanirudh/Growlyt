package com.growlyt.module.assistant.repository;

import com.growlyt.module.assistant.entity.AssistantContext;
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
 * Repository for AI assistant context memory.
 */
@Repository
public interface AssistantContextRepository extends JpaRepository<AssistantContext, UUID> {

    /**
     * Find context by organization, type, and key.
     */
    Optional<AssistantContext> findByOrganizationIdAndContextTypeAndContextKey(
            UUID organizationId, String contextType, String contextKey);

    /**
     * Find all active context for an organization.
     */
    @Query("SELECT c FROM AssistantContext c WHERE c.organizationId = :orgId AND c.isActive = true " +
           "AND (c.expiresAt IS NULL OR c.expiresAt > :now) ORDER BY c.confidence DESC")
    List<AssistantContext> findActiveContext(@Param("orgId") UUID organizationId, @Param("now") Instant now);

    /**
     * Find context by type.
     */
    @Query("SELECT c FROM AssistantContext c WHERE c.organizationId = :orgId AND c.contextType = :type " +
           "AND c.isActive = true AND (c.expiresAt IS NULL OR c.expiresAt > :now)")
    List<AssistantContext> findByType(@Param("orgId") UUID organizationId,
                                       @Param("type") String type,
                                       @Param("now") Instant now);

    /**
     * Find business info context.
     */
    @Query("SELECT c FROM AssistantContext c WHERE c.organizationId = :orgId " +
           "AND c.contextType = 'business_info' AND c.isActive = true " +
           "ORDER BY c.confidence DESC")
    List<AssistantContext> findBusinessInfo(@Param("orgId") UUID organizationId);

    /**
     * Find preference context.
     */
    @Query("SELECT c FROM AssistantContext c WHERE c.organizationId = :orgId " +
           "AND c.contextType = 'preference' AND c.isActive = true " +
           "ORDER BY c.updatedAt DESC")
    List<AssistantContext> findPreferences(@Param("orgId") UUID organizationId);

    /**
     * Find context by source.
     */
    List<AssistantContext> findByOrganizationIdAndSourceAndIsActiveTrue(UUID organizationId, String source);

    /**
     * Find expired context entries.
     */
    @Query("SELECT c FROM AssistantContext c WHERE c.expiresAt IS NOT NULL AND c.expiresAt < :now")
    List<AssistantContext> findExpiredContext(@Param("now") Instant now);

    /**
     * Deactivate expired context.
     */
    @Modifying
    @Query("UPDATE AssistantContext c SET c.isActive = false WHERE c.expiresAt IS NOT NULL AND c.expiresAt < :now")
    int deactivateExpiredContext(@Param("now") Instant now);

    /**
     * Delete all context for an organization.
     */
    void deleteByOrganizationId(UUID organizationId);

    /**
     * Count active context entries.
     */
    @Query("SELECT COUNT(c) FROM AssistantContext c WHERE c.organizationId = :orgId " +
           "AND c.isActive = true AND (c.expiresAt IS NULL OR c.expiresAt > :now)")
    long countActiveContext(@Param("orgId") UUID organizationId, @Param("now") Instant now);
}
