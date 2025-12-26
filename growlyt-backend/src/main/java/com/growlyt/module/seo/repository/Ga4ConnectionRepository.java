package com.growlyt.module.seo.repository;

import com.growlyt.module.seo.entity.Ga4Connection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface Ga4ConnectionRepository extends JpaRepository<Ga4Connection, UUID> {

    Optional<Ga4Connection> findByWebsiteId(UUID websiteId);

    Optional<Ga4Connection> findByOrganizationIdAndWebsiteId(UUID organizationId, UUID websiteId);

    List<Ga4Connection> findByOrganizationId(UUID organizationId);

    List<Ga4Connection> findByIsConnectedTrue();

    @Query("SELECT g FROM Ga4Connection g WHERE g.organization.id = :orgId AND g.isConnected = true")
    List<Ga4Connection> findConnectedByOrganization(@Param("orgId") UUID organizationId);

    @Query("SELECT g FROM Ga4Connection g WHERE g.isConnected = true AND g.autoSyncEnabled = true")
    List<Ga4Connection> findConnectionsNeedingSync();

    boolean existsByWebsiteId(UUID websiteId);
}
