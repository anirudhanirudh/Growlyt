package com.growlyt.module.reporting.repository;

import com.growlyt.module.reporting.entity.AttributionModel;
import com.growlyt.module.reporting.entity.RevenueAttribution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface RevenueAttributionRepository extends JpaRepository<RevenueAttribution, UUID> {

    Page<RevenueAttribution> findByOrganizationId(UUID organizationId, Pageable pageable);

    List<RevenueAttribution> findByLeadId(UUID leadId);

    List<RevenueAttribution> findByFirstTouchContentId(UUID contentId);

    List<RevenueAttribution> findByLastTouchContentId(UUID contentId);

    @Query("SELECT r FROM RevenueAttribution r WHERE r.organizationId = :orgId AND r.dealClosedAt BETWEEN :startDate AND :endDate ORDER BY r.dealClosedAt DESC")
    List<RevenueAttribution> findByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    @Query("SELECT COALESCE(SUM(r.dealValue), 0) FROM RevenueAttribution r WHERE r.organizationId = :orgId AND r.dealClosedAt BETWEEN :startDate AND :endDate")
    BigDecimal sumRevenueByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    @Query("SELECT COUNT(r) FROM RevenueAttribution r WHERE r.organizationId = :orgId AND r.dealClosedAt BETWEEN :startDate AND :endDate")
    long countDealsByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    @Query("SELECT AVG(r.dealValue) FROM RevenueAttribution r WHERE r.organizationId = :orgId AND r.dealClosedAt BETWEEN :startDate AND :endDate")
    BigDecimal avgDealValueByDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate);

    @Query("SELECT r.firstTouchContentId, COALESCE(SUM(r.dealValue), 0) FROM RevenueAttribution r WHERE r.organizationId = :orgId AND r.dealClosedAt BETWEEN :startDate AND :endDate AND r.firstTouchContentId IS NOT NULL GROUP BY r.firstTouchContentId ORDER BY SUM(r.dealValue) DESC")
    List<Object[]> sumRevenueByFirstTouchContent(
            @Param("orgId") UUID organizationId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            Pageable pageable);

    @Query("SELECT r FROM RevenueAttribution r WHERE r.organizationId = :orgId AND r.attributionModel = :model ORDER BY r.dealClosedAt DESC")
    Page<RevenueAttribution> findByAttributionModel(
            @Param("orgId") UUID organizationId,
            @Param("model") AttributionModel model,
            Pageable pageable);
}
