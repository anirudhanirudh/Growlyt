package com.growlyt.module.seo.repository;

import com.growlyt.module.seo.entity.SeoIssue;
import com.growlyt.module.seo.entity.SeoIssueSeverity;
import com.growlyt.module.seo.entity.SeoIssueStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SeoIssueRepository extends JpaRepository<SeoIssue, UUID> {

    Page<SeoIssue> findByWebsiteIdOrderByCreatedAtDesc(UUID websiteId, Pageable pageable);

    Page<SeoIssue> findByWebsiteIdAndStatusOrderByCreatedAtDesc(UUID websiteId, SeoIssueStatus status, Pageable pageable);

    Page<SeoIssue> findByWebsiteIdAndSeverityOrderByCreatedAtDesc(UUID websiteId, SeoIssueSeverity severity, Pageable pageable);

    Page<SeoIssue> findByWebsiteIdAndCategoryOrderByCreatedAtDesc(UUID websiteId, String category, Pageable pageable);

    List<SeoIssue> findByWebsiteIdAndStatus(UUID websiteId, SeoIssueStatus status);

    List<SeoIssue> findByPageId(UUID pageId);

    List<SeoIssue> findByAuditId(UUID auditId);

    Optional<SeoIssue> findByWebsiteIdAndIssueTypeAndAffectedUrl(UUID websiteId, String issueType, String affectedUrl);

    @Query("SELECT i FROM SeoIssue i WHERE i.website.id = :websiteId AND i.status = 'OPEN' " +
           "ORDER BY CASE i.severity WHEN 'CRITICAL' THEN 1 WHEN 'HIGH' THEN 2 WHEN 'MEDIUM' THEN 3 WHEN 'LOW' THEN 4 ELSE 5 END")
    List<SeoIssue> findOpenIssuesBySeverity(@Param("websiteId") UUID websiteId, Pageable pageable);

    @Query("SELECT i FROM SeoIssue i WHERE i.website.id = :websiteId AND i.autoFixable = true AND i.status = 'OPEN'")
    List<SeoIssue> findAutoFixableIssues(@Param("websiteId") UUID websiteId);

    @Query("SELECT COUNT(i) FROM SeoIssue i WHERE i.website.id = :websiteId AND i.status = 'OPEN'")
    long countOpenIssues(@Param("websiteId") UUID websiteId);

    @Query("SELECT COUNT(i) FROM SeoIssue i WHERE i.website.id = :websiteId AND i.status = 'OPEN' AND i.severity = :severity")
    long countOpenIssuesBySeverity(@Param("websiteId") UUID websiteId, @Param("severity") SeoIssueSeverity severity);

    @Query("SELECT COUNT(i) FROM SeoIssue i WHERE i.website.id = :websiteId AND i.status = 'OPEN' AND i.category = :category")
    long countOpenIssuesByCategory(@Param("websiteId") UUID websiteId, @Param("category") String category);

    @Query("SELECT i.category, COUNT(i) FROM SeoIssue i WHERE i.website.id = :websiteId AND i.status = 'OPEN' GROUP BY i.category")
    List<Object[]> countOpenIssuesGroupedByCategory(@Param("websiteId") UUID websiteId);

    @Query("SELECT i.severity, COUNT(i) FROM SeoIssue i WHERE i.website.id = :websiteId AND i.status = 'OPEN' GROUP BY i.severity")
    List<Object[]> countOpenIssuesGroupedBySeverity(@Param("websiteId") UUID websiteId);

    @Modifying
    @Query("UPDATE SeoIssue i SET i.status = :status WHERE i.id IN :ids")
    int bulkUpdateStatus(@Param("ids") List<UUID> issueIds, @Param("status") SeoIssueStatus status);

    @Modifying
    @Query("DELETE FROM SeoIssue i WHERE i.audit.id = :auditId")
    void deleteByAuditId(@Param("auditId") UUID auditId);
}
