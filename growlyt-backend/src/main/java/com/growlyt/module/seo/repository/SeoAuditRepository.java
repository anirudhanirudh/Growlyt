package com.growlyt.module.seo.repository;

import com.growlyt.module.seo.entity.CrawlStatus;
import com.growlyt.module.seo.entity.SeoAudit;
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

@Repository
public interface SeoAuditRepository extends JpaRepository<SeoAudit, UUID> {

    Page<SeoAudit> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    Page<SeoAudit> findByWebsiteIdOrderByCreatedAtDesc(UUID websiteId, Pageable pageable);

    Optional<SeoAudit> findFirstByWebsiteIdOrderByCreatedAtDesc(UUID websiteId);

    Optional<SeoAudit> findFirstByWebsiteIdAndStatusOrderByCreatedAtDesc(UUID websiteId, CrawlStatus status);

    List<SeoAudit> findByWebsiteIdAndStatusOrderByCreatedAtDesc(UUID websiteId, CrawlStatus status);

    @Query("SELECT a FROM SeoAudit a WHERE a.website.id = :websiteId AND a.status = com.growlyt.module.seo.entity.CrawlStatus.COMPLETED ORDER BY a.createdAt DESC")
    List<SeoAudit> findRecentCompletedAudits(@Param("websiteId") UUID websiteId, Pageable pageable);

    @Query("SELECT a FROM SeoAudit a WHERE a.organization.id = :orgId AND a.status = com.growlyt.module.seo.entity.CrawlStatus.IN_PROGRESS")
    List<SeoAudit> findInProgressAudits(@Param("orgId") UUID organizationId);

    @Query("SELECT a FROM SeoAudit a WHERE a.website.id = :websiteId AND a.createdAt >= :since ORDER BY a.createdAt DESC")
    List<SeoAudit> findAuditsSince(@Param("websiteId") UUID websiteId, @Param("since") Instant since);

    @Query("SELECT COUNT(a) FROM SeoAudit a WHERE a.organization.id = :orgId")
    long countByOrganizationId(@Param("orgId") UUID organizationId);

    @Query("SELECT AVG(a.overallScore) FROM SeoAudit a WHERE a.website.id = :websiteId AND a.status = com.growlyt.module.seo.entity.CrawlStatus.COMPLETED")
    Double getAverageScore(@Param("websiteId") UUID websiteId);

    boolean existsByWebsiteIdAndStatus(UUID websiteId, CrawlStatus status);
}
