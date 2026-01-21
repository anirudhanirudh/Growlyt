package com.growlyt.module.external.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.external.dto.ExternalPageDto;
import com.growlyt.module.external.dto.ExternalSeoAuditDto;
import com.growlyt.module.external.dto.ExternalSeoIssueDto;
import com.growlyt.module.external.entity.*;
import com.growlyt.module.external.repository.*;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Service for managing external website SEO audits.
 * Handles audit creation, execution, and result aggregation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalSeoAuditService {

    private final ExternalSeoAuditRepository auditRepository;
    private final ExternalPageRepository pageRepository;
    private final ExternalSeoIssueRepository issueRepository;
    private final ExternalSiteRepository siteRepository;
    private final UserRepository userRepository;
    private final ExternalSeoCrawlerService crawlerService;
    private final AuditService auditService;

    // ==================== Audit Operations ====================

    /**
     * Start a new SEO audit for an external site.
     */
    @Transactional
    public ExternalSeoAuditDto.Response startAudit(
            UUID organizationId,
            ExternalSeoAuditDto.StartRequest request,
            UUID userId) {

        ExternalSite site = siteRepository.findByIdAndOrganizationId(request.getExternalSiteId(), organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        // Check if site has an in-progress audit
        if (auditRepository.existsByExternalSiteIdAndStatus(site.getId(), "IN_PROGRESS")) {
            throw new BusinessException("AUDIT_IN_PROGRESS",
                    "An audit is already in progress for this site");
        }

        // Get audit options
        ExternalSeoAuditDto.AuditOptions options = request.getOptions() != null ?
                request.getOptions() : ExternalSeoAuditDto.AuditOptions.builder().build();

        // Create audit
        ExternalSeoAudit audit = ExternalSeoAudit.builder()
                .organization(site.getOrganization())
                .externalSite(site)
                .auditType(request.getAuditType() != null ? request.getAuditType() : "FULL")
                .maxPages(options.getMaxPages() != null ? options.getMaxPages() : 100)
                .respectRobotsTxt(options.getRespectRobotsTxt() != null ? options.getRespectRobotsTxt() : true)
                .crawlDelayMs(options.getCrawlDelayMs() != null ? options.getCrawlDelayMs() : 1000)
                .status("PENDING")
                .build();

        if (userId != null) {
            userRepository.findById(userId).ifPresent(audit::setTriggeredBy);
        }

        audit = auditRepository.saveAndFlush(audit);

        auditService.log("SEO_AUDIT_STARTED", "external_seo_audits", audit.getId(),
                Map.of("siteId", site.getId().toString(), "auditType", audit.getAuditType()));

        log.info("Created SEO audit {} for site {}", audit.getId(), site.getId());

        // Start the crawl asynchronously AFTER transaction commits
        final UUID auditId = audit.getId();
        final ExternalSeoAuditDto.AuditOptions finalOptions = options;
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        crawlerService.executeCrawlAsync(auditId, finalOptions);
                    }
                });

        return mapToResponse(audit);
    }

    /**
     * Get audit by ID.
     */
    @Transactional(readOnly = true)
    public ExternalSeoAuditDto.Response getAudit(UUID organizationId, UUID auditId) {
        ExternalSeoAudit audit = auditRepository.findByIdAndOrganizationId(auditId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Audit not found"));

        ExternalSeoAuditDto.Response response = mapToResponse(audit);

        // If completed, add top issues
        if (audit.isCompleted()) {
            response.setTopIssues(getTopIssuesForAudit(audit.getExternalSiteId()));
        }

        return response;
    }

    /**
     * Cancel an in-progress or stuck audit.
     */
    @Transactional
    public ExternalSeoAuditDto.Response cancelAudit(UUID organizationId, UUID auditId) {
        ExternalSeoAudit audit = auditRepository.findByIdAndOrganizationId(auditId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Audit not found"));

        if (audit.isCompleted()) {
            throw new BusinessException("AUDIT_ALREADY_COMPLETED", "Audit is already completed");
        }

        audit.setStatus("CANCELLED");
        audit.setErrorMessage("Audit was cancelled by user");
        audit.setCompletedAt(Instant.now());
        audit = auditRepository.save(audit);

        log.info("Cancelled audit {} for site {}", auditId, audit.getExternalSiteId());

        return mapToResponse(audit);
    }

    /**
     * List audits for organization.
     */
    @Transactional(readOnly = true)
    public Page<ExternalSeoAuditDto.ListItem> listAudits(
            UUID organizationId,
            UUID siteId,
            Pageable pageable) {

        Page<ExternalSeoAudit> audits;
        if (siteId != null) {
            audits = auditRepository.findByOrganizationIdAndExternalSiteId(
                    organizationId, siteId, pageable);
        } else {
            audits = auditRepository.findByOrganizationId(organizationId, pageable);
        }

        return audits.map(this::mapToListItem);
    }

    /**
     * Get audit summary for organization or site.
     */
    @Transactional(readOnly = true)
    public ExternalSeoAuditDto.Summary getAuditSummary(UUID organizationId) {
        return getAuditSummary(organizationId, null);
    }

    /**
     * Get audit summary for a specific site.
     */
    @Transactional(readOnly = true)
    public ExternalSeoAuditDto.Summary getAuditSummary(UUID organizationId, UUID siteId) {
        long total, completed, inProgress, failed;
        List<ExternalSeoAudit> recent;

        if (siteId != null) {
            total = auditRepository.countByOrganizationIdAndExternalSiteId(organizationId, siteId);
            completed = auditRepository.countByOrganizationIdAndExternalSiteIdAndStatus(organizationId, siteId, "COMPLETED");
            inProgress = auditRepository.countByOrganizationIdAndExternalSiteIdAndStatus(organizationId, siteId, "IN_PROGRESS");
            failed = auditRepository.countByOrganizationIdAndExternalSiteIdAndStatus(organizationId, siteId, "FAILED");
            recent = auditRepository.findRecentBySiteId(siteId, PageRequest.of(0, 5));
        } else {
            total = auditRepository.countByOrganizationId(organizationId);
            completed = auditRepository.countByOrganizationIdAndStatus(organizationId, "COMPLETED");
            inProgress = auditRepository.countByOrganizationIdAndStatus(organizationId, "IN_PROGRESS");
            failed = auditRepository.countByOrganizationIdAndStatus(organizationId, "FAILED");
            recent = auditRepository.findRecentByOrganizationId(organizationId, PageRequest.of(0, 5));
        }

        return ExternalSeoAuditDto.Summary.builder()
                .totalAudits((int) total)
                .completedAudits((int) completed)
                .inProgressAudits((int) inProgress)
                .failedAudits((int) failed)
                .recentAudits(recent.stream().map(this::mapToListItem).toList())
                .build();
    }

    /**
     * Get the latest/most recent audit for a site.
     */
    @Transactional(readOnly = true)
    public ExternalSeoAuditDto.Response getLatestAudit(UUID organizationId, UUID siteId) {
        // Verify site access
        siteRepository.findByIdAndOrganizationId(siteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        ExternalSeoAudit audit = auditRepository.findLatestBySiteId(siteId)
                .orElseThrow(() -> new ResourceNotFoundException("No audits found for this site"));

        ExternalSeoAuditDto.Response response = mapToResponse(audit);

        // If completed, add top issues
        if (audit.isCompleted()) {
            response.setTopIssues(getTopIssuesForAudit(audit.getExternalSiteId()));
        }

        return response;
    }

    /**
     * Get SEO health score history for a site.
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getHealthHistory(UUID organizationId, UUID siteId, int days) {
        // Verify site access
        siteRepository.findByIdAndOrganizationId(siteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        Instant startDate = Instant.now().minusSeconds(days * 24 * 60 * 60L);
        List<ExternalSeoAudit> audits = auditRepository.findCompletedAuditsSince(siteId, startDate);

        List<Map<String, Object>> history = new ArrayList<>();
        for (ExternalSeoAudit audit : audits) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("date", audit.getCompletedAt() != null ? audit.getCompletedAt().toString() : audit.getCreatedAt().toString());
            entry.put("score", audit.getOverallScore());
            entry.put("auditId", audit.getId());
            history.add(entry);
        }

        return history;
    }

    // ==================== Page Operations ====================

    /**
     * List crawled pages for organization/site.
     */
    @Transactional(readOnly = true)
    public Page<ExternalPageDto.ListItem> listPages(
            UUID organizationId,
            UUID siteId,
            ExternalPageDto.FilterParams filters,
            Pageable pageable) {

        Page<ExternalPage> pages;

        if (siteId != null) {
            if (filters != null && Boolean.TRUE.equals(filters.getHasIssues())) {
                pages = pageRepository.findPagesWithIssues(siteId, pageable);
            } else {
                pages = pageRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId, pageable);
            }
        } else {
            pages = pageRepository.findByOrganizationId(organizationId, pageable);
        }

        return pages.map(this::mapToPageListItem);
    }

    /**
     * Get page details.
     */
    @Transactional(readOnly = true)
    public ExternalPageDto.Response getPage(UUID organizationId, UUID pageId) {
        ExternalPage page = pageRepository.findByIdAndOrganizationId(pageId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Page not found"));

        return mapToPageResponse(page);
    }

    /**
     * Get page statistics for a site.
     */
    @Transactional(readOnly = true)
    public ExternalPageDto.PageStats getPageStats(UUID organizationId, UUID siteId) {
        // Verify site access
        siteRepository.findByIdAndOrganizationId(siteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        long totalPages = pageRepository.countByExternalSiteId(siteId);
        long pagesWithIssues = pageRepository.countPagesWithIssues(siteId);
        Double avgResponseTime = pageRepository.getAverageResponseTime(siteId);
        Long totalWordCount = pageRepository.getTotalWordCount(siteId);

        // Get status code breakdown
        List<ExternalPage> successPages = pageRepository.findByStatusCodeRange(siteId, 200, 300);
        List<ExternalPage> redirectPages = pageRepository.findByStatusCodeRange(siteId, 300, 400);
        List<ExternalPage> clientErrorPages = pageRepository.findByStatusCodeRange(siteId, 400, 500);
        List<ExternalPage> serverErrorPages = pageRepository.findByStatusCodeRange(siteId, 500, 600);

        return ExternalPageDto.PageStats.builder()
                .totalPages(totalPages)
                .pagesWithIssues(pagesWithIssues)
                .averageResponseTime(avgResponseTime)
                .totalWordCount(totalWordCount)
                .statusCodeBreakdown(ExternalPageDto.StatusCodeBreakdown.builder()
                        .success((long) successPages.size())
                        .redirect((long) redirectPages.size())
                        .clientError((long) clientErrorPages.size())
                        .serverError((long) serverErrorPages.size())
                        .build())
                .build();
    }

    // ==================== Issue Operations ====================

    /**
     * List SEO issues.
     */
    @Transactional(readOnly = true)
    public Page<ExternalSeoIssueDto.ListItem> listIssues(
            UUID organizationId,
            ExternalSeoIssueDto.FilterParams filters,
            Pageable pageable) {

        Page<ExternalSeoIssue> issues = issueRepository.findWithFilters(
                organizationId,
                filters != null ? filters.getExternalSiteId() : null,
                filters != null ? filters.getSeverity() : null,
                filters != null ? filters.getCategory() : null,
                filters != null ? filters.getStatus() : null,
                pageable);

        return issues.map(this::mapToIssueListItem);
    }

    /**
     * Get issue details.
     */
    @Transactional(readOnly = true)
    public ExternalSeoIssueDto.Response getIssue(UUID organizationId, UUID issueId) {
        ExternalSeoIssue issue = issueRepository.findByIdAndOrganizationId(issueId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found"));

        return mapToIssueResponse(issue);
    }

    /**
     * Update issue status.
     */
    @Transactional
    public ExternalSeoIssueDto.Response updateIssue(
            UUID organizationId,
            UUID issueId,
            ExternalSeoIssueDto.UpdateRequest request,
            UUID userId) {

        ExternalSeoIssue issue = issueRepository.findByIdAndOrganizationId(issueId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found"));

        String newStatus = request.getStatus().toUpperCase();
        if (!isValidStatus(newStatus)) {
            throw new BusinessException("INVALID_STATUS", "Invalid issue status: " + newStatus);
        }

        issue.setStatus(newStatus);
        if (request.getNotes() != null) {
            issue.setNotes(request.getNotes());
        }

        if ("ACKNOWLEDGED".equals(newStatus)) {
            issue.setAcknowledgedAt(Instant.now());
            if (userId != null) {
                userRepository.findById(userId).ifPresent(issue::setAcknowledgedBy);
            }
        }

        issue = issueRepository.save(issue);

        log.info("Updated issue {} status to {}", issueId, newStatus);

        return mapToIssueResponse(issue);
    }

    /**
     * Get issue counts for a site.
     */
    @Transactional(readOnly = true)
    public ExternalSeoIssueDto.IssueCountsResponse getIssueCounts(UUID organizationId, UUID siteId) {
        // Verify site access
        siteRepository.findByIdAndOrganizationId(siteId, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        // Get counts by severity
        long critical = issueRepository.countByExternalSiteIdAndSeverity(siteId, "CRITICAL");
        long high = issueRepository.countByExternalSiteIdAndSeverity(siteId, "HIGH");
        long medium = issueRepository.countByExternalSiteIdAndSeverity(siteId, "MEDIUM");
        long low = issueRepository.countByExternalSiteIdAndSeverity(siteId, "LOW");

        // Get counts by category
        long technical = issueRepository.countByExternalSiteIdAndCategory(siteId, "Technical");
        long content = issueRepository.countByExternalSiteIdAndCategory(siteId, "Content");
        long performance = issueRepository.countByExternalSiteIdAndCategory(siteId, "Performance");
        long mobile = issueRepository.countByExternalSiteIdAndCategory(siteId, "Mobile");
        long security = issueRepository.countByExternalSiteIdAndCategory(siteId, "Security");
        long accessibility = issueRepository.countByExternalSiteIdAndCategory(siteId, "Accessibility");

        // Get counts by status
        long open = issueRepository.countByExternalSiteIdAndStatus(siteId, "OPEN");
        long acknowledged = issueRepository.countByExternalSiteIdAndStatus(siteId, "ACKNOWLEDGED");
        long inProgress = issueRepository.countByExternalSiteIdAndStatus(siteId, "IN_PROGRESS");
        long fixed = issueRepository.countByExternalSiteIdAndStatus(siteId, "FIXED");
        long wontFix = issueRepository.countByExternalSiteIdAndStatus(siteId, "WONT_FIX");

        long total = issueRepository.countByExternalSiteId(siteId);

        return ExternalSeoIssueDto.IssueCountsResponse.builder()
                .bySeverity(ExternalSeoIssueDto.SeverityCounts.builder()
                        .critical((int) critical)
                        .high((int) high)
                        .medium((int) medium)
                        .low((int) low)
                        .build())
                .byCategory(ExternalSeoIssueDto.CategoryCounts.builder()
                        .technical((int) technical)
                        .content((int) content)
                        .performance((int) performance)
                        .mobile((int) mobile)
                        .security((int) security)
                        .accessibility((int) accessibility)
                        .build())
                .byStatus(ExternalSeoIssueDto.StatusCounts.builder()
                        .open((int) open)
                        .acknowledged((int) acknowledged)
                        .inProgress((int) inProgress)
                        .fixed((int) fixed)
                        .wontFix((int) wontFix)
                        .build())
                .total((int) total)
                .build();
    }

    /**
     * Get all issue type definitions.
     */
    public ExternalSeoIssueDto.IssueTypesResponse getIssueTypes() {
        return ExternalSeoIssueDto.IssueTypesResponse.builder()
                .issueTypes(ExternalSeoIssueTypes.getAllIssueTypes())
                .build();
    }

    // ==================== Private Helpers ====================

    private boolean isValidStatus(String status) {
        return Set.of("OPEN", "ACKNOWLEDGED", "IN_PROGRESS", "FIXED", "WONT_FIX").contains(status);
    }

    private List<ExternalSeoAuditDto.TopIssue> getTopIssuesForAudit(UUID siteId) {
        List<Object[]> issueCounts = issueRepository.countByTypeForSite(siteId);
        List<ExternalSeoAuditDto.TopIssue> topIssues = new ArrayList<>();

        for (int i = 0; i < Math.min(5, issueCounts.size()); i++) {
            Object[] row = issueCounts.get(i);
            String issueType = (String) row[0];
            Long count = (Long) row[1];

            ExternalSeoIssueTypes type = ExternalSeoIssueTypes.fromCode(issueType);
            if (type != null) {
                topIssues.add(ExternalSeoAuditDto.TopIssue.builder()
                        .type(issueType)
                        .severity(type.getDefaultSeverity())
                        .count(count.intValue())
                        .recommendation(type.getRecommendation())
                        .build());
            }
        }

        return topIssues;
    }

    private ExternalSeoAuditDto.Response mapToResponse(ExternalSeoAudit audit) {
        ExternalSite site = audit.getExternalSite();

        ExternalSeoAuditDto.Response.ResponseBuilder builder = ExternalSeoAuditDto.Response.builder()
                .id(audit.getId())
                .externalSiteId(audit.getExternalSiteId())
                .siteName(site != null ? site.getName() : null)
                .siteUrl(site != null ? site.getSiteUrl() : null)
                .auditType(audit.getAuditType())
                .status(audit.getStatus())
                .processingTimeMs(audit.getProcessingTimeMs())
                .errorMessage(audit.getErrorMessage())
                .startedAt(audit.getStartedAt())
                .completedAt(audit.getCompletedAt())
                .createdAt(audit.getCreatedAt());

        // Progress
        if (audit.isInProgress()) {
            int percentage = 0;
            if (audit.getPagesDiscovered() != null && audit.getPagesDiscovered() > 0) {
                int crawled = audit.getPagesCrawled() != null ? audit.getPagesCrawled() : 0;
                percentage = (crawled * 100) / audit.getPagesDiscovered();
            }

            builder.progress(ExternalSeoAuditDto.ProgressInfo.builder()
                    .pagesDiscovered(audit.getPagesDiscovered())
                    .pagesCrawled(audit.getPagesCrawled())
                    .percentage(percentage)
                    .build());

            // Estimate remaining time
            if (audit.getPagesCrawled() != null && audit.getPagesCrawled() > 0 && audit.getStartedAt() != null) {
                long elapsedMs = Instant.now().toEpochMilli() - audit.getStartedAt().toEpochMilli();
                double msPerPage = (double) elapsedMs / audit.getPagesCrawled();
                int remaining = (audit.getPagesDiscovered() != null ? audit.getPagesDiscovered() : 0) -
                        audit.getPagesCrawled();
                builder.estimatedTimeRemaining((int) (msPerPage * remaining / 1000));
            }
        }

        // Scores (if completed)
        if (audit.isCompleted()) {
            builder.scores(ExternalSeoAuditDto.Scores.builder()
                    .overall(audit.getOverallScore())
                    .technical(audit.getTechnicalScore())
                    .content(audit.getContentScore())
                    .performance(audit.getPerformanceScore())
                    .mobile(audit.getMobileScore())
                    .security(audit.getSecurityScore())
                    .accessibility(audit.getAccessibilityScore())
                    .build());

            builder.stats(ExternalSeoAuditDto.Stats.builder()
                    .pagesDiscovered(audit.getPagesDiscovered())
                    .pagesCrawled(audit.getPagesCrawled())
                    .pagesWithIssues(audit.getPagesWithIssues())
                    .totalIssues(audit.getTotalIssues())
                    .criticalIssues(audit.getCriticalIssues())
                    .highIssues(audit.getHighIssues())
                    .mediumIssues(audit.getMediumIssues())
                    .lowIssues(audit.getLowIssues())
                    .build());

            builder.siteInfo(ExternalSeoAuditDto.SiteInfo.builder()
                    .sitemapFound(audit.getSitemapFound())
                    .robotsTxtFound(audit.getRobotsTxtFound())
                    .sslValid(audit.getSslValid())
                    .build());
        }

        return builder.build();
    }

    private ExternalSeoAuditDto.ListItem mapToListItem(ExternalSeoAudit audit) {
        return ExternalSeoAuditDto.ListItem.builder()
                .id(audit.getId())
                .externalSiteId(audit.getExternalSiteId())
                .siteName(audit.getExternalSite() != null ? audit.getExternalSite().getName() : null)
                .auditType(audit.getAuditType())
                .status(audit.getStatus())
                .overallScore(audit.getOverallScore())
                .totalIssues(audit.getTotalIssues())
                .pagesCrawled(audit.getPagesCrawled())
                .createdAt(audit.getCreatedAt())
                .completedAt(audit.getCompletedAt())
                .build();
    }

    private ExternalPageDto.ListItem mapToPageListItem(ExternalPage page) {
        return ExternalPageDto.ListItem.builder()
                .id(page.getId())
                .url(page.getUrl())
                .path(page.getPath())
                .title(page.getTitle())
                .statusCode(page.getStatusCode())
                .responseTimeMs(page.getResponseTimeMs())
                .wordCount(page.getWordCount())
                .issueCount(page.getIssueCount())
                .isIndexable(page.getIsIndexable())
                .lastCrawledAt(page.getLastCrawledAt())
                .build();
    }

    private ExternalPageDto.Response mapToPageResponse(ExternalPage page) {
        ExternalPageDto.Response.ResponseBuilder builder = ExternalPageDto.Response.builder()
                .id(page.getId())
                .externalSiteId(page.getExternalSiteId())
                .siteName(page.getExternalSite() != null ? page.getExternalSite().getName() : null)
                .auditId(page.getAudit() != null ? page.getAudit().getId() : null)
                .url(page.getUrl())
                .path(page.getPath())
                .statusCode(page.getStatusCode())
                .contentType(page.getContentType())
                .responseTimeMs(page.getResponseTimeMs())
                .pageSizeBytes(page.getPageSizeBytes())
                .title(page.getTitle())
                .titleLength(page.getTitleLength())
                .metaDescription(page.getMetaDescription())
                .metaDescriptionLength(page.getMetaDescriptionLength())
                .canonicalUrl(page.getCanonicalUrl())
                .robotsDirectives(page.getRobotsDirectives())
                .h1Text(page.getH1Text())
                .h1Count(page.getH1Count())
                .h2Count(page.getH2Count())
                .h3Count(page.getH3Count())
                .headingStructure(page.getHeadingStructure())
                .wordCount(page.getWordCount())
                .readingTimeMinutes(page.getReadingTimeMinutes())
                .internalLinks(page.getInternalLinks())
                .externalLinks(page.getExternalLinks())
                .brokenLinks(page.getBrokenLinks())
                .imagesCount(page.getImagesCount())
                .imagesWithoutAlt(page.getImagesWithoutAlt())
                .isIndexable(page.getIsIndexable())
                .isMobileFriendly(page.getIsMobileFriendly())
                .hasStructuredData(page.getHasStructuredData())
                .structuredDataTypes(page.getStructuredDataTypes())
                .issues(page.getIssues())
                .issueCount(page.getIssueCount())
                .firstCrawledAt(page.getFirstCrawledAt())
                .lastCrawledAt(page.getLastCrawledAt())
                .crawlCount(page.getCrawlCount());

        // Core Web Vitals
        if (page.getLcpValue() != null || page.getFidValue() != null || page.getClsValue() != null) {
            builder.coreWebVitals(ExternalPageDto.CoreWebVitals.builder()
                    .lcp(page.getLcpValue())
                    .lcpRating(rateMetric(page.getLcpValue(), new BigDecimal("2.5"), new BigDecimal("4.0")))
                    .fid(page.getFidValue())
                    .fidRating(rateMetric(page.getFidValue(), new BigDecimal("100"), new BigDecimal("300")))
                    .cls(page.getClsValue())
                    .clsRating(rateMetric(page.getClsValue(), new BigDecimal("0.1"), new BigDecimal("0.25")))
                    .overallRating(page.hasgoodCoreWebVitals() ? "GOOD" : "NEEDS_IMPROVEMENT")
                    .build());
        }

        return builder.build();
    }

    private String rateMetric(BigDecimal value, BigDecimal goodThreshold, BigDecimal poorThreshold) {
        if (value == null) return null;
        if (value.compareTo(goodThreshold) <= 0) return "GOOD";
        if (value.compareTo(poorThreshold) <= 0) return "NEEDS_IMPROVEMENT";
        return "POOR";
    }

    private ExternalSeoIssueDto.ListItem mapToIssueListItem(ExternalSeoIssue issue) {
        return ExternalSeoIssueDto.ListItem.builder()
                .id(issue.getId())
                .issueType(issue.getIssueType())
                .category(issue.getCategory())
                .severity(issue.getSeverity())
                .title(issue.getTitle())
                .affectedUrl(issue.getAffectedUrl())
                .status(issue.getStatus())
                .occurrences(issue.getOccurrences())
                .firstDetectedAt(issue.getFirstDetectedAt())
                .build();
    }

    private ExternalSeoIssueDto.Response mapToIssueResponse(ExternalSeoIssue issue) {
        return ExternalSeoIssueDto.Response.builder()
                .id(issue.getId())
                .externalSiteId(issue.getExternalSiteId())
                .siteName(issue.getExternalSite() != null ? issue.getExternalSite().getName() : null)
                .auditId(issue.getAudit() != null ? issue.getAudit().getId() : null)
                .pageId(issue.getPageId())
                .issueType(issue.getIssueType())
                .category(issue.getCategory())
                .severity(issue.getSeverity())
                .title(issue.getTitle())
                .description(issue.getDescription())
                .affectedUrl(issue.getAffectedUrl())
                .affectedElement(issue.getAffectedElement())
                .recommendation(issue.getRecommendation())
                .fixEffort(issue.getFixEffort())
                .fixImpact(issue.getFixImpact())
                .status(issue.getStatus())
                .notes(issue.getNotes())
                .occurrences(issue.getOccurrences())
                .firstDetectedAt(issue.getFirstDetectedAt())
                .lastDetectedAt(issue.getLastDetectedAt())
                .acknowledgedAt(issue.getAcknowledgedAt())
                .createdAt(issue.getCreatedAt())
                .build();
    }
}
