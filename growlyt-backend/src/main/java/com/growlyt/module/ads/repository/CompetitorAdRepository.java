package com.growlyt.module.ads.repository;

import com.growlyt.module.ads.entity.CompetitorAd;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CompetitorAdRepository extends JpaRepository<CompetitorAd, UUID> {

    Page<CompetitorAd> findByOrganizationId(UUID organizationId, Pageable pageable);

    Page<CompetitorAd> findByOrganizationIdAndIsActiveTrue(UUID organizationId, Pageable pageable);

    List<CompetitorAd> findByCompetitorId(UUID competitorId);

    List<CompetitorAd> findByCompetitorIdAndIsActiveTrue(UUID competitorId);

    @Query("SELECT c FROM CompetitorAd c WHERE c.organization.id = :orgId " +
           "AND (:platform IS NULL OR c.platform = :platform) " +
           "AND (:competitorId IS NULL OR c.competitor.id = :competitorId) " +
           "AND (:activeOnly = false OR c.isActive = true)")
    Page<CompetitorAd> findWithFilters(
        @Param("orgId") UUID organizationId,
        @Param("platform") String platform,
        @Param("competitorId") UUID competitorId,
        @Param("activeOnly") boolean activeOnly,
        Pageable pageable);

    @Query("SELECT c.themes, COUNT(c) FROM CompetitorAd c " +
           "WHERE c.organization.id = :orgId AND c.isActive = true " +
           "GROUP BY c.themes")
    List<Object[]> getThemeDistribution(@Param("orgId") UUID organizationId);

    long countByOrganizationIdAndIsActiveTrue(UUID organizationId);

    @Query("SELECT COUNT(DISTINCT c.competitor.id) FROM CompetitorAd c WHERE c.organization.id = :orgId")
    long countDistinctCompetitorsByOrganizationId(@Param("orgId") UUID organizationId);
}
