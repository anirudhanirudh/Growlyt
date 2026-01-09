package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ContentIdea;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ContentIdea entity.
 */
@Repository
public interface ContentIdeaRepository extends JpaRepository<ContentIdea, UUID> {

    List<ContentIdea> findByOrganizationId(UUID organizationId);

    Page<ContentIdea> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<ContentIdea> findByOrganizationIdAndId(UUID organizationId, UUID id);

    List<ContentIdea> findByOrganizationIdAndInfluencerProfileId(UUID organizationId, UUID influencerProfileId);

    Page<ContentIdea> findByOrganizationIdAndInfluencerProfileId(
            UUID organizationId, UUID influencerProfileId, Pageable pageable);

    @Query("SELECT ci FROM ContentIdea ci WHERE ci.organizationId = :organizationId " +
            "AND ci.status = :status ORDER BY ci.createdAt DESC")
    List<ContentIdea> findByOrganizationIdAndStatus(
            @Param("organizationId") UUID organizationId,
            @Param("status") String status);

    @Query("SELECT ci FROM ContentIdea ci WHERE ci.organizationId = :organizationId " +
            "AND ci.isTrending = true ORDER BY ci.trendScore DESC")
    List<ContentIdea> findTrendingByOrganizationId(@Param("organizationId") UUID organizationId);

    @Query("SELECT ci FROM ContentIdea ci WHERE ci.organizationId = :organizationId " +
            "AND ci.contentType = :contentType ORDER BY ci.relevanceScore DESC")
    List<ContentIdea> findByOrganizationIdAndContentType(
            @Param("organizationId") UUID organizationId,
            @Param("contentType") String contentType);

    @Query("SELECT ci FROM ContentIdea ci WHERE ci.organizationId = :organizationId " +
            "AND ci.pillar = :pillar ORDER BY ci.relevanceScore DESC")
    List<ContentIdea> findByOrganizationIdAndPillar(
            @Param("organizationId") UUID organizationId,
            @Param("pillar") String pillar);

    @Query("SELECT ci FROM ContentIdea ci WHERE ci.organizationId = :organizationId " +
            "AND ci.source = :source ORDER BY ci.createdAt DESC")
    List<ContentIdea> findByOrganizationIdAndSource(
            @Param("organizationId") UUID organizationId,
            @Param("source") String source);

    @Query("SELECT COUNT(ci) FROM ContentIdea ci WHERE ci.organizationId = :organizationId " +
            "AND ci.status = :status")
    long countByOrganizationIdAndStatus(
            @Param("organizationId") UUID organizationId,
            @Param("status") String status);

    @Query("SELECT DISTINCT ci.pillar FROM ContentIdea ci WHERE ci.organizationId = :organizationId " +
            "AND ci.pillar IS NOT NULL")
    List<String> findDistinctPillarsByOrganizationId(@Param("organizationId") UUID organizationId);
}
