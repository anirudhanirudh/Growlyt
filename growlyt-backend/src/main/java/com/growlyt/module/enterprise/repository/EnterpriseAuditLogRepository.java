package com.growlyt.module.enterprise.repository;

import com.growlyt.module.enterprise.entity.EnterpriseAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface EnterpriseAuditLogRepository extends JpaRepository<EnterpriseAuditLog, UUID>, JpaSpecificationExecutor<EnterpriseAuditLog> {

    Page<EnterpriseAuditLog> findByOrganization_IdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    Page<EnterpriseAuditLog> findByOrganization_IdAndUser_IdOrderByCreatedAtDesc(UUID organizationId, UUID userId, Pageable pageable);

    Page<EnterpriseAuditLog> findByOrganization_IdAndActionOrderByCreatedAtDesc(UUID organizationId, String action, Pageable pageable);

    @Query("SELECT DISTINCT al.action FROM EnterpriseAuditLog al WHERE al.organization.id = :orgId")
    List<String> findDistinctActionsByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT DISTINCT al.resourceType FROM EnterpriseAuditLog al WHERE al.organization.id = :orgId")
    List<String> findDistinctResourceTypesByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT al FROM EnterpriseAuditLog al WHERE al.organization.id = :orgId AND al.createdAt BETWEEN :startDate AND :endDate ORDER BY al.createdAt DESC")
    Page<EnterpriseAuditLog> findByOrganizationIdAndDateRange(
            @Param("orgId") UUID organizationId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            Pageable pageable
    );

    @Query("SELECT al FROM EnterpriseAuditLog al WHERE al.organization.id = :orgId AND al.success = false ORDER BY al.createdAt DESC")
    Page<EnterpriseAuditLog> findFailedByOrganizationId(@Param("orgId") UUID organizationId, Pageable pageable);

    @Query("SELECT al FROM EnterpriseAuditLog al WHERE al.resourceType = :type AND al.resourceId = :resourceId ORDER BY al.createdAt DESC")
    List<EnterpriseAuditLog> findByResource(@Param("type") String resourceType, @Param("resourceId") UUID resourceId);

    long countByOrganization_Id(UUID organizationId);

    long countByOrganization_IdAndSuccessFalse(UUID organizationId);

    @Modifying
    @Query("DELETE FROM EnterpriseAuditLog al WHERE al.organization.id = :orgId AND al.createdAt < :cutoffDate")
    int deleteOldLogs(@Param("orgId") UUID organizationId, @Param("cutoffDate") Instant cutoffDate);
}
