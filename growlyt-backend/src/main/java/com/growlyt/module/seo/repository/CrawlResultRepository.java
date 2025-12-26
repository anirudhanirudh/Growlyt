package com.growlyt.module.seo.repository;

import com.growlyt.module.seo.entity.CrawlResult;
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
public interface CrawlResultRepository extends JpaRepository<CrawlResult, UUID> {

    List<CrawlResult> findByAuditId(UUID auditId);

    Page<CrawlResult> findByAuditIdOrderByCrawledAtDesc(UUID auditId, Pageable pageable);

    Optional<CrawlResult> findByAuditIdAndUrl(UUID auditId, String url);

    @Query("SELECT c FROM CrawlResult c WHERE c.audit.id = :auditId AND c.statusCode >= 400")
    List<CrawlResult> findErrorPages(@Param("auditId") UUID auditId);

    @Query("SELECT c FROM CrawlResult c WHERE c.audit.id = :auditId AND " +
           "(c.title IS NULL OR c.metaDescription IS NULL)")
    List<CrawlResult> findPagesWithMissingMeta(@Param("auditId") UUID auditId);

    @Query("SELECT COUNT(c) FROM CrawlResult c WHERE c.audit.id = :auditId")
    long countByAuditId(@Param("auditId") UUID auditId);

    @Query("SELECT AVG(c.loadTimeMs) FROM CrawlResult c WHERE c.audit.id = :auditId")
    Double getAverageLoadTime(@Param("auditId") UUID auditId);

    @Query("SELECT AVG(c.wordCount) FROM CrawlResult c WHERE c.audit.id = :auditId")
    Double getAverageWordCount(@Param("auditId") UUID auditId);

    @Modifying
    @Query("DELETE FROM CrawlResult c WHERE c.audit.id = :auditId")
    void deleteByAuditId(@Param("auditId") UUID auditId);
}
