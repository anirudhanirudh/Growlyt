package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.ContentRoi;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ContentRoi entity.
 */
@Repository
public interface ContentRoiRepository extends JpaRepository<ContentRoi, UUID> {

    Optional<ContentRoi> findByOrganization_IdAndArticle_Id(UUID organizationId, UUID articleId);

    List<ContentRoi> findByOrganization_IdOrderByRoiMultiplierDesc(UUID organizationId);

    Page<ContentRoi> findByOrganization_Id(UUID organizationId, Pageable pageable);

    @Query("SELECT cr FROM ContentRoi cr WHERE cr.organization.id = :orgId " +
           "ORDER BY cr.roiMultiplier DESC NULLS LAST")
    List<ContentRoi> findTopPerformers(UUID orgId, Pageable pageable);

    @Query("SELECT cr FROM ContentRoi cr WHERE cr.organization.id = :orgId " +
           "AND cr.roiMultiplier < 1 ORDER BY cr.roiMultiplier ASC NULLS LAST")
    List<ContentRoi> findBottomPerformers(UUID orgId, Pageable pageable);

    @Query("SELECT SUM(cr.totalCost) FROM ContentRoi cr WHERE cr.organization.id = :orgId")
    BigDecimal sumTotalCostByOrganization(UUID orgId);

    @Query("SELECT SUM(cr.revenueAttributed) FROM ContentRoi cr WHERE cr.organization.id = :orgId")
    BigDecimal sumRevenueByOrganization(UUID orgId);

    @Query("SELECT AVG(cr.roiMultiplier) FROM ContentRoi cr WHERE cr.organization.id = :orgId " +
           "AND cr.roiMultiplier IS NOT NULL")
    BigDecimal avgRoiMultiplierByOrganization(UUID orgId);

    @Query("SELECT cr FROM ContentRoi cr WHERE cr.organization.id = :orgId " +
           "AND cr.lastCalculatedAt < :threshold")
    List<ContentRoi> findStaleRoiCalculations(UUID orgId, Instant threshold);

    long countByOrganization_Id(UUID organizationId);
}
