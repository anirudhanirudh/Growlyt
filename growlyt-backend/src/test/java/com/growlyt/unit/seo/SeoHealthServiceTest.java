package com.growlyt.unit.seo;

import com.growlyt.module.seo.dto.SeoHealthHistoryResponse;
import com.growlyt.module.seo.dto.SeoHealthResponse;
import com.growlyt.module.seo.entity.CrawlStatus;
import com.growlyt.module.seo.entity.DeviceType;
import com.growlyt.module.seo.entity.CoreWebVitals;
import com.growlyt.module.seo.entity.SeoAudit;
import com.growlyt.module.seo.entity.SeoHealthHistory;
import com.growlyt.module.seo.entity.SeoIssue;
import com.growlyt.module.seo.entity.SeoIssueStatus;
import com.growlyt.module.seo.entity.SeoIssueSeverity;
import com.growlyt.module.seo.entity.WebVitalsRating;
import com.growlyt.module.seo.mapper.SeoHealthHistoryMapper;
import com.growlyt.module.seo.mapper.SeoIssueMapper;
import com.growlyt.module.seo.repository.*;
import com.growlyt.module.seo.service.SeoHealthService;
import com.growlyt.module.website.repository.WebsiteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SeoHealthService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SeoHealthService Tests")
class SeoHealthServiceTest {

    @Mock
    private SeoAuditRepository auditRepository;
    @Mock
    private SeoIssueRepository issueRepository;
    @Mock
    private CoreWebVitalsRepository vitalsRepository;
    @Mock
    private IndexStatusRepository indexStatusRepository;
    @Mock
    private SeoHealthHistoryRepository healthHistoryRepository;
    @Mock
    private WebsiteRepository websiteRepository;
    @Mock
    private SeoIssueMapper issueMapper;
    @Mock
    private SeoHealthHistoryMapper historyMapper;

    @InjectMocks
    private SeoHealthService seoHealthService;

    private UUID websiteId;
    private SeoAudit completedAudit;

    @BeforeEach
    void setUp() {
        websiteId = UUID.randomUUID();
        completedAudit = SeoAudit.builder()
                .id(UUID.randomUUID())
                .status(CrawlStatus.COMPLETED)
                .overallScore(85)
                .technicalScore(90)
                .contentScore(80)
                .performanceScore(75)
                .mobileScore(88)
                .securityScore(95)
                .pagesCrawled(50)
                .pagesWithIssues(10)
                .totalIssues(25)
                .criticalIssues(2)
                .highIssues(5)
                .mediumIssues(10)
                .lowIssues(8)
                .completedAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("getHealthReport Tests")
    class GetHealthReportTests {

        @Test
        @DisplayName("Should return comprehensive health report")
        void shouldReturnComprehensiveHealthReport() {
            // Arrange
            when(websiteRepository.existsById(websiteId)).thenReturn(true);
            when(auditRepository.findFirstByWebsiteIdAndStatusOrderByCreatedAtDesc(websiteId, CrawlStatus.COMPLETED))
                    .thenReturn(Optional.of(completedAudit));
            when(auditRepository.findRecentCompletedAudits(eq(websiteId), any(PageRequest.class)))
                    .thenReturn(Collections.singletonList(completedAudit));
            when(issueRepository.countOpenIssues(websiteId)).thenReturn(25L);
            when(issueRepository.countOpenIssuesBySeverity(eq(websiteId), any(SeoIssueSeverity.class))).thenReturn(5L);
            when(issueRepository.findAutoFixableIssues(websiteId)).thenReturn(Collections.emptyList());
            when(issueRepository.findByWebsiteIdAndStatus(websiteId, SeoIssueStatus.FIXED))
                    .thenReturn(Collections.emptyList());
            when(issueRepository.countOpenIssuesGroupedByCategory(websiteId)).thenReturn(Collections.emptyList());
            when(issueRepository.findOpenIssuesBySeverity(eq(websiteId), any(PageRequest.class)))
                    .thenReturn(Collections.emptyList());
            when(vitalsRepository.findFirstByWebsiteIdAndDeviceTypeOrderByMeasuredAtDesc(websiteId, DeviceType.DESKTOP))
                    .thenReturn(Optional.empty());
            when(indexStatusRepository.countByWebsiteId(websiteId)).thenReturn(50L);
            when(indexStatusRepository.countIndexedPages(websiteId)).thenReturn(45L);
            when(indexStatusRepository.countNotIndexedPages(websiteId)).thenReturn(5L);
            when(issueMapper.toResponseList(anyList())).thenReturn(Collections.emptyList());

            // Act
            SeoHealthResponse response = seoHealthService.getHealthReport(websiteId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getWebsiteId()).isEqualTo(websiteId);
            assertThat(response.getOverallScore()).isEqualTo(85);
            assertThat(response.getTechnicalScore()).isEqualTo(90);
            assertThat(response.getContentScore()).isEqualTo(80);
            assertThat(response.getPerformanceScore()).isEqualTo(75);
            assertThat(response.getMobileScore()).isEqualTo(88);
            assertThat(response.getSecurityScore()).isEqualTo(95);
            assertThat(response.getIssueSummary()).isNotNull();
            assertThat(response.getIndexStatus()).isNotNull();
            assertThat(response.getIndexStatus().getTotalPages()).isEqualTo(50);
            assertThat(response.getIndexStatus().getIndexedPages()).isEqualTo(45);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException for non-existent website")
        void shouldThrowExceptionForNonExistentWebsite() {
            // Arrange
            when(websiteRepository.existsById(websiteId)).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> seoHealthService.getHealthReport(websiteId))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Website not found");
        }

        @Test
        @DisplayName("Should return null scores when no audit exists")
        void shouldReturnNullScoresWhenNoAuditExists() {
            // Arrange
            when(websiteRepository.existsById(websiteId)).thenReturn(true);
            when(auditRepository.findFirstByWebsiteIdAndStatusOrderByCreatedAtDesc(websiteId, CrawlStatus.COMPLETED))
                    .thenReturn(Optional.empty());
            when(auditRepository.findRecentCompletedAudits(eq(websiteId), any(PageRequest.class)))
                    .thenReturn(Collections.emptyList());
            when(issueRepository.countOpenIssues(websiteId)).thenReturn(0L);
            when(issueRepository.countOpenIssuesBySeverity(eq(websiteId), any(SeoIssueSeverity.class))).thenReturn(0L);
            when(issueRepository.findAutoFixableIssues(websiteId)).thenReturn(Collections.emptyList());
            when(issueRepository.findByWebsiteIdAndStatus(websiteId, SeoIssueStatus.FIXED))
                    .thenReturn(Collections.emptyList());
            when(issueRepository.countOpenIssuesGroupedByCategory(websiteId)).thenReturn(Collections.emptyList());
            when(issueRepository.findOpenIssuesBySeverity(eq(websiteId), any(PageRequest.class)))
                    .thenReturn(Collections.emptyList());
            when(vitalsRepository.findFirstByWebsiteIdAndDeviceTypeOrderByMeasuredAtDesc(websiteId, DeviceType.DESKTOP))
                    .thenReturn(Optional.empty());
            when(indexStatusRepository.countByWebsiteId(websiteId)).thenReturn(0L);
            when(indexStatusRepository.countIndexedPages(websiteId)).thenReturn(0L);
            when(indexStatusRepository.countNotIndexedPages(websiteId)).thenReturn(0L);
            when(issueMapper.toResponseList(anyList())).thenReturn(Collections.emptyList());

            // Act
            SeoHealthResponse response = seoHealthService.getHealthReport(websiteId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getOverallScore()).isNull();
            assertThat(response.getLastAuditAt()).isNull();
        }

        @Test
        @DisplayName("Should calculate score changes between audits")
        void shouldCalculateScoreChangesBetweenAudits() {
            // Arrange
            SeoAudit previousAudit = SeoAudit.builder()
                    .id(UUID.randomUUID())
                    .status(CrawlStatus.COMPLETED)
                    .overallScore(80)
                    .technicalScore(85)
                    .contentScore(75)
                    .performanceScore(70)
                    .mobileScore(85)
                    .securityScore(90)
                    .completedAt(Instant.now().minusSeconds(86400))
                    .build();

            when(websiteRepository.existsById(websiteId)).thenReturn(true);
            when(auditRepository.findFirstByWebsiteIdAndStatusOrderByCreatedAtDesc(websiteId, CrawlStatus.COMPLETED))
                    .thenReturn(Optional.of(completedAudit));
            when(auditRepository.findRecentCompletedAudits(eq(websiteId), any(PageRequest.class)))
                    .thenReturn(Arrays.asList(completedAudit, previousAudit));
            when(issueRepository.countOpenIssues(websiteId)).thenReturn(0L);
            when(issueRepository.countOpenIssuesBySeverity(eq(websiteId), any(SeoIssueSeverity.class))).thenReturn(0L);
            when(issueRepository.findAutoFixableIssues(websiteId)).thenReturn(Collections.emptyList());
            when(issueRepository.findByWebsiteIdAndStatus(websiteId, SeoIssueStatus.FIXED))
                    .thenReturn(Collections.emptyList());
            when(issueRepository.countOpenIssuesGroupedByCategory(websiteId)).thenReturn(Collections.emptyList());
            when(issueRepository.findOpenIssuesBySeverity(eq(websiteId), any(PageRequest.class)))
                    .thenReturn(Collections.emptyList());
            when(vitalsRepository.findFirstByWebsiteIdAndDeviceTypeOrderByMeasuredAtDesc(websiteId, DeviceType.DESKTOP))
                    .thenReturn(Optional.empty());
            when(indexStatusRepository.countByWebsiteId(websiteId)).thenReturn(0L);
            when(indexStatusRepository.countIndexedPages(websiteId)).thenReturn(0L);
            when(indexStatusRepository.countNotIndexedPages(websiteId)).thenReturn(0L);
            when(issueMapper.toResponseList(anyList())).thenReturn(Collections.emptyList());

            // Act
            SeoHealthResponse response = seoHealthService.getHealthReport(websiteId);

            // Assert
            assertThat(response.getOverallScoreChange()).isEqualTo(5); // 85 - 80
            assertThat(response.getTechnicalScoreChange()).isEqualTo(5); // 90 - 85
            assertThat(response.getContentScoreChange()).isEqualTo(5); // 80 - 75
        }

        @Test
        @DisplayName("Should include Core Web Vitals summary when available")
        void shouldIncludeCoreWebVitalsSummaryWhenAvailable() {
            // Arrange
            CoreWebVitals vitals = CoreWebVitals.builder()
                    .id(UUID.randomUUID())
                    .deviceType(DeviceType.DESKTOP)
                    .overallRating(WebVitalsRating.GOOD)
                    .lcpRating(WebVitalsRating.GOOD)
                    .fidRating(WebVitalsRating.GOOD)
                    .clsRating(WebVitalsRating.NEEDS_IMPROVEMENT)
                    .inpRating(WebVitalsRating.GOOD)
                    .measuredAt(Instant.now())
                    .build();

            when(websiteRepository.existsById(websiteId)).thenReturn(true);
            when(auditRepository.findFirstByWebsiteIdAndStatusOrderByCreatedAtDesc(websiteId, CrawlStatus.COMPLETED))
                    .thenReturn(Optional.of(completedAudit));
            when(auditRepository.findRecentCompletedAudits(eq(websiteId), any(PageRequest.class)))
                    .thenReturn(Collections.singletonList(completedAudit));
            when(issueRepository.countOpenIssues(websiteId)).thenReturn(0L);
            when(issueRepository.countOpenIssuesBySeverity(eq(websiteId), any(SeoIssueSeverity.class))).thenReturn(0L);
            when(issueRepository.findAutoFixableIssues(websiteId)).thenReturn(Collections.emptyList());
            when(issueRepository.findByWebsiteIdAndStatus(websiteId, SeoIssueStatus.FIXED))
                    .thenReturn(Collections.emptyList());
            when(issueRepository.countOpenIssuesGroupedByCategory(websiteId)).thenReturn(Collections.emptyList());
            when(issueRepository.findOpenIssuesBySeverity(eq(websiteId), any(PageRequest.class)))
                    .thenReturn(Collections.emptyList());
            when(vitalsRepository.findFirstByWebsiteIdAndDeviceTypeOrderByMeasuredAtDesc(websiteId, DeviceType.DESKTOP))
                    .thenReturn(Optional.of(vitals));
            when(indexStatusRepository.countByWebsiteId(websiteId)).thenReturn(0L);
            when(indexStatusRepository.countIndexedPages(websiteId)).thenReturn(0L);
            when(indexStatusRepository.countNotIndexedPages(websiteId)).thenReturn(0L);
            when(issueMapper.toResponseList(anyList())).thenReturn(Collections.emptyList());

            // Act
            SeoHealthResponse response = seoHealthService.getHealthReport(websiteId);

            // Assert
            assertThat(response.getCoreWebVitals()).isNotNull();
            assertThat(response.getCoreWebVitals().getOverallRating()).isEqualTo("GOOD");
            assertThat(response.getCoreWebVitals().getClsRating()).isEqualTo("NEEDS_IMPROVEMENT");
        }
    }

    @Nested
    @DisplayName("getHealthHistory Tests")
    class GetHealthHistoryTests {

        @Test
        @DisplayName("Should return health history for date range")
        void shouldReturnHealthHistoryForDateRange() {
            // Arrange
            LocalDate startDate = LocalDate.now().minusDays(30);
            LocalDate endDate = LocalDate.now();
            List<SeoHealthHistory> historyList = Arrays.asList(
                    SeoHealthHistory.builder().id(UUID.randomUUID()).recordedDate(startDate).overallScore(80).build(),
                    SeoHealthHistory.builder().id(UUID.randomUUID()).recordedDate(endDate).overallScore(85).build()
            );
            List<SeoHealthHistoryResponse> responseList = Arrays.asList(
                    SeoHealthHistoryResponse.builder().recordedDate(startDate).overallScore(80).build(),
                    SeoHealthHistoryResponse.builder().recordedDate(endDate).overallScore(85).build()
            );

            when(healthHistoryRepository.findByDateRange(websiteId, startDate, endDate))
                    .thenReturn(historyList);
            when(historyMapper.toResponseList(historyList)).thenReturn(responseList);

            // Act
            List<SeoHealthHistoryResponse> result = seoHealthService.getHealthHistory(websiteId, startDate, endDate);

            // Assert
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getOverallScore()).isEqualTo(80);
            assertThat(result.get(1).getOverallScore()).isEqualTo(85);
        }

        @Test
        @DisplayName("Should return recent health history")
        void shouldReturnRecentHealthHistory() {
            // Arrange
            int days = 7;
            List<SeoHealthHistory> historyList = Collections.singletonList(
                    SeoHealthHistory.builder().id(UUID.randomUUID()).recordedDate(LocalDate.now()).overallScore(90).build()
            );
            List<SeoHealthHistoryResponse> responseList = Collections.singletonList(
                    SeoHealthHistoryResponse.builder().recordedDate(LocalDate.now()).overallScore(90).build()
            );

            when(healthHistoryRepository.findRecentHistory(eq(websiteId), any(PageRequest.class)))
                    .thenReturn(historyList);
            when(historyMapper.toResponseList(historyList)).thenReturn(responseList);

            // Act
            List<SeoHealthHistoryResponse> result = seoHealthService.getRecentHistory(websiteId, days);

            // Assert
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getOverallScore()).isEqualTo(90);
        }
    }
}
