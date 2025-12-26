package com.growlyt.module.seo.service;

import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.*;
import com.growlyt.module.seo.mapper.SeoHealthHistoryMapper;
import com.growlyt.module.seo.mapper.SeoIssueMapper;
import com.growlyt.module.seo.repository.*;
import com.growlyt.module.website.repository.WebsiteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for SEO health monitoring and reporting.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeoHealthService {

    private final SeoAuditRepository auditRepository;
    private final SeoIssueRepository issueRepository;
    private final CoreWebVitalsRepository vitalsRepository;
    private final IndexStatusRepository indexStatusRepository;
    private final SeoHealthHistoryRepository healthHistoryRepository;
    private final WebsiteRepository websiteRepository;
    private final SeoIssueMapper issueMapper;
    private final SeoHealthHistoryMapper historyMapper;

    /**
     * Get comprehensive SEO health report for a website.
     */
    @Transactional(readOnly = true)
    public SeoHealthResponse getHealthReport(UUID websiteId) {
        if (!websiteRepository.existsById(websiteId)) {
            throw new EntityNotFoundException("Website not found: " + websiteId);
        }

        // Get latest audit
        Optional<SeoAudit> latestAudit = auditRepository.findFirstByWebsiteIdAndStatusOrderByCreatedAtDesc(
                websiteId, CrawlStatus.COMPLETED);

        // Get previous audit for comparison
        List<SeoAudit> recentAudits = auditRepository.findRecentCompletedAudits(websiteId, PageRequest.of(0, 2));
        SeoAudit previousAudit = recentAudits.size() > 1 ? recentAudits.get(1) : null;

        // Build scores
        Integer overallScore = latestAudit.map(SeoAudit::getOverallScore).orElse(null);
        Integer technicalScore = latestAudit.map(SeoAudit::getTechnicalScore).orElse(null);
        Integer contentScore = latestAudit.map(SeoAudit::getContentScore).orElse(null);
        Integer performanceScore = latestAudit.map(SeoAudit::getPerformanceScore).orElse(null);
        Integer mobileScore = latestAudit.map(SeoAudit::getMobileScore).orElse(null);
        Integer securityScore = latestAudit.map(SeoAudit::getSecurityScore).orElse(null);

        // Calculate score changes
        Integer overallChange = calculateChange(overallScore, previousAudit != null ? previousAudit.getOverallScore() : null);
        Integer technicalChange = calculateChange(technicalScore, previousAudit != null ? previousAudit.getTechnicalScore() : null);
        Integer contentChange = calculateChange(contentScore, previousAudit != null ? previousAudit.getContentScore() : null);
        Integer performanceChange = calculateChange(performanceScore, previousAudit != null ? previousAudit.getPerformanceScore() : null);
        Integer mobileChange = calculateChange(mobileScore, previousAudit != null ? previousAudit.getMobileScore() : null);
        Integer securityChange = calculateChange(securityScore, previousAudit != null ? previousAudit.getSecurityScore() : null);

        // Build issue summary
        SeoHealthResponse.IssueSummary issueSummary = buildIssueSummary(websiteId);

        // Build category breakdown
        List<SeoHealthResponse.CategoryScore> categoryBreakdown = buildCategoryBreakdown(websiteId);

        // Get top issues
        List<SeoIssue> topIssuesList = issueRepository.findOpenIssuesBySeverity(websiteId, PageRequest.of(0, 5));
        List<SeoIssueResponse> topIssues = issueMapper.toResponseList(topIssuesList);

        // Get Core Web Vitals summary
        SeoHealthResponse.CoreWebVitalsSummary cwvSummary = buildCoreWebVitalsSummary(websiteId);

        // Get Index status summary
        SeoHealthResponse.IndexSummary indexSummary = buildIndexSummary(websiteId);

        return SeoHealthResponse.builder()
                .websiteId(websiteId)
                .overallScore(overallScore)
                .technicalScore(technicalScore)
                .contentScore(contentScore)
                .performanceScore(performanceScore)
                .mobileScore(mobileScore)
                .securityScore(securityScore)
                .overallScoreChange(overallChange)
                .technicalScoreChange(technicalChange)
                .contentScoreChange(contentChange)
                .performanceScoreChange(performanceChange)
                .mobileScoreChange(mobileChange)
                .securityScoreChange(securityChange)
                .issueSummary(issueSummary)
                .categoryBreakdown(categoryBreakdown)
                .topIssues(topIssues)
                .coreWebVitals(cwvSummary)
                .indexStatus(indexSummary)
                .lastAuditAt(latestAudit.map(SeoAudit::getCompletedAt).orElse(null))
                .lastAuditStatus(latestAudit.map(a -> a.getStatus().name()).orElse(null))
                .build();
    }

    /**
     * Get health history for trending.
     */
    @Transactional(readOnly = true)
    public List<SeoHealthHistoryResponse> getHealthHistory(UUID websiteId, LocalDate startDate, LocalDate endDate) {
        List<SeoHealthHistory> history = healthHistoryRepository.findByDateRange(websiteId, startDate, endDate);
        return historyMapper.toResponseList(history);
    }

    /**
     * Get recent health history.
     */
    @Transactional(readOnly = true)
    public List<SeoHealthHistoryResponse> getRecentHistory(UUID websiteId, int days) {
        List<SeoHealthHistory> history = healthHistoryRepository.findRecentHistory(
                websiteId, PageRequest.of(0, days));
        return historyMapper.toResponseList(history);
    }

    private Integer calculateChange(Integer current, Integer previous) {
        if (current == null || previous == null) return null;
        return current - previous;
    }

    private SeoHealthResponse.IssueSummary buildIssueSummary(UUID websiteId) {
        long total = issueRepository.countOpenIssues(websiteId);
        long critical = issueRepository.countOpenIssuesBySeverity(websiteId, SeoIssueSeverity.CRITICAL);
        long high = issueRepository.countOpenIssuesBySeverity(websiteId, SeoIssueSeverity.HIGH);
        long medium = issueRepository.countOpenIssuesBySeverity(websiteId, SeoIssueSeverity.MEDIUM);
        long low = issueRepository.countOpenIssuesBySeverity(websiteId, SeoIssueSeverity.LOW);
        long autoFixable = issueRepository.findAutoFixableIssues(websiteId).size();

        // Count fixed issues (from all time)
        long fixed = issueRepository.findByWebsiteIdAndStatus(websiteId, SeoIssueStatus.FIXED).size();

        return SeoHealthResponse.IssueSummary.builder()
                .total(total)
                .critical(critical)
                .high(high)
                .medium(medium)
                .low(low)
                .fixed(fixed)
                .autoFixable(autoFixable)
                .build();
    }

    private List<SeoHealthResponse.CategoryScore> buildCategoryBreakdown(UUID websiteId) {
        List<Object[]> categoryData = issueRepository.countOpenIssuesGroupedByCategory(websiteId);

        // Calculate scores per category
        Map<String, Long> issueCounts = new HashMap<>();
        for (Object[] row : categoryData) {
            String category = (String) row[0];
            Long count = (Long) row[1];
            issueCounts.put(category, count);
        }

        List<SeoHealthResponse.CategoryScore> breakdown = new ArrayList<>();
        for (String category : Arrays.asList("TECHNICAL", "CONTENT", "PERFORMANCE", "MOBILE", "SECURITY")) {
            long count = issueCounts.getOrDefault(category, 0L);
            int score = Math.max(0, 100 - (int) (count * 10)); // Simple scoring

            breakdown.add(SeoHealthResponse.CategoryScore.builder()
                    .category(category)
                    .score(score)
                    .issueCount(count)
                    .build());
        }

        return breakdown;
    }

    private SeoHealthResponse.CoreWebVitalsSummary buildCoreWebVitalsSummary(UUID websiteId) {
        Optional<CoreWebVitals> desktopVitals = vitalsRepository.findFirstByWebsiteIdAndDeviceTypeOrderByMeasuredAtDesc(
                websiteId, DeviceType.DESKTOP);

        if (desktopVitals.isEmpty()) {
            return null;
        }

        CoreWebVitals vitals = desktopVitals.get();
        return SeoHealthResponse.CoreWebVitalsSummary.builder()
                .overallRating(vitals.getOverallRating() != null ? vitals.getOverallRating().name() : null)
                .lcpRating(vitals.getLcpRating() != null ? vitals.getLcpRating().name() : null)
                .fidRating(vitals.getFidRating() != null ? vitals.getFidRating().name() : null)
                .clsRating(vitals.getClsRating() != null ? vitals.getClsRating().name() : null)
                .inpRating(vitals.getInpRating() != null ? vitals.getInpRating().name() : null)
                .build();
    }

    private SeoHealthResponse.IndexSummary buildIndexSummary(UUID websiteId) {
        long totalPages = indexStatusRepository.countByWebsiteId(websiteId);
        long indexedPages = indexStatusRepository.countIndexedPages(websiteId);
        long notIndexedPages = indexStatusRepository.countNotIndexedPages(websiteId);
        double indexRate = totalPages > 0 ? (double) indexedPages / totalPages * 100 : 0;

        return SeoHealthResponse.IndexSummary.builder()
                .totalPages(totalPages)
                .indexedPages(indexedPages)
                .notIndexedPages(notIndexedPages)
                .indexRate(Math.round(indexRate * 100.0) / 100.0)
                .build();
    }
}
