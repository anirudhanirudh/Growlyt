package com.growlyt.integration.external;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.external.entity.*;
import com.growlyt.module.external.repository.*;
import com.growlyt.module.external.service.integration.ExternalFeatureIntegrationService;
import com.growlyt.module.external.service.integration.ExternalFeatureIntegrationService.*;
import com.growlyt.module.external.service.integration.PageSpeedIntegrationService;
import com.growlyt.module.system.service.AuditService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Integration tests for ExternalFeatureIntegrationService (INT-166).
 * Tests feature parity integration for external sites.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("External Feature Integration Service Tests")
class ExternalFeatureIntegrationServiceTest {

    @Mock
    private ExternalSiteRepository siteRepository;

    @Mock
    private ExternalSeoAuditRepository auditRepository;

    @Mock
    private ExternalPageRepository pageRepository;

    @Mock
    private ExternalSeoIssueRepository issueRepository;

    @Mock
    private EmbedFormRepository formRepository;

    @Mock
    private ExternalLeadRepository leadRepository;

    @Mock
    private CmsConnectionRepository connectionRepository;

    @Mock
    private CmsPublishLogRepository publishLogRepository;

    @Mock
    private PageSpeedIntegrationService pageSpeedService;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private ExternalFeatureIntegrationService featureService;

    private UUID organizationId;
    private UUID siteId;
    private ExternalSite externalSite;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        siteId = UUID.randomUUID();

        externalSite = ExternalSite.builder()
                .id(siteId)
                .organizationId(organizationId)
                .name("Test External Site")
                .siteUrl("https://example.com")
                .siteType(ExternalSiteType.WORDPRESS)
                .isActive(true)
                .build();
    }

    // ==================== Dashboard Tests ====================

    @Nested
    @DisplayName("Site Dashboard Tests")
    class SiteDashboardTests {

        @Test
        @DisplayName("Should generate comprehensive dashboard")
        void shouldGenerateComprehensiveDashboard() {
            // Given
            when(siteRepository.findByOrganizationIdAndId(organizationId, siteId))
                    .thenReturn(Optional.of(externalSite));
            when(auditRepository.findLatestByExternalSiteId(siteId))
                    .thenReturn(Optional.of(createMockAudit()));
            when(pageRepository.findByExternalSiteId(siteId))
                    .thenReturn(createMockPages(10));
            when(issueRepository.findByExternalSiteIdAndStatus(siteId, "OPEN"))
                    .thenReturn(createMockIssues(5));
            when(formRepository.findByExternalSiteId(siteId))
                    .thenReturn(createMockForms(3));
            when(publishLogRepository.findByExternalSiteId(siteId))
                    .thenReturn(createMockPublishLogs(8));
            when(connectionRepository.findByExternalSiteId(siteId))
                    .thenReturn(Optional.of(createMockConnection()));
            when(auditRepository.findLatestTwoByExternalSiteId(siteId))
                    .thenReturn(List.of(createMockAudit(), createMockAudit()));

            // When
            SiteDashboard dashboard = featureService.getSiteDashboard(organizationId, siteId);

            // Then
            assertThat(dashboard).isNotNull();
            assertThat(dashboard.siteId()).isEqualTo(siteId);
            assertThat(dashboard.siteName()).isEqualTo("Test External Site");
            assertThat(dashboard.siteUrl()).isEqualTo("https://example.com");
            assertThat(dashboard.pageStats()).isNotNull();
            assertThat(dashboard.issueSummary()).isNotNull();
            assertThat(dashboard.formStats()).isNotNull();
            assertThat(dashboard.publishStats()).isNotNull();
            assertThat(dashboard.connectionStatus()).isNotNull();
        }

        @Test
        @DisplayName("Should throw exception for non-existent site")
        void shouldThrowExceptionForNonExistentSite() {
            // Given
            when(siteRepository.findByOrganizationIdAndId(organizationId, siteId))
                    .thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> featureService.getSiteDashboard(organizationId, siteId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("External site not found");
        }

        @Test
        @DisplayName("Should handle missing audit data gracefully")
        void shouldHandleMissingAuditDataGracefully() {
            // Given
            when(siteRepository.findByOrganizationIdAndId(organizationId, siteId))
                    .thenReturn(Optional.of(externalSite));
            when(auditRepository.findLatestByExternalSiteId(siteId))
                    .thenReturn(Optional.empty());
            when(pageRepository.findByExternalSiteId(siteId))
                    .thenReturn(List.of());
            when(issueRepository.findByExternalSiteIdAndStatus(siteId, "OPEN"))
                    .thenReturn(List.of());
            when(formRepository.findByExternalSiteId(siteId))
                    .thenReturn(List.of());
            when(publishLogRepository.findByExternalSiteId(siteId))
                    .thenReturn(List.of());
            when(connectionRepository.findByExternalSiteId(siteId))
                    .thenReturn(Optional.empty());
            when(auditRepository.findLatestTwoByExternalSiteId(siteId))
                    .thenReturn(List.of());

            // When
            SiteDashboard dashboard = featureService.getSiteDashboard(organizationId, siteId);

            // Then
            assertThat(dashboard.seoScore()).isNull();
            assertThat(dashboard.connectionStatus().connected()).isFalse();
        }
    }

    // ==================== SEO Analysis Tests ====================

    @Nested
    @DisplayName("SEO Analysis Tests")
    class SeoAnalysisTests {

        @Test
        @DisplayName("Should run comprehensive SEO analysis")
        void shouldRunComprehensiveSeoAnalysis() {
            // Given
            ExternalSeoAudit audit = createMockAudit();

            when(siteRepository.findByOrganizationIdAndId(organizationId, siteId))
                    .thenReturn(Optional.of(externalSite));
            when(auditRepository.findLatestByExternalSiteId(siteId))
                    .thenReturn(Optional.of(audit));
            when(issueRepository.findTopIssuesBySite(siteId, 10))
                    .thenReturn(createMockIssues(5));

            // When
            SeoAnalysisResult result = featureService.runComprehensiveSeoAnalysis(
                    organizationId, siteId, false);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.siteId()).isEqualTo(siteId);
            assertThat(result.overallScore()).isEqualTo(75);
            assertThat(result.topIssues()).hasSize(5);
        }

        @Test
        @DisplayName("Should include PageSpeed analysis when requested")
        void shouldIncludePageSpeedAnalysisWhenRequested() {
            // Given
            ExternalSeoAudit audit = createMockAudit();
            PageSpeedIntegrationService.ComprehensiveAnalysis pageSpeedData =
                    PageSpeedIntegrationService.ComprehensiveAnalysis.builder()
                            .url("https://example.com")
                            .analyzedAt(Instant.now())
                            .build();

            when(siteRepository.findByOrganizationIdAndId(organizationId, siteId))
                    .thenReturn(Optional.of(externalSite));
            when(auditRepository.findLatestByExternalSiteId(siteId))
                    .thenReturn(Optional.of(audit));
            when(issueRepository.findTopIssuesBySite(siteId, 10))
                    .thenReturn(List.of());
            when(pageSpeedService.analyzeComprehensive("https://example.com"))
                    .thenReturn(pageSpeedData);

            // When
            SeoAnalysisResult result = featureService.runComprehensiveSeoAnalysis(
                    organizationId, siteId, true);

            // Then
            assertThat(result.pageSpeedAnalysis()).isNotNull();
            verify(pageSpeedService).analyzeComprehensive("https://example.com");
        }
    }

    // ==================== Content Performance Tests ====================

    @Nested
    @DisplayName("Content Performance Tests")
    class ContentPerformanceTests {

        @Test
        @DisplayName("Should calculate content performance metrics")
        void shouldCalculateContentPerformanceMetrics() {
            // Given
            List<ExternalPage> pages = createMockPages(20);

            when(siteRepository.findByOrganizationIdAndId(organizationId, siteId))
                    .thenReturn(Optional.of(externalSite));
            when(pageRepository.findByExternalSiteId(siteId))
                    .thenReturn(pages);

            // When
            ContentPerformance result = featureService.getContentPerformance(organizationId, siteId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.siteId()).isEqualTo(siteId);
            assertThat(result.totalPages()).isEqualTo(20);
            assertThat(result.qualityDistribution()).isNotNull();
            assertThat(result.topPerformingPages()).isNotNull();
        }
    }

    // ==================== Lead Analytics Tests ====================

    @Nested
    @DisplayName("Lead Analytics Tests")
    class LeadAnalyticsTests {

        @Test
        @DisplayName("Should calculate lead analytics")
        void shouldCalculateLeadAnalytics() {
            // Given
            LocalDate startDate = LocalDate.now().minusDays(30);
            LocalDate endDate = LocalDate.now();
            List<ExternalLead> leads = createMockLeads(50);

            when(siteRepository.findByOrganizationIdAndId(organizationId, siteId))
                    .thenReturn(Optional.of(externalSite));
            when(leadRepository.findByExternalSiteIdAndDateRange(eq(siteId), any(), any()))
                    .thenReturn(leads);
            when(formRepository.findByExternalSiteId(siteId))
                    .thenReturn(createMockForms(3));
            when(leadRepository.getLeadsByDayForSite(eq(siteId), any()))
                    .thenReturn(List.of());

            // When
            LeadAnalytics result = featureService.getLeadAnalytics(
                    organizationId, siteId, startDate, endDate);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.siteId()).isEqualTo(siteId);
            assertThat(result.totalLeads()).isEqualTo(50);
        }
    }

    // ==================== Publishing Analytics Tests ====================

    @Nested
    @DisplayName("Publishing Analytics Tests")
    class PublishingAnalyticsTests {

        @Test
        @DisplayName("Should calculate publishing analytics")
        void shouldCalculatePublishingAnalytics() {
            // Given
            List<CmsPublishLog> logs = createMockPublishLogs(20);

            when(siteRepository.findByOrganizationIdAndId(organizationId, siteId))
                    .thenReturn(Optional.of(externalSite));
            when(publishLogRepository.findByExternalSiteId(siteId))
                    .thenReturn(logs);

            // When
            PublishingAnalytics result = featureService.getPublishingAnalytics(organizationId, siteId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.siteId()).isEqualTo(siteId);
            assertThat(result.recentActivity()).isNotNull();
        }
    }

    // ==================== Health Check Tests ====================

    @Nested
    @DisplayName("Health Check Tests")
    class HealthCheckTests {

        @Test
        @DisplayName("Should run comprehensive health check")
        void shouldRunComprehensiveHealthCheck() {
            // Given
            when(siteRepository.findByOrganizationIdAndId(organizationId, siteId))
                    .thenReturn(Optional.of(externalSite));
            when(connectionRepository.findByExternalSiteId(siteId))
                    .thenReturn(Optional.of(createMockConnection()));
            when(auditRepository.findLatestByExternalSiteId(siteId))
                    .thenReturn(Optional.of(createMockAudit()));
            when(formRepository.findByExternalSiteId(siteId))
                    .thenReturn(createMockForms(2));

            // When
            SiteHealthCheck result = featureService.runHealthCheck(organizationId, siteId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.siteId()).isEqualTo(siteId);
            assertThat(result.checks()).isNotEmpty();
            assertThat(result.overallStatus()).isIn("HEALTHY", "DEGRADED", "UNHEALTHY");
        }

        @Test
        @DisplayName("Should detect SSL issues")
        void shouldDetectSslIssues() {
            // Given
            externalSite.setSiteUrl("http://example.com"); // HTTP, not HTTPS

            when(siteRepository.findByOrganizationIdAndId(organizationId, siteId))
                    .thenReturn(Optional.of(externalSite));
            when(connectionRepository.findByExternalSiteId(siteId))
                    .thenReturn(Optional.empty());
            when(auditRepository.findLatestByExternalSiteId(siteId))
                    .thenReturn(Optional.empty());
            when(formRepository.findByExternalSiteId(siteId))
                    .thenReturn(List.of());

            // When
            SiteHealthCheck result = featureService.runHealthCheck(organizationId, siteId);

            // Then
            assertThat(result.checks()).extracting(HealthCheckItem::name)
                    .contains("SSL Certificate");
            assertThat(result.checks().stream()
                    .filter(c -> c.name().equals("SSL Certificate"))
                    .findFirst()
                    .map(HealthCheckItem::healthy)
                    .orElse(true))
                    .isFalse();
        }
    }

    // ==================== Helper Methods ====================

    private ExternalSeoAudit createMockAudit() {
        ExternalSeoAudit audit = new ExternalSeoAudit();
        audit.setId(UUID.randomUUID());
        audit.setOrganizationId(organizationId);
        audit.setExternalSiteId(siteId);
        audit.setStatus(AuditStatus.COMPLETED);
        audit.setOverallScore(75);
        audit.setTechnicalScore(80);
        audit.setContentScore(70);
        audit.setPerformanceScore(85);
        audit.setMobileScore(78);
        audit.setSecurityScore(90);
        audit.setAccessibilityScore(72);
        audit.setPagesCrawled(50);
        audit.setPagesDiscovered(60);
        audit.setCriticalIssues(2);
        audit.setHighIssues(5);
        audit.setMediumIssues(10);
        audit.setLowIssues(15);
        audit.setCompletedAt(Instant.now());
        audit.setCreatedAt(Instant.now());
        return audit;
    }

    private List<ExternalPage> createMockPages(int count) {
        List<ExternalPage> pages = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            ExternalPage page = new ExternalPage();
            page.setId(UUID.randomUUID());
            page.setExternalSiteId(siteId);
            page.setUrl("https://example.com/page-" + i);
            page.setTitle("Page " + i);
            page.setWordCount(500 + (i * 100));
            page.setReadingTimeMinutes(2 + i);
            page.setIsIndexable(i % 2 == 0);
            page.setIssueCount(i % 3);
            pages.add(page);
        }
        return pages;
    }

    private List<ExternalSeoIssue> createMockIssues(int count) {
        List<ExternalSeoIssue> issues = new ArrayList<>();
        String[] severities = {"CRITICAL", "HIGH", "MEDIUM", "LOW"};
        for (int i = 0; i < count; i++) {
            ExternalSeoIssue issue = new ExternalSeoIssue();
            issue.setId(UUID.randomUUID());
            issue.setExternalSiteId(siteId);
            issue.setIssueType("MISSING_TITLE");
            issue.setCategory("SEO");
            issue.setSeverity(severities[i % 4]);
            issue.setTitle("Issue " + i);
            issue.setDescription("Description for issue " + i);
            issue.setStatus("OPEN");
            issues.add(issue);
        }
        return issues;
    }

    private List<EmbedForm> createMockForms(int count) {
        List<EmbedForm> forms = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            EmbedForm form = EmbedForm.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .externalSiteId(siteId)
                    .name("Form " + i)
                    .isActive(i % 2 == 0)
                    .submissionCount(10L + i * 5)
                    .viewCount(100L + i * 20)
                    .build();
            forms.add(form);
        }
        return forms;
    }

    private List<CmsPublishLog> createMockPublishLogs(int count) {
        List<CmsPublishLog> logs = new ArrayList<>();
        CmsPublishStatus[] statuses = {CmsPublishStatus.PUBLISHED, CmsPublishStatus.FAILED, CmsPublishStatus.PENDING};
        for (int i = 0; i < count; i++) {
            CmsPublishLog log = new CmsPublishLog();
            log.setId(UUID.randomUUID());
            log.setOrganizationId(organizationId);
            log.setTitle("Article " + i);
            log.setStatus(statuses[i % 3]);
            log.setPublishedUrl("https://example.com/article-" + i);
            log.setCreatedAt(Instant.now().minusDays(i));
            log.setPublishedAt(Instant.now().minusDays(i));
            logs.add(log);
        }
        return logs;
    }

    private List<ExternalLead> createMockLeads(int count) {
        List<ExternalLead> leads = new ArrayList<>();
        String[] statuses = {"NEW", "QUALIFIED", "CONVERTED", "REJECTED"};
        for (int i = 0; i < count; i++) {
            ExternalLead lead = new ExternalLead();
            lead.setId(UUID.randomUUID());
            lead.setOrganizationId(organizationId);
            lead.setExternalSiteId(siteId);
            lead.setEmail("lead" + i + "@example.com");
            lead.setStatus(statuses[i % 4]);
            lead.setUtmSource(i % 2 == 0 ? "google" : "facebook");
            lead.setCreatedAt(Instant.now().minusDays(i));
            leads.add(lead);
        }
        return leads;
    }

    private CmsConnection createMockConnection() {
        CmsConnection connection = new CmsConnection();
        connection.setId(UUID.randomUUID());
        connection.setOrganizationId(organizationId);
        connection.setExternalSite(externalSite);
        connection.setCmsType(ExternalSiteType.WORDPRESS);
        connection.setStatus(CmsConnectionStatus.CONNECTED);
        connection.setLastVerifiedAt(Instant.now().minusHours(1));
        return connection;
    }
}
