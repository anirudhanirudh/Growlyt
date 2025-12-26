package com.growlyt.module.content.repository;

import com.growlyt.module.content.entity.Keyword;
import com.growlyt.module.content.entity.KeywordPriority;
import com.growlyt.module.content.entity.SearchIntent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface KeywordRepository extends JpaRepository<Keyword, UUID> {

    // Find by organization
    Page<Keyword> findByOrganizationIdOrderBySearchVolumeDesc(UUID organizationId, Pageable pageable);

    List<Keyword> findByOrganizationId(UUID organizationId);

    // Find by cluster
    List<Keyword> findByClusterIdOrderBySearchVolumeDesc(UUID clusterId);

    Page<Keyword> findByClusterId(UUID clusterId, Pageable pageable);

    // Find tracked keywords
    List<Keyword> findByOrganizationIdAndIsTrackedTrueOrderBySearchVolumeDesc(UUID organizationId);

    Page<Keyword> findByOrganizationIdAndIsTrackedTrue(UUID organizationId, Pageable pageable);

    // Find by priority
    List<Keyword> findByOrganizationIdAndPriorityOrderBySearchVolumeDesc(UUID organizationId, KeywordPriority priority);

    Page<Keyword> findByOrganizationIdAndPriority(UUID organizationId, KeywordPriority priority, Pageable pageable);

    // Find by intent
    List<Keyword> findByOrganizationIdAndSearchIntentOrderBySearchVolumeDesc(UUID organizationId, SearchIntent intent);

    Page<Keyword> findByOrganizationIdAndSearchIntent(UUID organizationId, SearchIntent intent, Pageable pageable);

    // Search
    @Query("SELECT k FROM Keyword k WHERE k.organization.id = :orgId " +
           "AND LOWER(k.keyword) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Keyword> searchByKeyword(@Param("orgId") UUID organizationId, @Param("search") String search, Pageable pageable);

    // Find quick wins
    @Query("SELECT k FROM Keyword k WHERE k.organization.id = :orgId " +
           "AND k.keywordDifficulty <= 30 " +
           "AND (k.searchIntent = 'COMMERCIAL' OR k.searchIntent = 'TRANSACTIONAL') " +
           "ORDER BY k.searchVolume DESC")
    List<Keyword> findQuickWins(@Param("orgId") UUID organizationId);

    // Find unclustered keywords
    @Query("SELECT k FROM Keyword k WHERE k.organization.id = :orgId AND k.cluster IS NULL")
    List<Keyword> findUnclusteredKeywords(@Param("orgId") UUID organizationId);

    // Find keywords without content
    @Query("SELECT k FROM Keyword k WHERE k.organization.id = :orgId AND k.targetArticle IS NULL")
    List<Keyword> findKeywordsWithoutContent(@Param("orgId") UUID organizationId);

    // Check uniqueness
    boolean existsByOrganizationIdAndKeyword(UUID organizationId, String keyword);

    Optional<Keyword> findByOrganizationIdAndKeyword(UUID organizationId, String keyword);

    // Count by organization
    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndIsTrackedTrue(UUID organizationId);

    long countByOrganizationIdAndPriority(UUID organizationId, KeywordPriority priority);

    // Bulk update cluster
    @Modifying
    @Query("UPDATE Keyword k SET k.cluster.id = :clusterId WHERE k.id IN :keywordIds")
    int updateCluster(@Param("clusterId") UUID clusterId, @Param("keywordIds") List<UUID> keywordIds);

    // Find primary keywords by cluster
    Optional<Keyword> findByClusterIdAndIsPrimaryTrue(UUID clusterId);

    // Advanced filtering
    @Query("SELECT k FROM Keyword k WHERE k.organization.id = :orgId " +
           "AND (:clusterId IS NULL OR k.cluster.id = :clusterId) " +
           "AND (:priority IS NULL OR k.priority = :priority) " +
           "AND (:intent IS NULL OR k.searchIntent = :intent) " +
           "AND (:tracked IS NULL OR k.isTracked = :tracked) " +
           "ORDER BY k.searchVolume DESC")
    Page<Keyword> findWithFilters(
            @Param("orgId") UUID organizationId,
            @Param("clusterId") UUID clusterId,
            @Param("priority") KeywordPriority priority,
            @Param("intent") SearchIntent intent,
            @Param("tracked") Boolean tracked,
            Pageable pageable);
}
