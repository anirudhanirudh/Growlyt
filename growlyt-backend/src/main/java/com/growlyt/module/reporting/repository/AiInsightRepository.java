package com.growlyt.module.reporting.repository;

import com.growlyt.module.reporting.entity.AiInsight;
import com.growlyt.module.reporting.entity.InsightCategory;
import com.growlyt.module.reporting.entity.InsightType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface AiInsightRepository extends JpaRepository<AiInsight, UUID> {

    @Query("SELECT i FROM AiInsight i WHERE i.organizationId = :orgId AND i.isDismissed = false AND (i.expiresAt IS NULL OR i.expiresAt > :now) ORDER BY i.priority DESC, i.createdAt DESC")
    List<AiInsight> findActiveInsights(@Param("orgId") UUID organizationId, @Param("now") Instant now, Pageable pageable);

    @Query("SELECT i FROM AiInsight i WHERE i.organizationId = :orgId AND i.insightCategory = :category AND i.isDismissed = false AND (i.expiresAt IS NULL OR i.expiresAt > :now) ORDER BY i.priority DESC")
    List<AiInsight> findByCategory(
            @Param("orgId") UUID organizationId,
            @Param("category") InsightCategory category,
            @Param("now") Instant now,
            Pageable pageable);

    @Query("SELECT i FROM AiInsight i WHERE i.organizationId = :orgId AND i.insightType = :type AND i.isDismissed = false AND (i.expiresAt IS NULL OR i.expiresAt > :now) ORDER BY i.priority DESC")
    List<AiInsight> findByType(
            @Param("orgId") UUID organizationId,
            @Param("type") InsightType type,
            @Param("now") Instant now,
            Pageable pageable);

    @Query("SELECT i FROM AiInsight i WHERE i.relatedEntityType = :entityType AND i.relatedEntityId = :entityId AND i.isDismissed = false")
    List<AiInsight> findByRelatedEntity(
            @Param("entityType") String entityType,
            @Param("entityId") UUID entityId);

    @Modifying
    @Query("UPDATE AiInsight i SET i.isDismissed = true, i.dismissedAt = :now, i.dismissedBy = :userId WHERE i.id = :id")
    int dismissInsight(@Param("id") UUID id, @Param("userId") UUID userId, @Param("now") Instant now);

    @Modifying
    @Query("DELETE FROM AiInsight i WHERE i.expiresAt < :now")
    int deleteExpiredInsights(@Param("now") Instant now);

    long countByOrganizationIdAndIsDismissedFalse(UUID organizationId);
}
