package com.growlyt.module.sales.repository;

import com.growlyt.module.sales.entity.LeadImport;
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
 * Repository for LeadImport entity.
 */
@Repository
public interface LeadImportRepository extends JpaRepository<LeadImport, UUID> {

    Page<LeadImport> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<LeadImport> findByIdAndOrganizationId(UUID id, UUID organizationId);

    @Query("SELECT i FROM LeadImport i WHERE i.organization.id = :orgId " +
            "AND i.status IN ('PENDING', 'PROCESSING', 'VALIDATING', 'ENRICHING') " +
            "ORDER BY i.createdAt ASC")
    List<LeadImport> findActiveImports(@Param("orgId") UUID organizationId);

    @Query("SELECT i FROM LeadImport i WHERE i.status IN ('PENDING', 'PROCESSING') " +
            "ORDER BY i.createdAt ASC")
    List<LeadImport> findImportsToProcess();
}
