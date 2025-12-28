package com.growlyt.module.localseo.repository;

import com.growlyt.module.localseo.entity.NapAuditResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for NAP Audit Result operations.
 */
@Repository
public interface NapAuditResultRepository extends JpaRepository<NapAuditResult, UUID> {

    Page<NapAuditResult> findByOrganizationIdOrderByAuditDateDesc(UUID organizationId, Pageable pageable);

    @Query("SELECT n FROM NapAuditResult n WHERE n.organizationId = :orgId ORDER BY n.auditDate DESC LIMIT 1")
    Optional<NapAuditResult> findLatestByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT n FROM NapAuditResult n WHERE n.gbpProfileId = :profileId ORDER BY n.auditDate DESC LIMIT 1")
    Optional<NapAuditResult> findLatestByGbpProfileId(@Param("profileId") UUID gbpProfileId);

    @Query("SELECT COUNT(n) FROM NapAuditResult n WHERE n.organizationId = :orgId")
    long countByOrganizationId(@Param("orgId") UUID organizationId);
}
