package com.growlyt.unit.competitor;

import com.growlyt.module.competitor.client.ClearbitClient;
import com.growlyt.module.competitor.dto.CompetitorRequest;
import com.growlyt.module.competitor.dto.CompetitorResponse;
import com.growlyt.module.competitor.entity.Competitor;
import com.growlyt.module.competitor.entity.CompetitorStatus;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.competitor.service.CompetitorService;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.SubscriptionTier;
import com.growlyt.module.organization.repository.OrganizationRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CompetitorService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CompetitorService Unit Tests")
class CompetitorServiceTest {

    @Mock
    private CompetitorRepository competitorRepository;

    @Mock
    private CompetitorMetricsRepository metricsRepository;

    @Mock
    private CompetitorContentRepository contentRepository;

    @Mock
    private CompetitorKeywordRepository keywordRepository;

    @Mock
    private CompetitorBacklinkRepository backlinkRepository;

    @Mock
    private ContentGapRepository contentGapRepository;

    @Mock
    private StrategyRecommendationRepository recommendationRepository;

    @Mock
    private CompetitorAlertHistoryRepository alertHistoryRepository;

    @Mock
    private CompetitorCrawlJobRepository crawlJobRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private ClearbitClient clearbitClient;

    @Mock
    private org.springframework.context.ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private CompetitorService competitorService;

    private Organization testOrg;
    private Competitor testCompetitor;
    private UUID orgId;
    private UUID competitorId;

    @BeforeEach
    void setUp() {
        orgId = UUID.randomUUID();
        competitorId = UUID.randomUUID();

        testOrg = Organization.builder()
                .id(orgId)
                .name("Test Organization")
                .slug("test-org")
                .subscriptionTier(SubscriptionTier.GROWTH)
                .build();

        testCompetitor = Competitor.builder()
                .id(competitorId)
                .organization(testOrg)
                .domain("competitor.com")
                .name("Competitor Inc")
                .status(CompetitorStatus.ACTIVE)
                .isPrimary(false)
                .build();
    }

    @Nested
    @DisplayName("createCompetitor")
    class CreateCompetitorTests {

        @Test
        @DisplayName("Should create a new competitor")
        void shouldCreateNewCompetitor() {
            // Given
            CompetitorRequest request = new CompetitorRequest();
            request.setDomain("newcompetitor.com");
            request.setName("New Competitor");
            request.setIsPrimary(false);

            when(organizationRepository.findById(orgId)).thenReturn(Optional.of(testOrg));
            when(competitorRepository.existsByOrganizationIdAndDomain(orgId, "newcompetitor.com"))
                    .thenReturn(false);
            when(competitorRepository.countByOrganizationIdExcludingArchived(orgId))
                    .thenReturn(1L);
            when(clearbitClient.getLogoUrlDirect(anyString())).thenReturn(null);
            when(competitorRepository.save(any(Competitor.class))).thenAnswer(invocation -> {
                Competitor c = invocation.getArgument(0);
                c.setId(UUID.randomUUID());
                return c;
            });

            // When
            CompetitorResponse result = competitorService.createCompetitor(orgId, request);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getDomain()).isEqualTo("newcompetitor.com");
            assertThat(result.getName()).isEqualTo("New Competitor");
            verify(competitorRepository).save(any(Competitor.class));
        }

        @Test
        @DisplayName("Should throw exception for duplicate domain")
        void shouldThrowExceptionForDuplicateDomain() {
            // Given
            CompetitorRequest request = new CompetitorRequest();
            request.setDomain("competitor.com");

            when(organizationRepository.findById(orgId)).thenReturn(Optional.of(testOrg));
            when(competitorRepository.countByOrganizationIdExcludingArchived(orgId))
                    .thenReturn(1L);
            when(competitorRepository.existsByOrganizationIdAndDomain(orgId, "competitor.com"))
                    .thenReturn(true);

            // When/Then
            assertThatThrownBy(() -> competitorService.createCompetitor(orgId, request))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("already exists");
        }

        @Test
        @DisplayName("Should throw exception when limit reached")
        void shouldThrowExceptionWhenLimitReached() {
            // Given
            CompetitorRequest request = new CompetitorRequest();
            request.setDomain("newcompetitor.com");

            // GROWTH tier allows 10 competitors - canAddCompetitor is called first
            when(organizationRepository.findById(orgId)).thenReturn(Optional.of(testOrg));
            when(competitorRepository.countByOrganizationIdExcludingArchived(orgId))
                    .thenReturn(10L); // At limit

            // When/Then
            assertThatThrownBy(() -> competitorService.createCompetitor(orgId, request))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("limit");
        }

        @Test
        @DisplayName("Should auto-detect name from domain if not provided")
        void shouldAutoDetectName() {
            // Given
            CompetitorRequest request = new CompetitorRequest();
            request.setDomain("example-company.com");
            // name not set

            when(organizationRepository.findById(orgId)).thenReturn(Optional.of(testOrg));
            when(competitorRepository.existsByOrganizationIdAndDomain(orgId, "example-company.com"))
                    .thenReturn(false);
            when(competitorRepository.countByOrganizationIdExcludingArchived(orgId))
                    .thenReturn(1L);
            when(clearbitClient.getLogoUrlDirect(anyString())).thenReturn(null);
            when(competitorRepository.save(any(Competitor.class))).thenAnswer(invocation -> {
                Competitor c = invocation.getArgument(0);
                c.setId(UUID.randomUUID());
                return c;
            });

            // When
            CompetitorResponse result = competitorService.createCompetitor(orgId, request);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getName()).isNotBlank();
        }
    }

    @Nested
    @DisplayName("listCompetitors")
    class ListCompetitorsTests {

        @Test
        @DisplayName("Should list all competitors")
        void shouldListAllCompetitors() {
            // Given
            Page<Competitor> page = new PageImpl<>(List.of(testCompetitor));
            when(competitorRepository.findByOrganizationIdAndStatusNot(eq(orgId), eq(CompetitorStatus.ARCHIVED), any(Pageable.class)))
                    .thenReturn(page);

            // When
            Page<CompetitorResponse> result = competitorService.listCompetitors(
                    orgId, null, null, Pageable.unpaged());

            // Then
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getDomain()).isEqualTo("competitor.com");
        }

        @Test
        @DisplayName("Should filter competitors by status")
        void shouldFilterByStatus() {
            // Given
            Page<Competitor> page = new PageImpl<>(List.of(testCompetitor));
            when(competitorRepository.findByOrganizationIdAndStatus(eq(orgId), eq(CompetitorStatus.ACTIVE), any(Pageable.class)))
                    .thenReturn(page);

            // When
            Page<CompetitorResponse> result = competitorService.listCompetitors(
                    orgId, CompetitorStatus.ACTIVE, null, Pageable.unpaged());

            // Then
            assertThat(result.getContent()).hasSize(1);
            verify(competitorRepository).findByOrganizationIdAndStatus(orgId, CompetitorStatus.ACTIVE, Pageable.unpaged());
        }
    }

    @Nested
    @DisplayName("getCompetitor")
    class GetCompetitorTests {

        @Test
        @DisplayName("Should get competitor by ID")
        void shouldGetCompetitorById() {
            // Given
            when(competitorRepository.findByIdAndOrganizationId(competitorId, orgId))
                    .thenReturn(Optional.of(testCompetitor));

            // When
            CompetitorResponse result = competitorService.getCompetitor(orgId, competitorId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(competitorId);
            assertThat(result.getDomain()).isEqualTo("competitor.com");
        }

        @Test
        @DisplayName("Should throw exception for non-existent competitor")
        void shouldThrowExceptionForNonExistent() {
            // Given
            when(competitorRepository.findByIdAndOrganizationId(any(), any()))
                    .thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> competitorService.getCompetitor(orgId, UUID.randomUUID()))
                    .isInstanceOf(RuntimeException.class);
        }
    }

    @Nested
    @DisplayName("updateCompetitor")
    class UpdateCompetitorTests {

        @Test
        @DisplayName("Should update competitor")
        void shouldUpdateCompetitor() {
            // Given
            CompetitorRequest request = new CompetitorRequest();
            request.setDomain("competitor.com");
            request.setName("Updated Name");
            request.setDescription("New description");

            when(competitorRepository.findByIdAndOrganizationId(competitorId, orgId))
                    .thenReturn(Optional.of(testCompetitor));
            when(competitorRepository.save(any(Competitor.class))).thenReturn(testCompetitor);

            // When
            CompetitorResponse result = competitorService.updateCompetitor(orgId, competitorId, request);

            // Then
            assertThat(result).isNotNull();
            verify(competitorRepository).save(any(Competitor.class));
        }

        @Test
        @DisplayName("Should set as primary and unset others")
        void shouldSetAsPrimary() {
            // Given
            CompetitorRequest request = new CompetitorRequest();
            request.setDomain("competitor.com");
            request.setIsPrimary(true);

            when(competitorRepository.findByIdAndOrganizationId(competitorId, orgId))
                    .thenReturn(Optional.of(testCompetitor));
            when(competitorRepository.findByOrganizationIdAndIsPrimaryTrue(orgId))
                    .thenReturn(Optional.empty());
            when(competitorRepository.save(any(Competitor.class))).thenReturn(testCompetitor);

            // When
            competitorService.updateCompetitor(orgId, competitorId, request);

            // Then
            verify(competitorRepository).save(argThat(c -> c.getIsPrimary()));
        }
    }

    @Nested
    @DisplayName("archiveCompetitor")
    class ArchiveCompetitorTests {

        @Test
        @DisplayName("Should archive competitor")
        void shouldArchiveCompetitor() {
            // Given
            when(competitorRepository.findByIdAndOrganizationId(competitorId, orgId))
                    .thenReturn(Optional.of(testCompetitor));
            when(competitorRepository.save(any(Competitor.class))).thenReturn(testCompetitor);

            // When
            competitorService.archiveCompetitor(orgId, competitorId);

            // Then
            verify(competitorRepository).save(argThat(c -> c.getStatus() == CompetitorStatus.ARCHIVED));
        }
    }

    @Nested
    @DisplayName("restoreCompetitor")
    class RestoreCompetitorTests {

        @Test
        @DisplayName("Should restore archived competitor")
        void shouldRestoreCompetitor() {
            // Given
            testCompetitor.setStatus(CompetitorStatus.ARCHIVED);
            when(competitorRepository.findByIdAndOrganizationId(competitorId, orgId))
                    .thenReturn(Optional.of(testCompetitor));
            when(organizationRepository.findById(orgId)).thenReturn(Optional.of(testOrg));
            when(competitorRepository.countByOrganizationIdExcludingArchived(orgId))
                    .thenReturn(1L);
            when(competitorRepository.save(any(Competitor.class))).thenReturn(testCompetitor);

            // When
            CompetitorResponse result = competitorService.restoreCompetitor(orgId, competitorId);

            // Then
            assertThat(result).isNotNull();
            verify(competitorRepository).save(argThat(c -> c.getStatus() == CompetitorStatus.ACTIVE));
        }

        @Test
        @DisplayName("Should throw exception when restoring would exceed limit")
        void shouldThrowWhenRestoringExceedsLimit() {
            // Given
            testCompetitor.setStatus(CompetitorStatus.ARCHIVED);
            when(competitorRepository.findByIdAndOrganizationId(competitorId, orgId))
                    .thenReturn(Optional.of(testCompetitor));
            when(organizationRepository.findById(orgId)).thenReturn(Optional.of(testOrg));
            when(competitorRepository.countByOrganizationIdExcludingArchived(orgId))
                    .thenReturn(10L); // At limit for GROWTH tier

            // When/Then
            assertThatThrownBy(() -> competitorService.restoreCompetitor(orgId, competitorId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("limit");
        }
    }

    @Nested
    @DisplayName("getCompetitorLimits")
    class GetCompetitorLimitsTests {

        @Test
        @DisplayName("Should return correct limits for GROWTH tier")
        void shouldReturnGrowthTierLimits() {
            // Given
            when(organizationRepository.findById(orgId)).thenReturn(Optional.of(testOrg));
            when(competitorRepository.countByOrganizationIdExcludingArchived(orgId))
                    .thenReturn(5L);

            // When
            Map<String, Object> limits = competitorService.getCompetitorLimits(orgId);

            // Then
            assertThat(limits).containsKey("currentCount");
            assertThat(limits).containsKey("limit");
            assertThat(limits).containsKey("canAdd");
            assertThat((Integer) limits.get("currentCount")).isEqualTo(5);
            assertThat((Integer) limits.get("limit")).isEqualTo(10); // GROWTH tier
            assertThat((Boolean) limits.get("canAdd")).isTrue();
        }

        @Test
        @DisplayName("Should return unlimited for ENTERPRISE tier")
        void shouldReturnUnlimitedForEnterprise() {
            // Given
            testOrg.setSubscriptionTier(SubscriptionTier.ENTERPRISE);
            when(organizationRepository.findById(orgId)).thenReturn(Optional.of(testOrg));
            when(competitorRepository.countByOrganizationIdExcludingArchived(orgId))
                    .thenReturn(50L);

            // When
            Map<String, Object> limits = competitorService.getCompetitorLimits(orgId);

            // Then
            assertThat((Boolean) limits.get("isUnlimited")).isTrue();
            assertThat((Boolean) limits.get("canAdd")).isTrue();
        }
    }
}
