package com.growlyt.module.external.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.external.dto.ExternalAdvancedSeoDto;
import com.growlyt.module.external.entity.*;
import com.growlyt.module.external.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for External Site Advanced SEO features (BE-349).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalAdvancedSeoService {

    private final ExternalSiteRepository externalSiteRepository;
    private final ExternalSeoHealthHistoryRepository healthHistoryRepository;
    private final ExternalGscConnectionRepository gscConnectionRepository;
    private final ExternalGa4ConnectionRepository ga4ConnectionRepository;
    private final ExternalIndexStatusRepository indexStatusRepository;
    private final ExternalSeoAuditRepository auditRepository;

    // ==================== Health History ====================

    /**
     * Get SEO health history for an external site.
     */
    @Transactional(readOnly = true)
    public ExternalAdvancedSeoDto.HealthHistoryResponse getHealthHistory(
            UUID organizationId,
            UUID externalSiteId,
            LocalDate startDate,
            LocalDate endDate) {

        validateExternalSite(organizationId, externalSiteId);

        List<ExternalSeoHealthHistory> history = healthHistoryRepository
                .findByExternalSiteIdAndDateRange(externalSiteId, startDate, endDate);

        List<ExternalAdvancedSeoDto.HealthSnapshot> snapshots = history.stream()
                .map(this::mapToHealthSnapshot)
                .collect(Collectors.toList());

        // Calculate trend
        ExternalAdvancedSeoDto.HealthTrend trend = calculateHealthTrend(history);

        return ExternalAdvancedSeoDto.HealthHistoryResponse.builder()
                .externalSiteId(externalSiteId)
                .history(snapshots)
                .trend(trend)
                .totalSnapshots(snapshots.size())
                .build();
    }

    /**
     * Record SEO health snapshot from audit results.
     */
    @Transactional
    public void recordHealthSnapshot(UUID organizationId, UUID externalSiteId, ExternalSeoAudit audit) {
        LocalDate today = LocalDate.now();

        // Check if we already have a snapshot for today
        if (healthHistoryRepository.existsByExternalSiteIdAndSnapshotDate(externalSiteId, today)) {
            log.info("Health snapshot already exists for site {} on {}", externalSiteId, today);
            return;
        }

        ExternalSeoHealthHistory snapshot = ExternalSeoHealthHistory.builder()
                .organizationId(organizationId)
                .externalSiteId(externalSiteId)
                .overallScore(audit.getOverallScore())
                .technicalScore(audit.getTechnicalScore())
                .contentScore(audit.getContentScore())
                .performanceScore(audit.getPerformanceScore())
                .mobileScore(audit.getMobileScore())
                .criticalIssues(audit.getCriticalIssues())
                .warningIssues(audit.getHighIssues())
                .infoIssues(audit.getLowIssues())
                .snapshotDate(today)
                .build();

        healthHistoryRepository.save(snapshot);
        log.info("Recorded health snapshot for site {} with score {}", externalSiteId, audit.getOverallScore());
    }

    // ==================== GSC Integration ====================

    /**
     * Initiate GSC OAuth connection.
     */
    @Transactional
    public ExternalAdvancedSeoDto.GscPropertiesResponse initiateGscConnection(
            UUID organizationId,
            UUID externalSiteId) {

        validateExternalSite(organizationId, externalSiteId);

        // Generate OAuth URL (in production, would use Google OAuth client)
        String oauthUrl = buildGscOAuthUrl(externalSiteId);

        return ExternalAdvancedSeoDto.GscPropertiesResponse.builder()
                .oauthUrl(oauthUrl)
                .properties(Collections.emptyList())
                .build();
    }

    /**
     * Complete GSC connection with authorization code.
     */
    @Transactional
    public ExternalAdvancedSeoDto.GscConnectionResponse connectGsc(
            UUID organizationId,
            UUID externalSiteId,
            ExternalAdvancedSeoDto.GscConnectRequest request) {

        ExternalSite site = validateExternalSite(organizationId, externalSiteId);

        log.info("Connecting GSC for external site: {}", site.getName());

        // Exchange authorization code for tokens (mock implementation)
        // In production, would use Google OAuth2 client

        ExternalGscConnection connection = gscConnectionRepository.findByExternalSiteId(externalSiteId)
                .orElse(ExternalGscConnection.builder()
                        .organizationId(organizationId)
                        .externalSiteId(externalSiteId)
                        .build());

        connection.setPropertyUrl(site.getSiteUrl());
        connection.setPropertyType("URL_PREFIX");
        connection.setAccessTokenEncrypted("encrypted_token_placeholder");
        connection.setRefreshTokenEncrypted("encrypted_refresh_placeholder");
        connection.setTokenExpiresAt(Instant.now().plusSeconds(3600));
        connection.setVerificationStatus("PENDING");
        connection.setSyncStatus("PENDING");

        connection = gscConnectionRepository.save(connection);

        // Update site flags
        site.setGscConnected(true);
        site.setGscPropertyUrl(site.getSiteUrl());
        externalSiteRepository.save(site);

        return mapToGscConnectionResponse(connection);
    }

    /**
     * Get GSC connection status.
     */
    @Transactional(readOnly = true)
    public ExternalAdvancedSeoDto.GscConnectionResponse getGscConnection(
            UUID organizationId,
            UUID externalSiteId) {

        validateExternalSite(organizationId, externalSiteId);

        ExternalGscConnection connection = gscConnectionRepository.findByExternalSiteId(externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("GSC connection not found"));

        return mapToGscConnectionResponse(connection);
    }

    /**
     * Disconnect GSC.
     */
    @Transactional
    public void disconnectGsc(UUID organizationId, UUID externalSiteId) {
        ExternalSite site = validateExternalSite(organizationId, externalSiteId);

        gscConnectionRepository.deleteByExternalSiteId(externalSiteId);

        site.setGscConnected(false);
        site.setGscPropertyUrl(null);
        externalSiteRepository.save(site);

        log.info("Disconnected GSC for external site: {}", externalSiteId);
    }

    // ==================== GA4 Integration ====================

    /**
     * Connect GA4 for external site.
     */
    @Transactional
    public ExternalAdvancedSeoDto.Ga4ConnectionResponse connectGa4(
            UUID organizationId,
            UUID externalSiteId,
            ExternalAdvancedSeoDto.Ga4ConnectRequest request) {

        ExternalSite site = validateExternalSite(organizationId, externalSiteId);

        log.info("Connecting GA4 for external site: {}", site.getName());

        ExternalGa4Connection connection = ga4ConnectionRepository.findByExternalSiteId(externalSiteId)
                .orElse(ExternalGa4Connection.builder()
                        .organizationId(organizationId)
                        .externalSiteId(externalSiteId)
                        .build());

        connection.setPropertyId(request.getPropertyId());
        connection.setPropertyName(request.getPropertyName());
        connection.setAccessTokenEncrypted("encrypted_token_placeholder");
        connection.setRefreshTokenEncrypted("encrypted_refresh_placeholder");
        connection.setTokenExpiresAt(Instant.now().plusSeconds(3600));
        connection.setSyncStatus("SYNCED");
        connection.setLastSyncAt(Instant.now());

        connection = ga4ConnectionRepository.save(connection);

        // Update site flags
        site.setGa4Connected(true);
        site.setGa4PropertyId(request.getPropertyId());
        externalSiteRepository.save(site);

        return mapToGa4ConnectionResponse(connection);
    }

    /**
     * Get GA4 traffic data.
     */
    @Transactional(readOnly = true)
    public ExternalAdvancedSeoDto.Ga4TrafficResponse getGa4Traffic(
            UUID organizationId,
            UUID externalSiteId,
            LocalDate startDate,
            LocalDate endDate) {

        validateExternalSite(organizationId, externalSiteId);

        ExternalGa4Connection connection = ga4ConnectionRepository.findByExternalSiteId(externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("GA4 connection not found"));

        // In production, would call GA4 API
        // Mock data for demonstration
        return ExternalAdvancedSeoDto.Ga4TrafficResponse.builder()
                .externalSiteId(externalSiteId)
                .startDate(startDate)
                .endDate(endDate)
                .summary(ExternalAdvancedSeoDto.TrafficSummary.builder()
                        .sessions(5000)
                        .users(3500)
                        .pageViews(15000)
                        .bounceRate(new BigDecimal("45.5"))
                        .avgSessionDuration(180)
                        .sessionsChange(new BigDecimal("12.5"))
                        .usersChange(new BigDecimal("8.3"))
                        .build())
                .dailyData(Collections.emptyList())
                .topPages(Collections.emptyList())
                .sources(Collections.emptyList())
                .build();
    }

    /**
     * Disconnect GA4.
     */
    @Transactional
    public void disconnectGa4(UUID organizationId, UUID externalSiteId) {
        ExternalSite site = validateExternalSite(organizationId, externalSiteId);

        ga4ConnectionRepository.deleteByExternalSiteId(externalSiteId);

        site.setGa4Connected(false);
        site.setGa4PropertyId(null);
        externalSiteRepository.save(site);

        log.info("Disconnected GA4 for external site: {}", externalSiteId);
    }

    // ==================== Index Status ====================

    /**
     * Get index status for external site pages.
     */
    @Transactional(readOnly = true)
    public ExternalAdvancedSeoDto.IndexStatusResponse getIndexStatus(
            UUID organizationId,
            UUID externalSiteId) {

        validateExternalSite(organizationId, externalSiteId);

        List<ExternalIndexStatus> statuses = indexStatusRepository.findByExternalSiteId(externalSiteId);

        long totalPages = statuses.size();
        long indexedPages = statuses.stream().filter(ExternalIndexStatus::isIndexed).count();
        long blockedPages = statuses.stream().filter(ExternalIndexStatus::isBlocked).count();
        long notIndexedPages = totalPages - indexedPages;

        BigDecimal indexationRate = totalPages > 0 ?
                new BigDecimal(indexedPages * 100).divide(new BigDecimal(totalPages), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;

        List<ExternalAdvancedSeoDto.PageIndexStatus> pages = statuses.stream()
                .map(this::mapToPageIndexStatus)
                .collect(Collectors.toList());

        Instant lastChecked = statuses.stream()
                .map(ExternalIndexStatus::getLastCheckedAt)
                .filter(Objects::nonNull)
                .max(Instant::compareTo)
                .orElse(null);

        return ExternalAdvancedSeoDto.IndexStatusResponse.builder()
                .externalSiteId(externalSiteId)
                .summary(ExternalAdvancedSeoDto.IndexSummary.builder()
                        .totalPages(totalPages)
                        .indexedPages(indexedPages)
                        .notIndexedPages(notIndexedPages)
                        .blockedPages(blockedPages)
                        .indexationRate(indexationRate)
                        .build())
                .pages(pages)
                .lastCheckedAt(lastChecked)
                .build();
    }

    /**
     * Request indexing for URLs.
     */
    @Transactional
    public ExternalAdvancedSeoDto.RequestIndexingResponse requestIndexing(
            UUID organizationId,
            UUID externalSiteId,
            ExternalAdvancedSeoDto.RequestIndexingRequest request) {

        validateExternalSite(organizationId, externalSiteId);

        // Check GSC connection
        ExternalGscConnection gscConnection = gscConnectionRepository.findByExternalSiteId(externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "GSC connection required to request indexing"));

        if (!gscConnection.isVerified()) {
            throw new IllegalStateException("GSC connection must be verified to request indexing");
        }

        List<ExternalAdvancedSeoDto.IndexingRequestResult> results = new ArrayList<>();
        int successCount = 0;

        for (String url : request.getUrls()) {
            try {
                // Update or create index status record
                ExternalIndexStatus status = indexStatusRepository
                        .findByExternalSiteIdAndPageUrl(externalSiteId, url)
                        .orElse(ExternalIndexStatus.builder()
                                .organizationId(organizationId)
                                .externalSiteId(externalSiteId)
                                .pageUrl(url)
                                .build());

                status.requestIndexing();
                indexStatusRepository.save(status);

                // In production, would call GSC Indexing API
                results.add(ExternalAdvancedSeoDto.IndexingRequestResult.builder()
                        .url(url)
                        .success(true)
                        .message("Indexing request submitted")
                        .build());
                successCount++;

            } catch (Exception e) {
                results.add(ExternalAdvancedSeoDto.IndexingRequestResult.builder()
                        .url(url)
                        .success(false)
                        .message("Failed: " + e.getMessage())
                        .build());
            }
        }

        return ExternalAdvancedSeoDto.RequestIndexingResponse.builder()
                .requestedCount(request.getUrls().size())
                .successCount(successCount)
                .failedCount(request.getUrls().size() - successCount)
                .results(results)
                .build();
    }

    // ==================== Core Web Vitals ====================

    /**
     * Get Core Web Vitals for external site.
     */
    @Transactional(readOnly = true)
    public ExternalAdvancedSeoDto.CoreWebVitalsResponse getCoreWebVitals(
            UUID organizationId,
            UUID externalSiteId,
            String url) {

        ExternalSite site = validateExternalSite(organizationId, externalSiteId);

        String targetUrl = url != null ? url : site.getSiteUrl();

        // In production, would call PageSpeed Insights API
        // Mock data for demonstration
        return ExternalAdvancedSeoDto.CoreWebVitalsResponse.builder()
                .externalSiteId(externalSiteId)
                .url(targetUrl)
                .fieldData(ExternalAdvancedSeoDto.FieldData.builder()
                        .lcp(createMetricData(new BigDecimal("2.3"), "s", "GOOD"))
                        .fid(createMetricData(new BigDecimal("45"), "ms", "GOOD"))
                        .cls(createMetricData(new BigDecimal("0.08"), "", "GOOD"))
                        .inp(createMetricData(new BigDecimal("150"), "ms", "NEEDS_IMPROVEMENT"))
                        .fcp(createMetricData(new BigDecimal("1.2"), "s", "GOOD"))
                        .ttfb(createMetricData(new BigDecimal("0.6"), "s", "GOOD"))
                        .build())
                .labData(ExternalAdvancedSeoDto.LabData.builder()
                        .performanceScore(new BigDecimal("85"))
                        .accessibilityScore(new BigDecimal("92"))
                        .bestPracticesScore(new BigDecimal("88"))
                        .seoScore(new BigDecimal("95"))
                        .audits(Collections.emptyMap())
                        .build())
                .overallRating("GOOD")
                .measuredAt(Instant.now())
                .build();
    }

    // ==================== Helper Methods ====================

    private ExternalSite validateExternalSite(UUID organizationId, UUID externalSiteId) {
        return externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));
    }

    private String buildGscOAuthUrl(UUID externalSiteId) {
        // In production, would build actual OAuth URL
        return "https://accounts.google.com/o/oauth2/v2/auth?client_id=XXX&redirect_uri=XXX&scope=https://www.googleapis.com/auth/webmasters&state=" + externalSiteId;
    }

    private ExternalAdvancedSeoDto.HealthSnapshot mapToHealthSnapshot(ExternalSeoHealthHistory h) {
        return ExternalAdvancedSeoDto.HealthSnapshot.builder()
                .id(h.getId())
                .snapshotDate(h.getSnapshotDate())
                .overallScore(h.getOverallScore())
                .technicalScore(h.getTechnicalScore())
                .contentScore(h.getContentScore())
                .performanceScore(h.getPerformanceScore())
                .mobileScore(h.getMobileScore())
                .criticalIssues(h.getCriticalIssues())
                .warningIssues(h.getWarningIssues())
                .infoIssues(h.getInfoIssues())
                .webVitals(ExternalAdvancedSeoDto.CoreWebVitalsSnapshot.builder()
                        .lcpScore(h.getLcpScore())
                        .fidScore(h.getFidScore())
                        .clsScore(h.getClsScore())
                        .build())
                .build();
    }

    private ExternalAdvancedSeoDto.HealthTrend calculateHealthTrend(List<ExternalSeoHealthHistory> history) {
        if (history.isEmpty()) {
            return ExternalAdvancedSeoDto.HealthTrend.builder()
                    .direction("STABLE")
                    .trendLine(Collections.emptyList())
                    .build();
        }

        // Get most recent and previous scores
        history.sort((a, b) -> b.getSnapshotDate().compareTo(a.getSnapshotDate()));
        Integer currentScore = history.get(0).getOverallScore();
        Integer previousScore = history.size() > 1 ? history.get(1).getOverallScore() : currentScore;

        int change = currentScore != null && previousScore != null ?
                currentScore - previousScore : 0;
        String direction = change > 0 ? "UP" : (change < 0 ? "DOWN" : "STABLE");

        List<ExternalAdvancedSeoDto.TrendPoint> trendLine = history.stream()
                .map(h -> ExternalAdvancedSeoDto.TrendPoint.builder()
                        .date(h.getSnapshotDate())
                        .score(h.getOverallScore())
                        .build())
                .collect(Collectors.toList());

        return ExternalAdvancedSeoDto.HealthTrend.builder()
                .currentScore(currentScore)
                .previousScore(previousScore)
                .changePercent(previousScore != null && previousScore > 0 ?
                        (change * 100) / previousScore : 0)
                .direction(direction)
                .trendLine(trendLine)
                .build();
    }

    private ExternalAdvancedSeoDto.GscConnectionResponse mapToGscConnectionResponse(ExternalGscConnection c) {
        return ExternalAdvancedSeoDto.GscConnectionResponse.builder()
                .id(c.getId())
                .externalSiteId(c.getExternalSiteId())
                .propertyUrl(c.getPropertyUrl())
                .propertyType(c.getPropertyType())
                .verificationStatus(c.getVerificationStatus())
                .syncStatus(c.getSyncStatus())
                .lastSyncAt(c.getLastSyncAt())
                .createdAt(c.getCreatedAt())
                .build();
    }

    private ExternalAdvancedSeoDto.Ga4ConnectionResponse mapToGa4ConnectionResponse(ExternalGa4Connection c) {
        return ExternalAdvancedSeoDto.Ga4ConnectionResponse.builder()
                .id(c.getId())
                .externalSiteId(c.getExternalSiteId())
                .propertyId(c.getPropertyId())
                .propertyName(c.getPropertyName())
                .syncStatus(c.getSyncStatus())
                .lastSyncAt(c.getLastSyncAt())
                .createdAt(c.getCreatedAt())
                .build();
    }

    private ExternalAdvancedSeoDto.PageIndexStatus mapToPageIndexStatus(ExternalIndexStatus s) {
        return ExternalAdvancedSeoDto.PageIndexStatus.builder()
                .id(s.getId())
                .pageUrl(s.getPageUrl())
                .coverageState(s.getCoverageState())
                .indexingState(s.getIndexingState())
                .pageFetchState(s.getPageFetchState())
                .robotsTxtState(s.getRobotsTxtState())
                .isIndexed(s.isIndexed())
                .isBlocked(s.isBlocked())
                .lastCheckedAt(s.getLastCheckedAt())
                .lastCrawledAt(s.getLastCrawledAt())
                .indexingRequestedAt(s.getIndexingRequestedAt())
                .build();
    }

    private ExternalAdvancedSeoDto.MetricData createMetricData(BigDecimal value, String unit, String rating) {
        return ExternalAdvancedSeoDto.MetricData.builder()
                .value(value)
                .unit(unit)
                .rating(rating)
                .percentile75(value.multiply(new BigDecimal("1.1")))
                .build();
    }
}
