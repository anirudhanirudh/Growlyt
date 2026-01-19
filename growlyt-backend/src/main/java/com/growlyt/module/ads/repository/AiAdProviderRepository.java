package com.growlyt.module.ads.repository;

import com.growlyt.module.ads.entity.AiAdProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiAdProviderRepository extends JpaRepository<AiAdProvider, UUID> {

    // Find system-wide providers (organization is null)
    @Query("SELECT p FROM AiAdProvider p WHERE p.organization IS NULL AND p.isEnabled = true ORDER BY p.priority")
    List<AiAdProvider> findSystemProviders();

    // Find organization-specific providers
    List<AiAdProvider> findByOrganizationIdAndIsEnabledTrue(UUID organizationId);

    // Find providers by type
    @Query("SELECT p FROM AiAdProvider p WHERE p.providerType = :type " +
           "AND (p.organization IS NULL OR p.organization.id = :orgId) " +
           "AND p.isEnabled = true ORDER BY p.priority")
    List<AiAdProvider> findByTypeForOrganization(
        @Param("type") String type,
        @Param("orgId") UUID organizationId);

    // Find specific provider
    Optional<AiAdProvider> findByProviderCode(String providerCode);

    @Query("SELECT p FROM AiAdProvider p WHERE p.providerCode = :code " +
           "AND (p.organization IS NULL OR p.organization.id = :orgId)")
    Optional<AiAdProvider> findByProviderCodeForOrganization(
        @Param("code") String providerCode,
        @Param("orgId") UUID organizationId);

    // Find best provider for type (enabled, healthy, highest priority)
    @Query("SELECT p FROM AiAdProvider p WHERE p.providerType = :type " +
           "AND (p.organization IS NULL OR p.organization.id = :orgId) " +
           "AND p.isEnabled = true AND p.healthStatus != 'UNHEALTHY' " +
           "ORDER BY p.priority LIMIT 1")
    Optional<AiAdProvider> findBestProviderByType(
        @Param("type") String type,
        @Param("orgId") UUID organizationId);

    // Find free providers by type
    @Query("SELECT p FROM AiAdProvider p WHERE p.providerType = :type " +
           "AND p.tier = 'FREE' AND p.isEnabled = true " +
           "AND (p.organization IS NULL OR p.organization.id = :orgId) " +
           "ORDER BY p.priority")
    List<AiAdProvider> findFreeProvidersByType(
        @Param("type") String type,
        @Param("orgId") UUID organizationId);
}
