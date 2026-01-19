package com.growlyt.module.ads.repository;

import com.growlyt.module.ads.entity.AdPlatformConnection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdPlatformConnectionRepository extends JpaRepository<AdPlatformConnection, UUID> {

    List<AdPlatformConnection> findByOrganizationId(UUID organizationId);

    List<AdPlatformConnection> findByOrganizationIdAndIsConnectedTrue(UUID organizationId);

    Optional<AdPlatformConnection> findByOrganizationIdAndPlatform(UUID organizationId, String platform);

    Optional<AdPlatformConnection> findByOrganizationIdAndPlatformAndAccountId(
        UUID organizationId, String platform, String accountId);

    @Query("SELECT c FROM AdPlatformConnection c WHERE c.organization.id = :orgId AND c.isConnected = true")
    List<AdPlatformConnection> findConnectedByOrganizationId(@Param("orgId") UUID organizationId);

    boolean existsByOrganizationIdAndPlatform(UUID organizationId, String platform);

    @Query("SELECT COUNT(c) FROM AdPlatformConnection c WHERE c.organization.id = :orgId AND c.isConnected = true")
    long countConnectedByOrganizationId(@Param("orgId") UUID organizationId);
}
