package com.growlyt.module.video.repository;

import com.growlyt.module.video.entity.AiVideoProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiVideoProviderRepository extends JpaRepository<AiVideoProvider, UUID> {

    /**
     * Find all providers for an organization (including system-wide providers).
     */
    @Query("SELECT p FROM AiVideoProvider p WHERE p.organization.id = :orgId OR p.organization IS NULL ORDER BY p.priority ASC")
    List<AiVideoProvider> findByOrganizationIdOrGlobal(@Param("orgId") UUID organizationId);

    /**
     * Find enabled providers by type and tier.
     */
    @Query("SELECT p FROM AiVideoProvider p WHERE p.providerType = :type AND p.tier = :tier " +
            "AND p.isEnabled = true AND (p.organization.id = :orgId OR p.organization IS NULL) " +
            "ORDER BY p.priority ASC")
    List<AiVideoProvider> findEnabledByTypeAndTier(
            @Param("orgId") UUID organizationId,
            @Param("type") String providerType,
            @Param("tier") String tier);

    /**
     * Find enabled providers by type.
     */
    @Query("SELECT p FROM AiVideoProvider p WHERE p.providerType = :type " +
            "AND p.isEnabled = true AND (p.organization.id = :orgId OR p.organization IS NULL) " +
            "ORDER BY p.priority ASC")
    List<AiVideoProvider> findEnabledByType(
            @Param("orgId") UUID organizationId,
            @Param("type") String providerType);

    /**
     * Find provider by code for organization.
     */
    @Query("SELECT p FROM AiVideoProvider p WHERE p.providerCode = :code " +
            "AND (p.organization.id = :orgId OR p.organization IS NULL)")
    Optional<AiVideoProvider> findByCodeAndOrganization(
            @Param("orgId") UUID organizationId,
            @Param("code") String providerCode);

    /**
     * Find all global (system-wide) providers.
     */
    @Query("SELECT p FROM AiVideoProvider p WHERE p.organization IS NULL ORDER BY p.providerType, p.priority")
    List<AiVideoProvider> findAllGlobal();

    /**
     * Find organization-specific providers.
     */
    List<AiVideoProvider> findByOrganizationIdOrderByPriorityAsc(UUID organizationId);

    /**
     * Find the best available provider for a type.
     */
    @Query("SELECT p FROM AiVideoProvider p WHERE p.providerType = :type " +
            "AND p.isEnabled = true AND p.healthStatus != 'UNHEALTHY' " +
            "AND (p.organization.id = :orgId OR p.organization IS NULL) " +
            "ORDER BY p.priority ASC, p.qualityScore DESC")
    List<AiVideoProvider> findBestAvailableByType(
            @Param("orgId") UUID organizationId,
            @Param("type") String providerType);

    /**
     * Find fallback providers.
     */
    @Query("SELECT p FROM AiVideoProvider p WHERE p.isFallback = true " +
            "AND p.providerType = :type AND p.isEnabled = true " +
            "AND (p.organization.id = :orgId OR p.organization IS NULL)")
    List<AiVideoProvider> findFallbacksByType(
            @Param("orgId") UUID organizationId,
            @Param("type") String providerType);

    /**
     * Check if provider code exists for organization.
     */
    boolean existsByProviderCodeAndOrganizationId(String providerCode, UUID organizationId);
}
