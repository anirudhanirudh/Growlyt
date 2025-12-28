package com.growlyt.module.onboarding.repository;

import com.growlyt.module.onboarding.entity.AuditStatus;
import com.growlyt.module.onboarding.entity.MarketingAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for MarketingAudit entities.
 */
@Repository
public interface MarketingAuditRepository extends JpaRepository<MarketingAudit, UUID> {

    /**
     * Find audits for an organization.
     */
    @Query("SELECT ma FROM MarketingAudit ma WHERE ma.organization.id = :organizationId ORDER BY ma.createdAt DESC")
    Page<MarketingAudit> findByOrganizationId(@Param("organizationId") UUID organizationId, Pageable pageable);

    /**
     * Find audits for an organization (no pagination).
     */
    @Query("SELECT ma FROM MarketingAudit ma WHERE ma.organization.id = :organizationId ORDER BY ma.createdAt DESC")
    List<MarketingAudit> findByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Find the latest audit for an organization.
     */
    @Query("SELECT ma FROM MarketingAudit ma WHERE ma.organization.id = :organizationId ORDER BY ma.createdAt DESC LIMIT 1")
    Optional<MarketingAudit> findLatestByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Find cached audit for a URL.
     */
    @Query("SELECT ma FROM MarketingAudit ma WHERE ma.auditUrl = :url AND ma.cachedUntil > :now AND ma.status = com.growlyt.module.onboarding.entity.AuditStatus.COMPLETED ORDER BY ma.createdAt DESC LIMIT 1")
    Optional<MarketingAudit> findCachedByUrl(@Param("url") String url, @Param("now") Instant now);

    /**
     * Find cached audit for organization and URL.
     */
    @Query("SELECT ma FROM MarketingAudit ma WHERE ma.organization.id = :organizationId AND ma.auditUrl = :url AND ma.cachedUntil > :now AND ma.status = com.growlyt.module.onboarding.entity.AuditStatus.COMPLETED ORDER BY ma.createdAt DESC LIMIT 1")
    Optional<MarketingAudit> findCachedByOrganizationIdAndUrl(@Param("organizationId") UUID organizationId, @Param("url") String url, @Param("now") Instant now);

    /**
     * Find audits by status.
     */
    List<MarketingAudit> findByStatus(AuditStatus status);

    /**
     * Find audits in progress for an organization.
     */
    @Query("SELECT ma FROM MarketingAudit ma WHERE ma.organization.id = :organizationId AND ma.status = com.growlyt.module.onboarding.entity.AuditStatus.IN_PROGRESS")
    List<MarketingAudit> findInProgressByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Find completed audits for a business profile.
     */
    @Query("SELECT ma FROM MarketingAudit ma WHERE ma.businessProfile.id = :profileId AND ma.status = com.growlyt.module.onboarding.entity.AuditStatus.COMPLETED ORDER BY ma.createdAt DESC")
    List<MarketingAudit> findCompletedByProfileId(@Param("profileId") UUID profileId);

    /**
     * Count audits by organization.
     */
    long countByOrganization_Id(UUID organizationId);

    /**
     * Count completed audits by organization.
     */
    @Query("SELECT COUNT(ma) FROM MarketingAudit ma WHERE ma.organization.id = :organizationId AND ma.status = com.growlyt.module.onboarding.entity.AuditStatus.COMPLETED")
    long countCompletedByOrganizationId(@Param("organizationId") UUID organizationId);

    /**
     * Find audits created in the last N hours.
     */
    @Query("SELECT ma FROM MarketingAudit ma WHERE ma.createdAt > :since ORDER BY ma.createdAt DESC")
    List<MarketingAudit> findRecentAudits(@Param("since") Instant since);

    /**
     * Delete old completed audits (for cleanup).
     */
    @Query("DELETE FROM MarketingAudit ma WHERE ma.cachedUntil < :before AND ma.status = com.growlyt.module.onboarding.entity.AuditStatus.COMPLETED")
    void deleteExpiredAudits(@Param("before") Instant before);
}
