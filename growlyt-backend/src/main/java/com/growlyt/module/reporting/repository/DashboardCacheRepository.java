package com.growlyt.module.reporting.repository;

import com.growlyt.module.reporting.entity.DashboardCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DashboardCacheRepository extends JpaRepository<DashboardCache, UUID> {

    Optional<DashboardCache> findByOrganizationIdAndCacheKey(UUID organizationId, String cacheKey);

    @Query("SELECT c FROM DashboardCache c WHERE c.organizationId = :orgId AND c.cacheKey = :key AND c.expiresAt > :now")
    Optional<DashboardCache> findValidCache(
            @Param("orgId") UUID organizationId,
            @Param("key") String cacheKey,
            @Param("now") Instant now);

    @Modifying
    @Query("DELETE FROM DashboardCache c WHERE c.expiresAt < :now")
    int deleteExpiredCaches(@Param("now") Instant now);

    @Modifying
    @Query("DELETE FROM DashboardCache c WHERE c.organizationId = :orgId")
    int invalidateByOrganization(@Param("orgId") UUID organizationId);

    @Modifying
    @Query("DELETE FROM DashboardCache c WHERE c.organizationId = :orgId AND c.cacheKey LIKE :keyPattern")
    int invalidateByKeyPattern(@Param("orgId") UUID organizationId, @Param("keyPattern") String keyPattern);
}
