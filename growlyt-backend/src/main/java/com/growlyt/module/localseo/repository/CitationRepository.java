package com.growlyt.module.localseo.repository;

import com.growlyt.module.localseo.entity.Citation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Citation operations.
 */
@Repository
public interface CitationRepository extends JpaRepository<Citation, UUID>, JpaSpecificationExecutor<Citation> {

    Page<Citation> findByOrganizationIdOrderByDirectoryNameAsc(UUID organizationId, Pageable pageable);

    Optional<Citation> findByOrganizationIdAndId(UUID organizationId, UUID id);

    Optional<Citation> findByOrganizationIdAndDirectoryDomain(UUID organizationId, String directoryDomain);

    List<Citation> findByOrganizationIdAndStatusOrderByDirectoryNameAsc(UUID organizationId, String status);

    @Query("SELECT c FROM Citation c WHERE c.organizationId = :orgId AND c.napMatchScore < 100 ORDER BY c.napMatchScore ASC")
    List<Citation> findInconsistentCitations(@Param("orgId") UUID organizationId);

    @Query("SELECT c FROM Citation c WHERE c.organizationId = :orgId AND c.status = 'live' ORDER BY c.directoryName ASC")
    List<Citation> findLiveCitations(@Param("orgId") UUID organizationId);

    @Query("SELECT AVG(c.napMatchScore) FROM Citation c WHERE c.organizationId = :orgId AND c.napMatchScore IS NOT NULL")
    Double getAverageNapScore(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(c) FROM Citation c WHERE c.organizationId = :orgId")
    long countByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(c) FROM Citation c WHERE c.organizationId = :orgId AND c.status = 'live'")
    long countLiveCitations(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(c) FROM Citation c WHERE c.organizationId = :orgId AND c.napMatchScore = 100")
    long countConsistentCitations(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(c) FROM Citation c WHERE c.organizationId = :orgId AND c.napMatchScore IS NOT NULL AND c.napMatchScore < 100")
    long countInconsistentCitations(@Param("orgId") UUID organizationId);

    @Query("SELECT c.status, COUNT(c) FROM Citation c WHERE c.organizationId = :orgId GROUP BY c.status")
    List<Object[]> countByStatus(@Param("orgId") UUID organizationId);

    boolean existsByOrganizationIdAndDirectoryDomain(UUID organizationId, String directoryDomain);
}
