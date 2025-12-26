package com.growlyt.module.content.repository;

import com.growlyt.module.content.entity.KeywordCluster;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface KeywordClusterRepository extends JpaRepository<KeywordCluster, UUID> {

    // Find by organization
    List<KeywordCluster> findByOrganizationIdOrderByTotalSearchVolumeDesc(UUID organizationId);

    Page<KeywordCluster> findByOrganizationId(UUID organizationId, Pageable pageable);

    Page<KeywordCluster> findByOrganizationIdOrderByTotalSearchVolumeDesc(UUID organizationId, Pageable pageable);

    // Find by status
    List<KeywordCluster> findByOrganizationIdAndStatusOrderByTotalSearchVolumeDesc(UUID organizationId, String status);

    // Find by ID and org
    Optional<KeywordCluster> findByIdAndOrganizationId(UUID id, UUID organizationId);

    // Find by slug
    Optional<KeywordCluster> findByOrganizationIdAndSlug(UUID organizationId, String slug);

    // Check slug uniqueness
    boolean existsByOrganizationIdAndSlug(UUID organizationId, String slug);

    // Count
    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndStatus(UUID organizationId, String status);

    // Search
    @Query("SELECT c FROM KeywordCluster c WHERE c.organization.id = :orgId " +
           "AND LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<KeywordCluster> searchByName(@Param("orgId") UUID organizationId, @Param("search") String search);

    // Find clusters with highest volume
    @Query("SELECT c FROM KeywordCluster c WHERE c.organization.id = :orgId " +
           "ORDER BY c.totalSearchVolume DESC")
    List<KeywordCluster> findTopByVolume(@Param("orgId") UUID organizationId, Pageable pageable);

    // Find clusters needing content
    @Query("SELECT c FROM KeywordCluster c WHERE c.organization.id = :orgId " +
           "AND c.pillarArticle IS NULL " +
           "ORDER BY c.totalSearchVolume DESC")
    List<KeywordCluster> findClustersNeedingPillarContent(@Param("orgId") UUID organizationId);
}
