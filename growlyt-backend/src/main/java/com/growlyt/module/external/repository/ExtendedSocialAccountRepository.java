package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.ExtendedSocialAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ExtendedSocialAccount entity.
 */
@Repository
public interface ExtendedSocialAccountRepository extends JpaRepository<ExtendedSocialAccount, UUID> {

    List<ExtendedSocialAccount> findByOrganizationId(UUID organizationId);

    List<ExtendedSocialAccount> findByOrganizationIdAndIsActiveTrue(UUID organizationId);

    List<ExtendedSocialAccount> findByOrganizationIdAndPlatform(UUID organizationId, String platform);

    List<ExtendedSocialAccount> findByOrganizationIdAndPlatformAndIsActiveTrue(UUID organizationId, String platform);

    Optional<ExtendedSocialAccount> findByOrganizationIdAndId(UUID organizationId, UUID id);

    Optional<ExtendedSocialAccount> findByOrganizationIdAndPlatformAndPlatformUserId(
            UUID organizationId, String platform, String platformUserId);

    @Query("SELECT e FROM ExtendedSocialAccount e WHERE e.isActive = true AND e.tokenExpiresAt < :threshold")
    List<ExtendedSocialAccount> findAccountsNeedingTokenRefresh(@Param("threshold") Instant threshold);

    @Query("SELECT COALESCE(SUM(e.followerCount), 0) FROM ExtendedSocialAccount e " +
            "WHERE e.organizationId = :organizationId AND e.isActive = true")
    long getTotalFollowers(@Param("organizationId") UUID organizationId);

    @Query("SELECT COUNT(e) FROM ExtendedSocialAccount e " +
            "WHERE e.organizationId = :organizationId AND e.isActive = true")
    int countActiveAccounts(@Param("organizationId") UUID organizationId);

    @Query("SELECT e.platform, COUNT(e) FROM ExtendedSocialAccount e " +
            "WHERE e.organizationId = :organizationId AND e.isActive = true " +
            "GROUP BY e.platform")
    List<Object[]> countByPlatform(@Param("organizationId") UUID organizationId);

    boolean existsByOrganizationIdAndPlatformAndPlatformUserId(
            UUID organizationId, String platform, String platformUserId);
}
