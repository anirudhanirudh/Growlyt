package com.growlyt.module.distribution.repository;

import com.growlyt.module.distribution.entity.SocialAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SocialAccount entity.
 */
@Repository
public interface SocialAccountRepository extends JpaRepository<SocialAccount, UUID> {

    List<SocialAccount> findByOrganizationIdAndIsActiveTrue(UUID organizationId);

    List<SocialAccount> findByOrganizationId(UUID organizationId);

    Optional<SocialAccount> findByOrganizationIdAndId(UUID organizationId, UUID id);

    Optional<SocialAccount> findByOrganizationIdAndPlatformAndAccountId(
            UUID organizationId, String platform, String accountId);

    List<SocialAccount> findByOrganizationIdAndPlatformAndIsActiveTrue(
            UUID organizationId, String platform);

    @Query("SELECT sa FROM SocialAccount sa WHERE sa.isActive = true AND sa.tokenExpiresAt IS NOT NULL AND sa.tokenExpiresAt < :threshold")
    List<SocialAccount> findAccountsNeedingTokenRefresh(@Param("threshold") Instant threshold);

    @Query("SELECT COUNT(sa) FROM SocialAccount sa WHERE sa.organizationId = :orgId AND sa.isActive = true")
    long countActiveByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT sa.platform, COUNT(sa) FROM SocialAccount sa WHERE sa.organizationId = :orgId AND sa.isActive = true GROUP BY sa.platform")
    List<Object[]> countByPlatform(@Param("orgId") UUID organizationId);

    @Query("SELECT COALESCE(SUM(sa.followerCount), 0) FROM SocialAccount sa WHERE sa.organizationId = :orgId AND sa.isActive = true")
    long getTotalFollowers(@Param("orgId") UUID organizationId);

    boolean existsByOrganizationIdAndPlatformAndAccountId(UUID organizationId, String platform, String accountId);

    void deleteByOrganizationIdAndId(UUID organizationId, UUID id);
}
