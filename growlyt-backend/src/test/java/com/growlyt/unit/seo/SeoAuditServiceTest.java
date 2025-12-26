package com.growlyt.unit.seo;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.seo.dto.*;
import com.growlyt.module.seo.entity.*;
import com.growlyt.module.seo.mapper.CrawlResultMapper;
import com.growlyt.module.seo.mapper.SeoAuditMapper;
import com.growlyt.module.seo.repository.*;
import com.growlyt.module.seo.service.SeoAuditService;
import com.growlyt.module.website.entity.Website;
import com.growlyt.module.website.repository.WebsitePageRepository;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SeoAuditService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SeoAuditService Tests")
class SeoAuditServiceTest {

    @Mock
    private SeoAuditRepository auditRepository;
    @Mock
    private CrawlResultRepository crawlResultRepository;
    @Mock
    private SeoIssueRepository issueRepository;
    @Mock
    private SeoHealthHistoryRepository healthHistoryRepository;
    @Mock
    private WebsiteRepository websiteRepository;
    @Mock
    private WebsitePageRepository pageRepository;
    @Mock
    private OrganizationRepository organizationRepository;
    @Mock
    private SeoAuditMapper auditMapper;
    @Mock
    private CrawlResultMapper crawlResultMapper;

    @InjectMocks
    private SeoAuditService seoAuditService;

    private UUID organizationId;
    private UUID websiteId;
    private UUID auditId;
    private Organization testOrganization;
    private Website testWebsite;
    private SeoAudit testAudit;
    private SeoAuditResponse testAuditResponse;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        websiteId = UUID.randomUUID();
        auditId = UUID.randomUUID();

        testOrganization = Organization.builder()
                .id(organizationId)
                .name("Test Org")
                .slug("test-org")
                .build();

        testWebsite = Website.builder()
                .id(websiteId)
                .organization(testOrganization)
                .name("Test Website")
                .subdomain("test")
                .build();

        testAudit = SeoAudit.builder()
                .id(auditId)
                .organization(testOrganization)
                .website(testWebsite)
                .status(CrawlStatus.COMPLETED)
                .auditType("FULL")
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
                .startedAt(Instant.now().minusSeconds(60))
                .completedAt(Instant.now())
                .build();

        testAuditResponse = SeoAuditResponse.builder()
                .id(auditId)
                .websiteId(websiteId)
                .status(CrawlStatus.COMPLETED)
                .auditType("FULL")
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
                .build();
    }

    @Nested
    @DisplayName("getAudits Tests")
    class GetAuditsTests {

        @Test
        @DisplayName("Should return paginated audits for organization")
        void shouldReturnPaginatedAuditsForOrganization() {
            // Arrange
            Pageable pageable = PageRequest.of(0, 10);
            Page<SeoAudit> auditPage = new PageImpl<>(Collections.singletonList(testAudit));

            when(auditRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId, pageable))
                    .thenReturn(auditPage);
            when(auditMapper.toResponse(testAudit)).thenReturn(testAuditResponse);

            // Act
            Page<SeoAuditResponse> result = seoAuditService.getAudits(organizationId, pageable);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getOverallScore()).isEqualTo(85);
        }
    }

    @Nested
    @DisplayName("getAudit Tests")
    class GetAuditTests {

        @Test
        @DisplayName("Should return audit by ID")
        void shouldReturnAuditById() {
            // Arrange
            when(auditRepository.findById(auditId)).thenReturn(Optional.of(testAudit));
            when(auditMapper.toResponse(testAudit)).thenReturn(testAuditResponse);

            // Act
            SeoAuditResponse result = seoAuditService.getAudit(auditId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(auditId);
            assertThat(result.getOverallScore()).isEqualTo(85);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException for non-existent audit")
        void shouldThrowExceptionForNonExistentAudit() {
            // Arrange
            when(auditRepository.findById(auditId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> seoAuditService.getAudit(auditId))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Audit not found");
        }
    }

    @Nested
    @DisplayName("getLatestAudit Tests")
    class GetLatestAuditTests {

        @Test
        @DisplayName("Should return latest completed audit")
        void shouldReturnLatestCompletedAudit() {
            // Arrange
            when(auditRepository.findFirstByWebsiteIdAndStatusOrderByCreatedAtDesc(websiteId, CrawlStatus.COMPLETED))
                    .thenReturn(Optional.of(testAudit));
            when(auditMapper.toResponse(testAudit)).thenReturn(testAuditResponse);

            // Act
            SeoAuditResponse result = seoAuditService.getLatestAudit(websiteId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(CrawlStatus.COMPLETED);
        }

        @Test
        @DisplayName("Should return null when no completed audit exists")
        void shouldReturnNullWhenNoCompletedAuditExists() {
            // Arrange
            when(auditRepository.findFirstByWebsiteIdAndStatusOrderByCreatedAtDesc(websiteId, CrawlStatus.COMPLETED))
                    .thenReturn(Optional.empty());

            // Act
            SeoAuditResponse result = seoAuditService.getLatestAudit(websiteId);

            // Assert
            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("startAudit Tests")
    class StartAuditTests {

        @Test
        @DisplayName("Should start new audit")
        void shouldStartNewAudit() {
            // Arrange
            StartAuditRequest request = new StartAuditRequest();
            request.setWebsiteId(websiteId);
            request.setMaxPages(100);
            request.setAuditType("FULL");

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(testOrganization));
            when(websiteRepository.findById(websiteId)).thenReturn(Optional.of(testWebsite));
            when(auditRepository.existsByWebsiteIdAndStatus(websiteId, CrawlStatus.IN_PROGRESS)).thenReturn(false);
            when(auditRepository.save(any(SeoAudit.class))).thenAnswer(inv -> {
                SeoAudit audit = inv.getArgument(0);
                audit.setId(UUID.randomUUID());
                return audit;
            });
            when(auditMapper.toResponse(any(SeoAudit.class))).thenReturn(testAuditResponse);

            // Act
            SeoAuditResponse result = seoAuditService.startAudit(organizationId, request);

            // Assert
            assertThat(result).isNotNull();
            verify(auditRepository, atLeast(1)).save(any(SeoAudit.class));
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException for non-existent organization")
        void shouldThrowExceptionForNonExistentOrganization() {
            // Arrange
            StartAuditRequest request = new StartAuditRequest();
            request.setWebsiteId(websiteId);

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> seoAuditService.startAudit(organizationId, request))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Organization not found");
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException for non-existent website")
        void shouldThrowExceptionForNonExistentWebsite() {
            // Arrange
            StartAuditRequest request = new StartAuditRequest();
            request.setWebsiteId(websiteId);

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(testOrganization));
            when(websiteRepository.findById(websiteId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> seoAuditService.startAudit(organizationId, request))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessageContaining("Website not found");
        }

        @Test
        @DisplayName("Should prevent concurrent audits")
        void shouldPreventConcurrentAudits() {
            // Arrange
            StartAuditRequest request = new StartAuditRequest();
            request.setWebsiteId(websiteId);

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(testOrganization));
            when(websiteRepository.findById(websiteId)).thenReturn(Optional.of(testWebsite));
            when(auditRepository.existsByWebsiteIdAndStatus(websiteId, CrawlStatus.IN_PROGRESS)).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> seoAuditService.startAudit(organizationId, request))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("already in progress");
        }
    }

    @Nested
    @DisplayName("getCrawlResults Tests")
    class GetCrawlResultsTests {

        @Test
        @DisplayName("Should return crawl results for audit")
        void shouldReturnCrawlResultsForAudit() {
            // Arrange
            CrawlResult crawlResult = CrawlResult.builder()
                    .id(UUID.randomUUID())
                    .url("https://example.com/page")
                    .statusCode(200)
                    .title("Test Page")
                    .build();

            CrawlResultResponse crawlResultResponse = CrawlResultResponse.builder()
                    .id(crawlResult.getId())
                    .url("https://example.com/page")
                    .statusCode(200)
                    .title("Test Page")
                    .build();

            when(crawlResultRepository.findByAuditId(auditId))
                    .thenReturn(Collections.singletonList(crawlResult));
            when(crawlResultMapper.toResponseList(anyList()))
                    .thenReturn(Collections.singletonList(crawlResultResponse));

            // Act
            List<CrawlResultResponse> result = seoAuditService.getCrawlResults(auditId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getUrl()).isEqualTo("https://example.com/page");
        }
    }
}
