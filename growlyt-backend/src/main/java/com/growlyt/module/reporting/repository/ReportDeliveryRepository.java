package com.growlyt.module.reporting.repository;

import com.growlyt.module.reporting.entity.DeliveryStatus;
import com.growlyt.module.reporting.entity.ReportDelivery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReportDeliveryRepository extends JpaRepository<ReportDelivery, UUID> {

    Page<ReportDelivery> findByOrganizationId(UUID organizationId, Pageable pageable);

    Page<ReportDelivery> findByReportId(UUID reportId, Pageable pageable);

    List<ReportDelivery> findByScheduledReportId(UUID scheduledReportId);

    @Query("SELECT d FROM ReportDelivery d WHERE d.organizationId = :orgId ORDER BY d.generatedAt DESC")
    List<ReportDelivery> findRecentByOrganization(@Param("orgId") UUID organizationId, Pageable pageable);

    @Query("SELECT d FROM ReportDelivery d WHERE d.deliveryStatus = :status AND d.retryCount < 3")
    List<ReportDelivery> findFailedDeliveriesForRetry(@Param("status") DeliveryStatus status);

    @Query("SELECT d FROM ReportDelivery d WHERE d.organizationId = :orgId AND d.generatedAt >= :since ORDER BY d.generatedAt DESC")
    List<ReportDelivery> findSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    long countByOrganizationIdAndDeliveryStatus(UUID organizationId, DeliveryStatus status);

    void deleteByOrganizationIdAndGeneratedAtBefore(UUID organizationId, Instant before);
}
