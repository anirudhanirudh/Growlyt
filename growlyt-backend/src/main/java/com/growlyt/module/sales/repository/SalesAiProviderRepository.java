package com.growlyt.module.sales.repository;

import com.growlyt.module.sales.entity.SalesAiProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SalesAiProvider entity.
 */
@Repository
public interface SalesAiProviderRepository extends JpaRepository<SalesAiProvider, UUID> {

    List<SalesAiProvider> findByOrganizationId(UUID organizationId);

    Optional<SalesAiProvider> findByIdAndOrganizationId(UUID id, UUID organizationId);

    @Query("SELECT p FROM SalesAiProvider p WHERE p.organization.id = :orgId " +
            "AND p.providerType = :type AND p.isActive = true")
    List<SalesAiProvider> findByOrganizationIdAndProviderType(
            @Param("orgId") UUID organizationId,
            @Param("type") String providerType);

    @Query("SELECT p FROM SalesAiProvider p WHERE p.organization.id = :orgId " +
            "AND p.providerType = :type AND p.isDefault = true AND p.isActive = true")
    Optional<SalesAiProvider> findDefaultProvider(
            @Param("orgId") UUID organizationId,
            @Param("type") String providerType);

    @Query("SELECT p FROM SalesAiProvider p WHERE p.organization.id = :orgId " +
            "AND p.providerCode = :code AND p.providerType = :type")
    Optional<SalesAiProvider> findByCodeAndType(
            @Param("orgId") UUID organizationId,
            @Param("code") String providerCode,
            @Param("type") String providerType);

    @Query("SELECT p FROM SalesAiProvider p WHERE p.organization.id = :orgId " +
            "AND p.tier IN ('LOCAL_DEV', 'FREE', 'FREE_CLOUD', 'SELF_HOSTED') AND p.isActive = true")
    List<SalesAiProvider> findFreeProviders(@Param("orgId") UUID organizationId);
}
