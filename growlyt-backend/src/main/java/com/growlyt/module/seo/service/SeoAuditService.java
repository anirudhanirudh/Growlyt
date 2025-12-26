package com.growlyt.module.seo.service;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.*;
import com.growlyt.module.seo.mapper.SeoAuditMapper;
import com.growlyt.module.seo.mapper.CrawlResultMapper;
import com.growlyt.module.seo.repository.*;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.entity.WebsitePage;
import com.growlyt.module.website.repository.WebsitePageRepository;
import com.growlyt.module.website.repository.WebsiteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Service for SEO audit operations and site crawling.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeoAuditService {

    private final SeoAuditRepository auditRepository;
    private final SeoIssueRepository issueRepository;
    private final CrawlResultRepository crawlResultRepository;
    private final SeoHealthHistoryRepository healthHistoryRepository;
    private final SeoIssueTypeRepository issueTypeRepository;
    private final WebsiteRepository websiteRepository;
    private final WebsitePageRepository pageRepository;
    private final OrganizationRepository organizationRepository;
    private final SeoAuditMapper auditMapper;
    private final CrawlResultMapper crawlResultMapper;

    /**
     * Start a new SEO audit for a website.
     */
    @Transactional
    public SeoAuditResponse startAudit(UUID organizationId, StartAuditRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        Website website = websiteRepository.findById(request.getWebsiteId())
                .orElseThrow(() -> new EntityNotFoundException("Website not found: " + request.getWebsiteId()));

        // Check if there's already an in-progress audit
        if (auditRepository.existsByWebsiteIdAndStatus(website.getId(), CrawlStatus.IN_PROGRESS)) {
            throw new IllegalStateException("An audit is already in progress for this website");
        }

        // Create audit record
        SeoAudit audit = SeoAudit.builder()
                .organization(organization)
                .website(website)
                .auditType(request.getAuditType())
                .triggerType("MANUAL")
                .status(CrawlStatus.PENDING)
                .build();

        audit = auditRepository.save(audit);

        // Start async crawling
        runAuditAsync(audit.getId(), request.getMaxPages());

        return auditMapper.toResponse(audit);
    }

    /**
     * Run the audit asynchronously.
     */
    @Async
    public void runAuditAsync(UUID auditId, Integer maxPages) {
        try {
            SeoAudit audit = auditRepository.findById(auditId)
                    .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + auditId));

            audit.startAudit();
            auditRepository.save(audit);

            // Perform crawl and analysis
            performCrawl(audit, maxPages != null ? maxPages : 100);

            // Calculate scores
            calculateScores(audit);

            // Complete the audit
            audit.completeAudit();
            auditRepository.save(audit);

            // Record health history
            recordHealthHistory(audit);

            log.info("Completed SEO audit {} for website {}", auditId, audit.getWebsite().getId());
        } catch (Exception e) {
            log.error("Failed to complete SEO audit {}: {}", auditId, e.getMessage(), e);
            try {
                SeoAudit audit = auditRepository.findById(auditId).orElse(null);
                if (audit != null) {
                    audit.failAudit(e.getMessage());
                    auditRepository.save(audit);
                }
            } catch (Exception ex) {
                log.error("Failed to update audit status: {}", ex.getMessage());
            }
        }
    }

    /**
     * Perform the website crawl.
     */
    private void performCrawl(SeoAudit audit, int maxPages) {
        Website website = audit.getWebsite();
        List<WebsitePage> pages = pageRepository.findByWebsite_IdOrderBySortOrderAsc(website.getId());

        int crawledCount = 0;
        int pagesWithIssues = 0;
        List<SeoIssue> allIssues = new ArrayList<>();

        for (WebsitePage page : pages) {
            if (crawledCount >= maxPages) break;

            String pageUrl = buildPageUrl(website, page);
            CrawlResult result = crawlPage(audit, website, page, pageUrl);
            crawlResultRepository.save(result);

            // Detect issues for this page
            List<SeoIssue> pageIssues = detectIssues(audit, website, page, result);
            if (!pageIssues.isEmpty()) {
                pagesWithIssues++;
                allIssues.addAll(pageIssues);
            }

            crawledCount++;
        }

        // Save all issues
        if (!allIssues.isEmpty()) {
            issueRepository.saveAll(allIssues);
        }

        // Update audit stats
        audit.setPagesCrawled(crawledCount);
        audit.setPagesWithIssues(pagesWithIssues);
        audit.setTotalIssues(allIssues.size());
        audit.setCriticalIssues((int) allIssues.stream().filter(i -> i.getSeverity() == SeoIssueSeverity.CRITICAL).count());
        audit.setHighIssues((int) allIssues.stream().filter(i -> i.getSeverity() == SeoIssueSeverity.HIGH).count());
        audit.setMediumIssues((int) allIssues.stream().filter(i -> i.getSeverity() == SeoIssueSeverity.MEDIUM).count());
        audit.setLowIssues((int) allIssues.stream().filter(i -> i.getSeverity() == SeoIssueSeverity.LOW).count());
    }

    /**
     * Crawl a single page and collect data.
     */
    private CrawlResult crawlPage(SeoAudit audit, Website website, WebsitePage page, String url) {
        // In a real implementation, this would make HTTP requests and parse HTML
        // For now, we'll analyze the page data we have

        Map<String, Object> headingStructure = new HashMap<>();
        headingStructure.put("h1Count", 1);
        headingStructure.put("h2Count", page.getSections() != null ? page.getSections().size() : 0);

        return CrawlResult.builder()
                .audit(audit)
                .website(website)
                .page(page)
                .url(url)
                .statusCode(200)
                .contentType("text/html")
                .title(page.getMetaTitle() != null ? page.getMetaTitle() : page.getTitle())
                .metaDescription(page.getMetaDescription())
                .canonicalUrl(url)
                .wordCount(estimateWordCount(page))
                .headingStructure(headingStructure)
                .internalLinks(countInternalLinks(page))
                .externalLinks(0)
                .imagesCount(countImages(page))
                .imagesWithoutAlt(countImagesWithoutAlt(page))
                .pageSizeBytes(estimatePageSize(page))
                .loadTimeMs(200) // Simulated
                .isMobileFriendly(true)
                .hasStructuredData(false) // Will be detected during actual crawl
                .hasHttps(true)
                .hasMixedContent(false)
                .crawledAt(Instant.now())
                .build();
    }

    /**
     * Detect SEO issues for a crawled page.
     */
    private List<SeoIssue> detectIssues(SeoAudit audit, Website website, WebsitePage page, CrawlResult result) {
        List<SeoIssue> issues = new ArrayList<>();

        // Check for missing title
        if (result.getTitle() == null || result.getTitle().isBlank()) {
            issues.add(createIssue(audit, website, page, "MISSING_TITLE", result.getUrl()));
        } else if (result.getTitle().length() > 60) {
            issues.add(createIssue(audit, website, page, "TITLE_TOO_LONG", result.getUrl()));
        } else if (result.getTitle().length() < 30) {
            issues.add(createIssue(audit, website, page, "TITLE_TOO_SHORT", result.getUrl()));
        }

        // Check for missing meta description
        if (result.getMetaDescription() == null || result.getMetaDescription().isBlank()) {
            issues.add(createIssue(audit, website, page, "MISSING_META_DESCRIPTION", result.getUrl()));
        } else if (result.getMetaDescription().length() > 160) {
            issues.add(createIssue(audit, website, page, "META_DESCRIPTION_TOO_LONG", result.getUrl()));
        } else if (result.getMetaDescription().length() < 70) {
            issues.add(createIssue(audit, website, page, "META_DESCRIPTION_TOO_SHORT", result.getUrl()));
        }

        // Check for missing H1
        Map<String, Object> headings = result.getHeadingStructure();
        if (headings == null || headings.get("h1Count") == null || (int) headings.get("h1Count") == 0) {
            issues.add(createIssue(audit, website, page, "MISSING_H1", result.getUrl()));
        } else if ((int) headings.get("h1Count") > 1) {
            issues.add(createIssue(audit, website, page, "MULTIPLE_H1", result.getUrl()));
        }

        // Check for thin content
        if (result.getWordCount() != null && result.getWordCount() < 300) {
            issues.add(createIssue(audit, website, page, "THIN_CONTENT", result.getUrl()));
        }

        // Check for images without alt text
        if (result.getImagesWithoutAlt() != null && result.getImagesWithoutAlt() > 0) {
            issues.add(createIssue(audit, website, page, "MISSING_ALT_TEXT", result.getUrl()));
        }

        // Check for slow page load
        if (result.getLoadTimeMs() != null && result.getLoadTimeMs() > 3000) {
            issues.add(createIssue(audit, website, page, "SLOW_PAGE_LOAD", result.getUrl()));
        }

        // Check for large page size
        if (result.getPageSizeBytes() != null && result.getPageSizeBytes() > 3 * 1024 * 1024) {
            issues.add(createIssue(audit, website, page, "LARGE_PAGE_SIZE", result.getUrl()));
        }

        return issues;
    }

    /**
     * Create an SEO issue from a known issue type.
     */
    private SeoIssue createIssue(SeoAudit audit, Website website, WebsitePage page, String issueCode, String url) {
        SeoIssueType issueType = issueTypeRepository.findByIssueCode(issueCode)
                .orElse(null);

        if (issueType == null) {
            log.warn("Unknown issue type: {}", issueCode);
            return null;
        }

        // Check if this issue already exists for this URL
        Optional<SeoIssue> existingIssue = issueRepository.findByWebsiteIdAndIssueTypeAndAffectedUrl(
                website.getId(), issueCode, url);

        if (existingIssue.isPresent()) {
            SeoIssue existing = existingIssue.get();
            existing.setAudit(audit);
            existing.incrementOccurrence();
            return existing;
        }

        return SeoIssue.builder()
                .organization(audit.getOrganization())
                .website(website)
                .audit(audit)
                .page(page)
                .issueType(issueCode)
                .category(issueType.getCategory())
                .severity(issueType.getDefaultSeverity())
                .title(issueType.getTitle())
                .description(issueType.getDescription())
                .affectedUrl(url)
                .recommendation(issueType.getRecommendation())
                .autoFixable(issueType.getAutoFixable())
                .fixEffort(issueType.getFixEffort())
                .fixImpact(issueType.getFixImpact())
                .status(SeoIssueStatus.OPEN)
                .build();
    }

    /**
     * Calculate SEO scores for the audit.
     */
    private void calculateScores(SeoAudit audit) {
        long totalIssues = audit.getTotalIssues();
        long criticalIssues = audit.getCriticalIssues();
        long highIssues = audit.getHighIssues();
        long mediumIssues = audit.getMediumIssues();
        long lowIssues = audit.getLowIssues();

        // Calculate technical score (based on issue severity weighting)
        int technicalPenalty = (int) (criticalIssues * 20 + highIssues * 10 + mediumIssues * 5 + lowIssues * 2);
        audit.setTechnicalScore(Math.max(0, 100 - technicalPenalty));

        // Calculate content score based on content-related issues
        long contentIssues = issueRepository.countOpenIssuesByCategory(audit.getWebsite().getId(), "CONTENT");
        audit.setContentScore(Math.max(0, 100 - (int) (contentIssues * 10)));

        // Calculate performance score based on performance issues
        long perfIssues = issueRepository.countOpenIssuesByCategory(audit.getWebsite().getId(), "PERFORMANCE");
        audit.setPerformanceScore(Math.max(0, 100 - (int) (perfIssues * 15)));

        // Calculate mobile score
        long mobileIssues = issueRepository.countOpenIssuesByCategory(audit.getWebsite().getId(), "MOBILE");
        audit.setMobileScore(Math.max(0, 100 - (int) (mobileIssues * 15)));

        // Calculate security score
        long securityIssues = issueRepository.countOpenIssuesByCategory(audit.getWebsite().getId(), "SECURITY");
        audit.setSecurityScore(Math.max(0, 100 - (int) (securityIssues * 20)));

        // Calculate overall score
        audit.calculateOverallScore();

        // Build summary
        Map<String, Object> summary = new HashMap<>();
        summary.put("strengths", buildStrengths(audit));
        summary.put("weaknesses", buildWeaknesses(audit));
        summary.put("recommendations", buildRecommendations(audit));
        audit.setSummary(summary);
    }

    private List<String> buildStrengths(SeoAudit audit) {
        List<String> strengths = new ArrayList<>();
        if (audit.getTechnicalScore() >= 80) strengths.add("Strong technical SEO foundation");
        if (audit.getContentScore() >= 80) strengths.add("Well-optimized content");
        if (audit.getPerformanceScore() >= 80) strengths.add("Good page performance");
        if (audit.getMobileScore() >= 80) strengths.add("Mobile-friendly design");
        if (audit.getSecurityScore() >= 80) strengths.add("Secure website configuration");
        return strengths;
    }

    private List<String> buildWeaknesses(SeoAudit audit) {
        List<String> weaknesses = new ArrayList<>();
        if (audit.getTechnicalScore() < 60) weaknesses.add("Technical SEO needs improvement");
        if (audit.getContentScore() < 60) weaknesses.add("Content optimization required");
        if (audit.getPerformanceScore() < 60) weaknesses.add("Page speed issues detected");
        if (audit.getMobileScore() < 60) weaknesses.add("Mobile experience needs work");
        if (audit.getSecurityScore() < 60) weaknesses.add("Security improvements needed");
        return weaknesses;
    }

    private List<String> buildRecommendations(SeoAudit audit) {
        List<String> recommendations = new ArrayList<>();
        if (audit.getCriticalIssues() > 0) recommendations.add("Address " + audit.getCriticalIssues() + " critical issues immediately");
        if (audit.getHighIssues() > 0) recommendations.add("Fix " + audit.getHighIssues() + " high priority issues");
        return recommendations;
    }

    /**
     * Record daily health history.
     */
    private void recordHealthHistory(SeoAudit audit) {
        LocalDate today = LocalDate.now();
        Optional<SeoHealthHistory> existing = healthHistoryRepository.findByWebsiteIdAndRecordedDate(
                audit.getWebsite().getId(), today);

        SeoHealthHistory history;
        if (existing.isPresent()) {
            history = existing.get();
        } else {
            history = SeoHealthHistory.builder()
                    .organization(audit.getOrganization())
                    .website(audit.getWebsite())
                    .recordedDate(today)
                    .build();
        }

        history.setOverallScore(audit.getOverallScore());
        history.setTechnicalScore(audit.getTechnicalScore());
        history.setContentScore(audit.getContentScore());
        history.setPerformanceScore(audit.getPerformanceScore());
        history.setMobileScore(audit.getMobileScore());
        history.setSecurityScore(audit.getSecurityScore());
        history.setCriticalIssues(audit.getCriticalIssues());
        history.setHighIssues(audit.getHighIssues());
        history.setMediumIssues(audit.getMediumIssues());
        history.setLowIssues(audit.getLowIssues());
        history.setTotalPages(audit.getPagesCrawled());

        healthHistoryRepository.save(history);
    }

    // Helper methods
    private String buildPageUrl(Website website, WebsitePage page) {
        String domain = website.getCustomDomain() != null
                ? website.getCustomDomain()
                : website.getSubdomain() + ".growlyt.site";
        return "https://" + domain + "/" + page.getSlug();
    }

    private int estimateWordCount(WebsitePage page) {
        // Estimate based on sections - in reality would parse actual content
        return page.getSections() != null ? page.getSections().size() * 150 : 0;
    }

    private int countInternalLinks(WebsitePage page) {
        return page.getSections() != null ? page.getSections().size() : 0;
    }

    private int countImages(WebsitePage page) {
        return 0; // Would parse actual content
    }

    private int countImagesWithoutAlt(WebsitePage page) {
        return 0; // Would parse actual content
    }

    private int estimatePageSize(WebsitePage page) {
        return 50000; // Estimate 50KB
    }

    // Read operations

    @Transactional(readOnly = true)
    public SeoAuditResponse getAudit(UUID auditId) {
        SeoAudit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + auditId));
        return auditMapper.toResponse(audit);
    }

    @Transactional(readOnly = true)
    public Page<SeoAuditResponse> getAudits(UUID organizationId, Pageable pageable) {
        return auditRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId, pageable)
                .map(auditMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<SeoAuditResponse> getWebsiteAudits(UUID websiteId, Pageable pageable) {
        return auditRepository.findByWebsiteIdOrderByCreatedAtDesc(websiteId, pageable)
                .map(auditMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public SeoAuditResponse getLatestAudit(UUID websiteId) {
        return auditRepository.findFirstByWebsiteIdAndStatusOrderByCreatedAtDesc(websiteId, CrawlStatus.COMPLETED)
                .map(auditMapper::toResponse)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<CrawlResultResponse> getCrawlResults(UUID auditId) {
        return crawlResultMapper.toResponseList(crawlResultRepository.findByAuditId(auditId));
    }
}
