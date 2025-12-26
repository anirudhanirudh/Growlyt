package com.growlyt.module.seo.repository;

import com.growlyt.module.seo.entity.GscConnection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GscConnectionRepository extends JpaRepository<GscConnection, UUID> {

    Optional<GscConnection> findByWebsiteId(UUID websiteId);

    Optional<GscConnection> findByOrganizationIdAndWebsiteId(UUID organizationId, UUID websiteId);

    List<GscConnection> findByOrganizationId(UUID organizationId);

    List<GscConnection> findByIsConnectedTrue();

    @Query("SELECT g FROM GscConnection g WHERE g.organization.id = :orgId AND g.isConnected = true")
    List<GscConnection> findConnectedByOrganization(@Param("orgId") UUID organizationId);

    @Query("SELECT g FROM GscConnection g WHERE g.isConnected = true AND g.autoSyncEnabled = true")
    List<GscConnection> findConnectionsNeedingSync();

    boolean existsByWebsiteId(UUID websiteId);
}
