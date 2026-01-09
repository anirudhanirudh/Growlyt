package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.HashtagResearch;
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
 * Repository for HashtagResearch entity.
 */
@Repository
public interface HashtagResearchRepository extends JpaRepository<HashtagResearch, UUID> {

    List<HashtagResearch> findByOrganizationId(UUID organizationId);

    Page<HashtagResearch> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<HashtagResearch> findByOrganizationIdAndHashtagAndPlatform(
            UUID organizationId, String hashtag, String platform);

    List<HashtagResearch> findByOrganizationIdAndPlatform(UUID organizationId, String platform);

    @Query("SELECT hr FROM HashtagResearch hr WHERE hr.organizationId = :organizationId " +
            "AND hr.trending = true ORDER BY hr.trendingScore DESC")
    List<HashtagResearch> findTrendingByOrganizationId(@Param("organizationId") UUID organizationId);

    @Query("SELECT hr FROM HashtagResearch hr WHERE hr.organizationId = :organizationId " +
            "AND hr.platform = :platform AND hr.trending = true ORDER BY hr.trendingScore DESC")
    List<HashtagResearch> findTrendingByOrganizationIdAndPlatform(
            @Param("organizationId") UUID organizationId,
            @Param("platform") String platform);

    @Query("SELECT hr FROM HashtagResearch hr WHERE hr.organizationId = :organizationId " +
            "AND hr.category = :category ORDER BY hr.postCount DESC")
    List<HashtagResearch> findByOrganizationIdAndCategory(
            @Param("organizationId") UUID organizationId,
            @Param("category") String category);

    @Query("SELECT hr FROM HashtagResearch hr WHERE hr.organizationId = :organizationId " +
            "AND LOWER(hr.hashtag) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<HashtagResearch> searchByHashtag(
            @Param("organizationId") UUID organizationId,
            @Param("query") String query);

    @Query("SELECT DISTINCT hr.category FROM HashtagResearch hr WHERE hr.organizationId = :organizationId " +
            "AND hr.category IS NOT NULL")
    List<String> findDistinctCategoriesByOrganizationId(@Param("organizationId") UUID organizationId);

    boolean existsByOrganizationIdAndHashtagAndPlatform(UUID organizationId, String hashtag, String platform);
}
