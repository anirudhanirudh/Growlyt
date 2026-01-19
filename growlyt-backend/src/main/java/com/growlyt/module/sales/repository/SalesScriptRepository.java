package com.growlyt.module.sales.repository;

import com.growlyt.module.sales.entity.SalesScript;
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
 * Repository for SalesScript entity.
 */
@Repository
public interface SalesScriptRepository extends JpaRepository<SalesScript, UUID> {

    Page<SalesScript> findByOrganizationId(UUID organizationId, Pageable pageable);

    List<SalesScript> findByOrganizationIdAndIsActiveTrue(UUID organizationId);

    Optional<SalesScript> findByIdAndOrganizationId(UUID id, UUID organizationId);

    Optional<SalesScript> findByOrganizationIdAndIsDefaultTrue(UUID organizationId);

    @Query("SELECT s FROM SalesScript s WHERE s.organization.id = :orgId AND s.scriptType = :type AND s.isActive = true")
    List<SalesScript> findByOrganizationIdAndScriptType(
            @Param("orgId") UUID organizationId,
            @Param("type") String scriptType);

    @Query("SELECT s FROM SalesScript s WHERE s.organization.id = :orgId AND s.isActive = true " +
            "ORDER BY s.meetingConversionRate DESC NULLS LAST")
    List<SalesScript> findActiveScriptsByPerformance(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(s) FROM SalesScript s WHERE s.organization.id = :orgId AND s.isActive = true")
    long countActiveScripts(@Param("orgId") UUID organizationId);
}
