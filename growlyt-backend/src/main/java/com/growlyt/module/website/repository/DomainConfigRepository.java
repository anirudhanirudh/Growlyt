package com.growlyt.module.website.repository;

import com.growlyt.module.website.entity.DomainConfig;
import com.growlyt.module.website.entity.DomainType;
import com.growlyt.module.website.entity.SslStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for DomainConfig entity operations.
 */
@Repository
public interface DomainConfigRepository extends JpaRepository<DomainConfig, UUID> {

    /**
     * Find domains for a website.
     */
    List<DomainConfig> findByWebsite_IdOrderByIsPrimaryDescCreatedAtAsc(UUID websiteId);

    /**
     * Find domain by ID and website ID.
     */
    Optional<DomainConfig> findByIdAndWebsite_Id(UUID id, UUID websiteId);

    /**
     * Find domain by domain name.
     */
    Optional<DomainConfig> findByDomain(String domain);

    /**
     * Check if domain exists.
     */
    boolean existsByDomain(String domain);

    /**
     * Check if domain exists (excluding a specific record).
     */
    @Query("SELECT COUNT(d) > 0 FROM DomainConfig d WHERE d.domain = :domain AND d.id != :excludeId")
    boolean existsByDomainExcluding(@Param("domain") String domain, @Param("excludeId") UUID excludeId);

    /**
     * Find primary domain for a website.
     */
    Optional<DomainConfig> findByWebsite_IdAndIsPrimaryTrue(UUID websiteId);

    /**
     * Find active domains for a website.
     */
    List<DomainConfig> findByWebsite_IdAndIsActiveTrue(UUID websiteId);

    /**
     * Find domains by type.
     */
    List<DomainConfig> findByWebsite_IdAndDomainType(UUID websiteId, DomainType domainType);

    /**
     * Find domains needing DNS verification.
     */
    @Query("SELECT d FROM DomainConfig d WHERE d.dnsConfigured = false " +
           "AND d.domainType = com.growlyt.module.website.entity.DomainType.CUSTOM AND d.isActive = true")
    List<DomainConfig> findDomainsNeedingDnsVerification();

    /**
     * Find domains needing SSL provisioning.
     */
    @Query("SELECT d FROM DomainConfig d WHERE d.dnsConfigured = true " +
           "AND d.sslStatus = com.growlyt.module.website.entity.SslStatus.PENDING AND d.isActive = true")
    List<DomainConfig> findDomainsNeedingSsl();

    /**
     * Find domains with expiring SSL.
     */
    @Query("SELECT d FROM DomainConfig d WHERE d.sslStatus = com.growlyt.module.website.entity.SslStatus.ACTIVE " +
           "AND d.sslExpiresAt < :expiryThreshold AND d.sslAutoRenew = true")
    List<DomainConfig> findDomainsWithExpiringSsl(@Param("expiryThreshold") Instant expiryThreshold);

    /**
     * Find domains with expired SSL.
     */
    @Query("SELECT d FROM DomainConfig d WHERE d.sslStatus = com.growlyt.module.website.entity.SslStatus.ACTIVE " +
           "AND d.sslExpiresAt < :now")
    List<DomainConfig> findDomainsWithExpiredSsl(@Param("now") Instant now);

    /**
     * Count domains for a website.
     */
    long countByWebsite_Id(UUID websiteId);

    /**
     * Count custom domains for a website.
     */
    long countByWebsite_IdAndDomainType(UUID websiteId, DomainType domainType);
}
