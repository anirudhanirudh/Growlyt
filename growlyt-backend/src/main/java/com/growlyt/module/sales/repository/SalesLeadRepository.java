package com.growlyt.module.sales.repository;

import com.growlyt.module.sales.entity.SalesLead;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SalesLead entity.
 */
@Repository
public interface SalesLeadRepository extends JpaRepository<SalesLead, UUID> {

    Page<SalesLead> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<SalesLead> findByIdAndOrganizationId(UUID id, UUID organizationId);

    Optional<SalesLead> findByEmailAndOrganizationId(String email, UUID organizationId);

    boolean existsByEmailAndOrganizationId(String email, UUID organizationId);

    @Query("SELECT s FROM SalesLead s WHERE s.organization.id = :orgId AND s.status = :status")
    Page<SalesLead> findByOrganizationIdAndStatus(
            @Param("orgId") UUID organizationId,
            @Param("status") String status,
            Pageable pageable);

    @Query("SELECT s FROM SalesLead s WHERE s.organization.id = :orgId AND s.priority = :priority")
    Page<SalesLead> findByOrganizationIdAndPriority(
            @Param("orgId") UUID organizationId,
            @Param("priority") String priority,
            Pageable pageable);

    @Query("SELECT s FROM SalesLead s WHERE s.organization.id = :orgId " +
            "AND (:status IS NULL OR s.status = :status) " +
            "AND (:priority IS NULL OR s.priority = :priority) " +
            "AND (:emailValidation IS NULL OR s.emailValidation = :emailValidation)")
    Page<SalesLead> findWithFilters(
            @Param("orgId") UUID organizationId,
            @Param("status") String status,
            @Param("priority") String priority,
            @Param("emailValidation") String emailValidation,
            Pageable pageable);

    @Query("SELECT s FROM SalesLead s WHERE s.organization.id = :orgId " +
            "AND s.priority = 'HOT' AND s.status IN ('NEW', 'VALIDATED', 'ENRICHED', 'QUEUED') " +
            "ORDER BY s.totalScore DESC")
    List<SalesLead> findHotLeadsReadyToCall(@Param("orgId") UUID organizationId, Pageable pageable);

    @Query("SELECT s FROM SalesLead s WHERE s.organization.id = :orgId " +
            "AND s.emailValidation = 'PENDING'")
    List<SalesLead> findPendingValidation(@Param("orgId") UUID organizationId);

    @Query("SELECT s FROM SalesLead s WHERE s.organization.id = :orgId " +
            "AND s.enrichmentStatus = 'PENDING' AND s.emailValidation = 'VALID'")
    List<SalesLead> findPendingEnrichment(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(s) FROM SalesLead s WHERE s.organization.id = :orgId AND s.status = :status")
    long countByOrganizationIdAndStatus(@Param("orgId") UUID organizationId, @Param("status") String status);

    @Query("SELECT COUNT(s) FROM SalesLead s WHERE s.organization.id = :orgId " +
            "AND s.createdAt >= :since")
    long countImportedSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT COUNT(s) FROM SalesLead s WHERE s.organization.id = :orgId " +
            "AND s.emailValidation = 'VALID' AND s.statusChangedAt >= :since")
    long countValidatedSince(@Param("orgId") UUID organizationId, @Param("since") Instant since);

    @Query("SELECT s FROM SalesLead s WHERE s.organization.id = :orgId AND s.phone = :phone")
    List<SalesLead> findByOrganizationIdAndPhone(@Param("orgId") UUID organizationId, @Param("phone") String phone);

    @Query("SELECT s FROM SalesLead s WHERE s.organization.id = :orgId AND s.email = :email")
    List<SalesLead> findByOrganizationIdAndEmail(@Param("orgId") UUID organizationId, @Param("email") String email);
}
