package com.growlyt.module.external.service.integration;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.external.entity.*;
import com.growlyt.module.external.repository.*;
import com.growlyt.module.external.service.*;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * External Site Feature Integration Service (INT-166).
 * Orchestrates integration between external sites and Growlyt's feature modules:
 * - Competitor Analysis
 * - CRO/Conversion Optimization
 * - Local SEO
 * - Reporting/Analytics
 * - Social Distribution
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalFeatureIntegrationService {

    private final ExternalSiteRepository siteRepository;
    private final ExternalSeoAuditRepository auditRepository;
    private final ExternalPageRepository pageRepository;
    private final ExternalSeoIssueRepository issueRepository;
    private final EmbedFormRepository formRepository;
    private final ExternalLeadRepository leadRepository;
    private final CmsConnectionRepository connectionRepository;
    private final CmsPublishLogRepository publishLogRepository;
    private final PageSpeedIntegrationService pageSpeedService;
    private final AuditService auditService;

    // ==================== Site Overview & Dashboard ====================

    /**
     * Get comprehensive dashboard data for an external site.
     */
    @Transactional(readOnly = true)
    public SiteDashboard getSiteDashboard(UUID organizationId, UUID siteId) {
        ExternalSite site = validateSite(organizationId, siteId);

        // Get latest audit
        ExternalSeoAudit latestAudit = auditRepository.findLatestByExternalSiteId(siteId)
                .orElse(null);

        // Get page stats
        PageStats pageStats = getPageStats(siteId);

        // Get issue summary
        IssueSummary issueSummary = getIssueSummary(siteId);

        // Get form stats
        FormStats formStats = getFormStats(siteId);

        // Get publishing stats
        PublishStats publishStats = getPublishStats(siteId);

        // Get connection status
        ConnectionStatus connectionStatus = getConnectionStatus(siteId);

        return SiteDashboard.builder()
                .siteId(siteId)
                .siteName(site.getName())
                .siteUrl(site.getSiteUrl())
                .siteType(site.getSiteType())
                .isActive(site.getIsActive())
                .lastCrawledAt(site.getLastCrawlAt())
                .lastPublishedAt(site.getLastPublishAt())
                .seoScore(latestAudit != null ? latestAudit.getOverallScore() : null)
                .seoScoreChange(calculateScoreChange(siteId))
                .pageStats(pageStats)
                .issueSummary(issueSummary)
                .formStats(formStats)
                .publishStats(publishStats)
                .connectionStatus(connectionStatus)
                .generatedAt(Instant.now())
                .build();
    }

    /**
     * Get performance trends over time.
     */
    @Transactional(readOnly = true)
    public PerformanceTrends getPerformanceTrends(
            UUID organizationId,
            UUID siteId,
            LocalDate startDate,
            LocalDate endDate) {

        validateSite(organizationId, siteId);

        List<ExternalSeoAudit> audits = auditRepository.findByExternalSiteIdAndDateRange(
                siteId,
                startDate.atStartOfDay().toInstant(java.time.ZoneOffset.UTC),
                endDate.plusDays(1).atStartOfDay().toInstant(java.time.ZoneOffset.UTC)
        );

        List<TrendPoint> seoScoreTrend = audits.stream()
                .map(a -> TrendPoint.builder()
                        .date(a.getCreatedAt())
                        .value(BigDecimal.valueOf(a.getOverallScore()))
                        .build())
                .toList();

        List<TrendPoint> issuesTrend = audits.stream()
                .map(a -> TrendPoint.builder()
                        .date(a.getCreatedAt())
                        .value(BigDecimal.valueOf(a.getTotalIssues()))
                        .build())
                .toList();

        return PerformanceTrends.builder()
                .siteId(siteId)
                .startDate(startDate)
                .endDate(endDate)
                .seoScoreTrend(seoScoreTrend)
                .issuesTrend(issuesTrend)
                .pagesCrawledTrend(List.of()) // Implement if needed
                .leadsTrend(getLeadsTrend(siteId, startDate, endDate))
                .build();
    }

    // ==================== SEO Integration ====================

    /**
     * Run comprehensive SEO analysis including PageSpeed.
     */
    @Transactional
    public SeoAnalysisResult runComprehensiveSeoAnalysis(
            UUID organizationId,
            UUID siteId,
            boolean includePageSpeed) {

        ExternalSite site = validateSite(organizationId, siteId);

        log.info("Running comprehensive SEO analysis for site: {}", site.getName());

        // Get latest audit data
        ExternalSeoAudit latestAudit = auditRepository.findLatestByExternalSiteId(siteId)
                .orElse(null);

        SeoAnalysisResult.SeoAnalysisResultBuilder builder = SeoAnalysisResult.builder()
                .siteId(siteId)
                .siteName(site.getName())
                .analyzedAt(Instant.now());

        if (latestAudit != null) {
            builder.overallScore(latestAudit.getOverallScore())
                    .technicalScore(latestAudit.getTechnicalScore())
                    .contentScore(latestAudit.getContentScore())
                    .performanceScore(latestAudit.getPerformanceScore())
                    .mobileScore(latestAudit.getMobileScore())
                    .securityScore(latestAudit.getSecurityScore())
                    .accessibilityScore(latestAudit.getAccessibilityScore())
                    .pagesCrawled(latestAudit.getPagesCrawled())
                    .pagesDiscovered(latestAudit.getPagesDiscovered())
                    .criticalIssues(latestAudit.getCriticalIssues())
                    .highIssues(latestAudit.getHighIssues())
                    .mediumIssues(latestAudit.getMediumIssues())
                    .lowIssues(latestAudit.getLowIssues());
        }

        // Include PageSpeed data if requested
        if (includePageSpeed) {
            try {
                PageSpeedIntegrationService.ComprehensiveAnalysis pageSpeedData =
                        pageSpeedService.analyzeComprehensive(site.getSiteUrl());
                builder.pageSpeedAnalysis(pageSpeedData);
            } catch (Exception e) {
                log.warn("PageSpeed analysis failed: {}", e.getMessage());
            }
        }

        // Get top issues
        List<ExternalSeoIssue> topIssues = issueRepository.findTopIssuesBySite(siteId, Pageable.ofSize(10));
        builder.topIssues(topIssues.stream()
                .map(this::mapToIssueDto)
                .toList());

        return builder.build();
    }

    /**
     * Get Core Web Vitals for the site.
     */
    public PageSpeedIntegrationService.CoreWebVitals getCoreWebVitals(
            UUID organizationId,
            UUID siteId) {

        ExternalSite site = validateSite(organizationId, siteId);
        return pageSpeedService.getCoreWebVitals(site.getSiteUrl());
    }

    // ==================== Content Integration ====================

    /**
     * Get content performance metrics for external site pages.
     */
    @Transactional(readOnly = true)
    public ContentPerformance getContentPerformance(UUID organizationId, UUID siteId) {
        validateSite(organizationId, siteId);

        List<ExternalPage> pages = pageRepository.findByExternalSiteId(siteId);

        // Calculate metrics
        int totalPages = pages.size();
        int indexablePages = (int) pages.stream().filter(p -> Boolean.TRUE.equals(p.getIsIndexable())).count();

        double avgWordCount = pages.stream()
                .filter(p -> p.getWordCount() != null && p.getWordCount() > 0)
                .mapToInt(ExternalPage::getWordCount)
                .average()
                .orElse(0);

        double avgReadingTime = pages.stream()
                .filter(p -> p.getReadingTimeMinutes() != null)
                .mapToInt(ExternalPage::getReadingTimeMinutes)
                .average()
                .orElse(0);

        // Pages with issues
        int pagesWithSeoIssues = (int) pages.stream()
                .filter(p -> p.getIssueCount() != null && p.getIssueCount() > 0)
                .count();

        // Content quality distribution
        Map<String, Integer> qualityDistribution = new HashMap<>();
        qualityDistribution.put("excellent", (int) pages.stream().filter(p -> p.getWordCount() != null && p.getWordCount() >= 1500).count());
        qualityDistribution.put("good", (int) pages.stream().filter(p -> p.getWordCount() != null && p.getWordCount() >= 800 && p.getWordCount() < 1500).count());
        qualityDistribution.put("thin", (int) pages.stream().filter(p -> p.getWordCount() != null && p.getWordCount() < 300).count());
        qualityDistribution.put("moderate", totalPages - qualityDistribution.get("excellent") - qualityDistribution.get("good") - qualityDistribution.get("thin"));

        // Top performing pages
        List<PagePerformance> topPages = pages.stream()
                .filter(p -> p.getWordCount() != null)
                .sorted((a, b) -> Integer.compare(b.getWordCount(), a.getWordCount()))
                .limit(10)
                .map(p -> PagePerformance.builder()
                        .url(p.getUrl())
                        .title(p.getTitle())
                        .wordCount(p.getWordCount())
                        .readingTime(p.getReadingTimeMinutes())
                        .issueCount(p.getIssueCount())
                        .isIndexable(p.getIsIndexable())
                        .build())
                .toList();

        return ContentPerformance.builder()
                .siteId(siteId)
                .totalPages(totalPages)
                .indexablePages(indexablePages)
                .avgWordCount((int) avgWordCount)
                .avgReadingTimeMinutes((int) avgReadingTime)
                .pagesWithSeoIssues(pagesWithSeoIssues)
                .qualityDistribution(qualityDistribution)
                .topPerformingPages(topPages)
                .build();
    }

    // ==================== Lead & Form Integration ====================

    /**
     * Get lead analytics for external site.
     */
    @Transactional(readOnly = true)
    public LeadAnalytics getLeadAnalytics(
            UUID organizationId,
            UUID siteId,
            LocalDate startDate,
            LocalDate endDate) {

        validateSite(organizationId, siteId);

        // Get leads in date range
        Instant start = startDate.atStartOfDay().toInstant(java.time.ZoneOffset.UTC);
        Instant end = endDate.plusDays(1).atStartOfDay().toInstant(java.time.ZoneOffset.UTC);

        List<ExternalLead> leads = leadRepository.findByExternalSiteIdAndDateRange(siteId, start, end);

        // Calculate metrics
        long totalLeads = leads.size();
        long newLeads = leads.stream().filter(l -> "NEW".equals(l.getStatus())).count();
        long qualifiedLeads = leads.stream().filter(l -> "QUALIFIED".equals(l.getStatus())).count();
        long convertedLeads = leads.stream().filter(l -> "CONVERTED".equals(l.getStatus())).count();

        // Lead sources
        Map<String, Long> bySource = leads.stream()
                .filter(l -> l.getUtmSource() != null)
                .collect(Collectors.groupingBy(ExternalLead::getUtmSource, Collectors.counting()));

        // Lead by form
        Map<String, Long> byForm = leads.stream()
                .filter(l -> l.getEmbedFormId() != null)
                .collect(Collectors.groupingBy(
                        l -> l.getEmbedFormId().toString(),
                        Collectors.counting()
                ));

        // Conversion rate
        BigDecimal conversionRate = BigDecimal.ZERO;
        List<EmbedForm> forms = formRepository.findByExternalSiteId(siteId);
        long totalViews = forms.stream().mapToLong(f -> f.getViewCount() != null ? f.getViewCount() : 0).sum();
        if (totalViews > 0) {
            conversionRate = BigDecimal.valueOf((double) totalLeads / totalViews * 100)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        return LeadAnalytics.builder()
                .siteId(siteId)
                .startDate(startDate)
                .endDate(endDate)
                .totalLeads(totalLeads)
                .newLeads(newLeads)
                .qualifiedLeads(qualifiedLeads)
                .convertedLeads(convertedLeads)
                .conversionRate(conversionRate)
                .leadsBySource(bySource)
                .leadsByForm(byForm)
                .trend(getLeadsTrend(siteId, startDate, endDate))
                .build();
    }

    // ==================== Publishing Integration ====================

    /**
     * Get publishing analytics for external site.
     */
    @Transactional(readOnly = true)
    public PublishingAnalytics getPublishingAnalytics(UUID organizationId, UUID siteId) {
        validateSite(organizationId, siteId);

        List<CmsPublishLog> publishLogs = publishLogRepository.findByExternalSiteId(siteId);

        long totalPublished = publishLogs.stream()
                .filter(l -> l.getStatusEnum() == CmsPublishStatus.PUBLISHED)
                .count();

        long totalFailed = publishLogs.stream()
                .filter(l -> l.getStatusEnum() == CmsPublishStatus.FAILED)
                .count();

        // By status
        Map<String, Long> byStatus = publishLogs.stream()
                .collect(Collectors.groupingBy(
                        CmsPublishLog::getStatus,
                        Collectors.counting()
                ));

        // Recent activity
        List<PublishActivity> recentActivity = publishLogs.stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(10)
                .map(l -> PublishActivity.builder()
                        .publishId(l.getId())
                        .title(l.getTitle())
                        .status(l.getStatus())
                        .publishedUrl(l.getPublishedUrl())
                        .publishedAt(l.getPublishedAt())
                        .errorMessage(l.getErrorMessage())
                        .build())
                .toList();

        // Success rate
        BigDecimal successRate = BigDecimal.ZERO;
        if (!publishLogs.isEmpty()) {
            successRate = BigDecimal.valueOf((double) totalPublished / publishLogs.size() * 100)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        return PublishingAnalytics.builder()
                .siteId(siteId)
                .totalPublished(totalPublished)
                .totalFailed(totalFailed)
                .successRate(successRate)
                .byStatus(byStatus)
                .recentActivity(recentActivity)
                .build();
    }

    // ==================== Health Check ====================

    /**
     * Run health check on all integrations for a site.
     */
    @Transactional
    public SiteHealthCheck runHealthCheck(UUID organizationId, UUID siteId) {
        ExternalSite site = validateSite(organizationId, siteId);

        List<HealthCheckItem> checks = new ArrayList<>();

        // CMS Connection Check
        connectionRepository.findByExternalSiteId(siteId).ifPresent(connection -> {
            boolean healthy = connection.isConnected();
            checks.add(HealthCheckItem.builder()
                    .name("CMS Connection")
                    .category("INTEGRATION")
                    .healthy(healthy)
                    .status(connection.getStatus())
                    .message(healthy ? "Connected to " + connection.getCmsType() : connection.getErrorMessage())
                    .lastChecked(connection.getLastVerifiedAt())
                    .build());
        });

        // SEO Audit Check
        auditRepository.findLatestByExternalSiteId(siteId).ifPresent(audit -> {
            boolean healthy = "COMPLETED".equals(audit.getStatus());
            boolean isRecent = audit.getCompletedAt() != null &&
                    audit.getCompletedAt().isAfter(Instant.now().minus(7, ChronoUnit.DAYS));

            checks.add(HealthCheckItem.builder()
                    .name("SEO Audit")
                    .category("SEO")
                    .healthy(healthy && isRecent)
                    .status(audit.getStatus())
                    .message(healthy ?
                            "Last audit completed " + formatTimeAgo(audit.getCompletedAt()) :
                            "Audit status: " + audit.getStatus())
                    .lastChecked(audit.getCompletedAt())
                    .build());
        });

        // Embed Forms Check
        List<EmbedForm> forms = formRepository.findByExternalSiteId(siteId);
        int activeForms = (int) forms.stream().filter(EmbedForm::getIsActive).count();
        checks.add(HealthCheckItem.builder()
                .name("Embed Forms")
                .category("FORMS")
                .healthy(activeForms > 0)
                .status(activeForms + " active forms")
                .message(activeForms > 0 ? "Lead capture forms are active" : "No active forms")
                .lastChecked(Instant.now())
                .build());

        // SSL Check
        boolean sslValid = site.getSiteUrl().startsWith("https://");
        checks.add(HealthCheckItem.builder()
                .name("SSL Certificate")
                .category("SECURITY")
                .healthy(sslValid)
                .status(sslValid ? "VALID" : "NOT_SECURE")
                .message(sslValid ? "Site uses HTTPS" : "Site does not use HTTPS")
                .lastChecked(Instant.now())
                .build());

        // Calculate overall health
        int healthyCount = (int) checks.stream().filter(HealthCheckItem::healthy).count();
        int totalChecks = checks.size();
        String overallStatus = healthyCount == totalChecks ? "HEALTHY" :
                healthyCount > totalChecks / 2 ? "DEGRADED" : "UNHEALTHY";

        return SiteHealthCheck.builder()
                .siteId(siteId)
                .siteName(site.getName())
                .overallStatus(overallStatus)
                .healthyChecks(healthyCount)
                .totalChecks(totalChecks)
                .checks(checks)
                .checkedAt(Instant.now())
                .build();
    }

    // ==================== Private Helper Methods ====================

    private ExternalSite validateSite(UUID organizationId, UUID siteId) {
        return siteRepository.findByOrganizationIdAndId(organizationId, siteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));
    }

    private PageStats getPageStats(UUID siteId) {
        List<ExternalPage> pages = pageRepository.findByExternalSiteId(siteId);
        int total = pages.size();
        int indexed = (int) pages.stream().filter(p -> Boolean.TRUE.equals(p.getIsIndexable())).count();
        int withIssues = (int) pages.stream().filter(p -> p.getIssueCount() != null && p.getIssueCount() > 0).count();

        return PageStats.builder()
                .totalPages(total)
                .indexedPages(indexed)
                .pagesWithIssues(withIssues)
                .build();
    }

    private IssueSummary getIssueSummary(UUID siteId) {
        List<ExternalSeoIssue> issues = issueRepository.findByExternalSiteIdAndStatus(siteId, "OPEN");

        int critical = (int) issues.stream().filter(i -> "CRITICAL".equals(i.getSeverity())).count();
        int high = (int) issues.stream().filter(i -> "HIGH".equals(i.getSeverity())).count();
        int medium = (int) issues.stream().filter(i -> "MEDIUM".equals(i.getSeverity())).count();
        int low = (int) issues.stream().filter(i -> "LOW".equals(i.getSeverity())).count();

        return IssueSummary.builder()
                .totalIssues(issues.size())
                .criticalIssues(critical)
                .highIssues(high)
                .mediumIssues(medium)
                .lowIssues(low)
                .build();
    }

    private FormStats getFormStats(UUID siteId) {
        List<EmbedForm> forms = formRepository.findByExternalSiteId(siteId);
        int total = forms.size();
        int active = (int) forms.stream().filter(EmbedForm::getIsActive).count();
        long submissions = forms.stream().mapToLong(f -> f.getSubmissionCount() != null ? f.getSubmissionCount() : 0).sum();
        long views = forms.stream().mapToLong(f -> f.getViewCount() != null ? f.getViewCount() : 0).sum();

        return FormStats.builder()
                .totalForms(total)
                .activeForms(active)
                .totalSubmissions(submissions)
                .totalViews(views)
                .build();
    }

    private PublishStats getPublishStats(UUID siteId) {
        List<CmsPublishLog> logs = publishLogRepository.findByExternalSiteId(siteId);
        long published = logs.stream().filter(l -> l.getStatusEnum() == CmsPublishStatus.PUBLISHED).count();
        long pending = logs.stream().filter(l -> l.getStatusEnum() == CmsPublishStatus.PENDING).count();
        long failed = logs.stream().filter(l -> l.getStatusEnum() == CmsPublishStatus.FAILED).count();

        return PublishStats.builder()
                .totalPublished(published)
                .pendingPublish(pending)
                .failedPublish(failed)
                .build();
    }

    private ConnectionStatus getConnectionStatus(UUID siteId) {
        return connectionRepository.findByExternalSiteId(siteId)
                .map(conn -> ConnectionStatus.builder()
                        .connected(conn.isConnected())
                        .cmsType(conn.getCmsType())
                        .status(conn.getStatus())
                        .lastVerified(conn.getLastVerifiedAt())
                        .errorMessage(conn.getErrorMessage())
                        .build())
                .orElse(ConnectionStatus.builder()
                        .connected(false)
                        .status("NOT_CONNECTED")
                        .build());
    }

    private Integer calculateScoreChange(UUID siteId) {
        // Get latest two audits by querying with limit 2
        List<ExternalSeoAudit> audits = auditRepository.findByExternalSiteIdAndDateRange(
                siteId, Instant.now().minus(365, ChronoUnit.DAYS), Instant.now());
        if (audits.size() < 2) return null;
        // Assuming sorted by date, get the two most recent
        audits.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        return audits.get(0).getOverallScore() - audits.get(1).getOverallScore();
    }

    private List<TrendPoint> getLeadsTrend(UUID siteId, LocalDate startDate, LocalDate endDate) {
        List<ExternalLead> leads = leadRepository.findByExternalSiteIdAndDateRange(
                siteId,
                startDate.atStartOfDay().toInstant(java.time.ZoneOffset.UTC),
                endDate.atStartOfDay().toInstant(java.time.ZoneOffset.UTC)
        );

        // Group by day and count
        Map<LocalDate, Long> dailyCounts = leads.stream()
                .collect(Collectors.groupingBy(
                        l -> l.getCreatedAt().atZone(java.time.ZoneOffset.UTC).toLocalDate(),
                        Collectors.counting()
                ));

        return dailyCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> TrendPoint.builder()
                        .date(entry.getKey().atStartOfDay().toInstant(java.time.ZoneOffset.UTC))
                        .value(BigDecimal.valueOf(entry.getValue()))
                        .build())
                .toList();
    }

    private IssueDto mapToIssueDto(ExternalSeoIssue issue) {
        return IssueDto.builder()
                .id(issue.getId())
                .issueType(issue.getIssueType())
                .category(issue.getCategory())
                .severity(issue.getSeverity())
                .title(issue.getTitle())
                .description(issue.getDescription())
                .recommendation(issue.getRecommendation())
                .affectedUrl(issue.getAffectedUrl())
                .status(issue.getStatus())
                .build();
    }

    private String formatTimeAgo(Instant instant) {
        if (instant == null) return "unknown";
        long hours = ChronoUnit.HOURS.between(instant, Instant.now());
        if (hours < 24) return hours + " hours ago";
        long days = ChronoUnit.DAYS.between(instant, Instant.now());
        return days + " days ago";
    }

    // ==================== DTOs ====================

    @lombok.Builder
    public record SiteDashboard(
            UUID siteId,
            String siteName,
            String siteUrl,
            String siteType,
            Boolean isActive,
            Instant lastCrawledAt,
            Instant lastPublishedAt,
            Integer seoScore,
            Integer seoScoreChange,
            PageStats pageStats,
            IssueSummary issueSummary,
            FormStats formStats,
            PublishStats publishStats,
            ConnectionStatus connectionStatus,
            Instant generatedAt
    ) {}

    @lombok.Builder
    public record PageStats(int totalPages, int indexedPages, int pagesWithIssues) {}

    @lombok.Builder
    public record IssueSummary(int totalIssues, int criticalIssues, int highIssues, int mediumIssues, int lowIssues) {}

    @lombok.Builder
    public record FormStats(int totalForms, int activeForms, long totalSubmissions, long totalViews) {}

    @lombok.Builder
    public record PublishStats(long totalPublished, long pendingPublish, long failedPublish) {}

    @lombok.Builder
    public record ConnectionStatus(boolean connected, String cmsType, String status, Instant lastVerified, String errorMessage) {}

    @lombok.Builder
    public record PerformanceTrends(
            UUID siteId,
            LocalDate startDate,
            LocalDate endDate,
            List<TrendPoint> seoScoreTrend,
            List<TrendPoint> issuesTrend,
            List<TrendPoint> pagesCrawledTrend,
            List<TrendPoint> leadsTrend
    ) {}

    @lombok.Builder
    public record TrendPoint(Instant date, BigDecimal value) {}

    @lombok.Builder
    public record SeoAnalysisResult(
            UUID siteId,
            String siteName,
            Instant analyzedAt,
            Integer overallScore,
            Integer technicalScore,
            Integer contentScore,
            Integer performanceScore,
            Integer mobileScore,
            Integer securityScore,
            Integer accessibilityScore,
            Integer pagesCrawled,
            Integer pagesDiscovered,
            Integer criticalIssues,
            Integer highIssues,
            Integer mediumIssues,
            Integer lowIssues,
            List<IssueDto> topIssues,
            PageSpeedIntegrationService.ComprehensiveAnalysis pageSpeedAnalysis
    ) {}

    @lombok.Builder
    public record IssueDto(
            UUID id,
            String issueType,
            String category,
            String severity,
            String title,
            String description,
            String recommendation,
            String affectedUrl,
            String status
    ) {}

    @lombok.Builder
    public record ContentPerformance(
            UUID siteId,
            int totalPages,
            int indexablePages,
            int avgWordCount,
            int avgReadingTimeMinutes,
            int pagesWithSeoIssues,
            Map<String, Integer> qualityDistribution,
            List<PagePerformance> topPerformingPages
    ) {}

    @lombok.Builder
    public record PagePerformance(
            String url,
            String title,
            Integer wordCount,
            Integer readingTime,
            Integer issueCount,
            Boolean isIndexable
    ) {}

    @lombok.Builder
    public record LeadAnalytics(
            UUID siteId,
            LocalDate startDate,
            LocalDate endDate,
            long totalLeads,
            long newLeads,
            long qualifiedLeads,
            long convertedLeads,
            BigDecimal conversionRate,
            Map<String, Long> leadsBySource,
            Map<String, Long> leadsByForm,
            List<TrendPoint> trend
    ) {}

    @lombok.Builder
    public record PublishingAnalytics(
            UUID siteId,
            long totalPublished,
            long totalFailed,
            BigDecimal successRate,
            Map<String, Long> byStatus,
            List<PublishActivity> recentActivity
    ) {}

    @lombok.Builder
    public record PublishActivity(
            UUID publishId,
            String title,
            String status,
            String publishedUrl,
            Instant publishedAt,
            String errorMessage
    ) {}

    @lombok.Builder
    public record SiteHealthCheck(
            UUID siteId,
            String siteName,
            String overallStatus,
            int healthyChecks,
            int totalChecks,
            List<HealthCheckItem> checks,
            Instant checkedAt
    ) {}

    @lombok.Builder
    public record HealthCheckItem(
            String name,
            String category,
            boolean healthy,
            String status,
            String message,
            Instant lastChecked
    ) {}
}
