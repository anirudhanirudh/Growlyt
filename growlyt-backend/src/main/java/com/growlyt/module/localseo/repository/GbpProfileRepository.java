package com.growlyt.module.localseo.repository;

import com.growlyt.module.localseo.entity.GbpProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for GBP Profile operations.
 */
@Repository
public interface GbpProfileRepository extends JpaRepository<GbpProfile, UUID> {

    List<GbpProfile> findByOrganizationIdOrderByBusinessNameAsc(UUID organizationId);

    Optional<GbpProfile> findByOrganizationIdAndId(UUID organizationId, UUID id);

    Optional<GbpProfile> findByGoogleLocationId(String googleLocationId);

    @Query("SELECT g FROM GbpProfile g WHERE g.organizationId = :orgId AND g.verificationStatus = :status")
    List<GbpProfile> findByOrganizationIdAndVerificationStatus(
            @Param("orgId") UUID organizationId,
            @Param("status") String verificationStatus);

    @Query("SELECT COUNT(g) FROM GbpProfile g WHERE g.organizationId = :orgId")
    long countByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT AVG(g.optimizationScore) FROM GbpProfile g WHERE g.organizationId = :orgId")
    Double getAverageOptimizationScore(@Param("orgId") UUID organizationId);

    boolean existsByOrganizationIdAndBusinessName(UUID organizationId, String businessName);
}
