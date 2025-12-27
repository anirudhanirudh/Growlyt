package com.growlyt.integration.competitor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.growlyt.module.competitor.dto.*;
import com.growlyt.module.competitor.entity.*;
import com.growlyt.module.competitor.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.SubscriptionTier;
import com.growlyt.module.organization.repository.OrganizationRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for CompetitorController.
 * Tests the full HTTP request/response cycle for competitor operations.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("CompetitorController Integration Tests")
@Transactional
class CompetitorControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private CompetitorRepository competitorRepository;

    @Autowired
    private CompetitorMetricsRepository metricsRepository;

    @Autowired
    private ContentGapRepository contentGapRepository;

    @Autowired
    private StrategyRecommendationRepository recommendationRepository;

    @Autowired
    private CompetitorAlertRepository alertRepository;

    @Autowired
    private CompetitorAlertHistoryRepository alertHistoryRepository;

    private Organization testOrg;
    private Competitor testCompetitor;

    @BeforeEach
    void setUp() {
        // Create test organization
        testOrg = Organization.builder()
                .name("Test Organization")
                .slug("test-org-" + UUID.randomUUID().toString().substring(0, 8))
                .subscriptionTier(SubscriptionTier.GROWTH)
                .build();
        testOrg = organizationRepository.save(testOrg);

        // Create test competitor
        testCompetitor = Competitor.builder()
                .organization(testOrg)
                .domain("competitor.com")
                .name("Competitor Inc")
                .status(CompetitorStatus.ACTIVE)
                .isPrimary(false)
                .build();
        testCompetitor = competitorRepository.save(testCompetitor);
    }

    @Nested
    @DisplayName("Competitor CRUD Operations")
    class CompetitorCrudTests {

        @Test
        @DisplayName("Should create a new competitor")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldCreateCompetitor() throws Exception {
            CompetitorRequest request = new CompetitorRequest();
            request.setDomain("newcompetitor.com");
            request.setName("New Competitor");
            request.setIsPrimary(false);

            mockMvc.perform(post("/api/v1/organizations/{orgId}/competitors", testOrg.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.domain").value("newcompetitor.com"))
                    .andExpect(jsonPath("$.name").value("New Competitor"))
                    .andExpect(jsonPath("$.status").value("ACTIVE"));
        }

        @Test
        @DisplayName("Should return 400 for duplicate domain")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldReturn400ForDuplicateDomain() throws Exception {
            CompetitorRequest request = new CompetitorRequest();
            request.setDomain("competitor.com"); // Already exists
            request.setName("Another Competitor");

            mockMvc.perform(post("/api/v1/organizations/{orgId}/competitors", testOrg.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should list all competitors with pagination")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldListCompetitors() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors", testOrg.getId())
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
                    .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(1)));
        }

        @Test
        @DisplayName("Should get competitor by ID")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldGetCompetitorById() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/{competitorId}",
                            testOrg.getId(), testCompetitor.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(testCompetitor.getId().toString()))
                    .andExpect(jsonPath("$.domain").value("competitor.com"))
                    .andExpect(jsonPath("$.name").value("Competitor Inc"));
        }

        @Test
        @DisplayName("Should return 404 for non-existent competitor")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldReturn404ForNonExistentCompetitor() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/{competitorId}",
                            testOrg.getId(), UUID.randomUUID()))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should update competitor")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldUpdateCompetitor() throws Exception {
            CompetitorRequest request = new CompetitorRequest();
            request.setDomain("competitor.com");
            request.setName("Updated Competitor Name");
            request.setDescription("Updated description");

            mockMvc.perform(put("/api/v1/organizations/{orgId}/competitors/{competitorId}",
                            testOrg.getId(), testCompetitor.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Updated Competitor Name"))
                    .andExpect(jsonPath("$.description").value("Updated description"));
        }

        @Test
        @DisplayName("Should archive competitor")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldArchiveCompetitor() throws Exception {
            mockMvc.perform(delete("/api/v1/organizations/{orgId}/competitors/{competitorId}",
                            testOrg.getId(), testCompetitor.getId()))
                    .andExpect(status().isNoContent());

            // Verify competitor is archived
            Competitor archived = competitorRepository.findById(testCompetitor.getId()).orElseThrow();
            Assertions.assertEquals(CompetitorStatus.ARCHIVED, archived.getStatus());
        }

        @Test
        @DisplayName("Should restore archived competitor")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldRestoreCompetitor() throws Exception {
            // First archive
            testCompetitor.setStatus(CompetitorStatus.ARCHIVED);
            competitorRepository.save(testCompetitor);

            // Then restore
            mockMvc.perform(post("/api/v1/organizations/{orgId}/competitors/{competitorId}/restore",
                            testOrg.getId(), testCompetitor.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("ACTIVE"));
        }
    }

    @Nested
    @DisplayName("Competitor Limits")
    class CompetitorLimitsTests {

        @Test
        @DisplayName("Should return competitor limits")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldReturnCompetitorLimits() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/limits", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.currentCount").exists())
                    .andExpect(jsonPath("$.limit").exists())
                    .andExpect(jsonPath("$.canAdd").exists());
        }
    }

    @Nested
    @DisplayName("Content Gap Operations")
    class ContentGapTests {

        private ContentGap testGap;

        @BeforeEach
        void setUpContentGaps() {
            testGap = ContentGap.builder()
                    .organization(testOrg)
                    .keyword("test keyword")
                    .searchVolume(1000)
                    .keywordDifficulty(30)
                    .opportunityScore(85)
                    .competitorCount(3)
                    .status(ContentGapStatus.IDENTIFIED)
                    .discoveredAt(Instant.now())
                    .build();
            testGap = contentGapRepository.save(testGap);
        }

        @Test
        @DisplayName("Should list content gaps")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldListContentGaps() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/content-gaps", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))));
        }

        @Test
        @DisplayName("Should filter content gaps by status")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldFilterContentGapsByStatus() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/content-gaps", testOrg.getId())
                            .param("status", "IDENTIFIED"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
        }

        @Test
        @DisplayName("Should get top opportunities")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldGetTopOpportunities() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/content-gaps/top-opportunities",
                            testOrg.getId())
                            .param("limit", "5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }

        @Test
        @DisplayName("Should update content gap action")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldUpdateContentGapAction() throws Exception {
            ContentGapActionRequest request = new ContentGapActionRequest();
            request.setAction(ContentGapStatus.PLANNED);

            mockMvc.perform(post("/api/v1/organizations/{orgId}/competitors/content-gaps/{gapId}/action",
                            testOrg.getId(), testGap.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("PLANNED"));
        }
    }

    @Nested
    @DisplayName("Strategy Recommendations")
    class RecommendationTests {

        private StrategyRecommendation testRecommendation;

        @BeforeEach
        void setUpRecommendations() {
            testRecommendation = StrategyRecommendation.builder()
                    .organization(testOrg)
                    .competitor(testCompetitor)
                    .recommendationType(RecommendationType.CONTENT)
                    .title("Create comprehensive guide")
                    .description("Create a detailed guide on this topic")
                    .expectedImpact(ImpactLevel.HIGH)
                    .effortLevel(ImpactLevel.MEDIUM)
                    .priority(1)
                    .status(RecommendationStatus.PENDING)
                    .generatedAt(Instant.now())
                    .build();
            testRecommendation = recommendationRepository.save(testRecommendation);
        }

        @Test
        @DisplayName("Should list recommendations")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldListRecommendations() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/recommendations", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))));
        }

        @Test
        @DisplayName("Should get high-impact recommendations")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldGetHighImpactRecommendations() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/recommendations/high-impact",
                            testOrg.getId())
                            .param("limit", "5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }

        @Test
        @DisplayName("Should update recommendation action")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldUpdateRecommendationAction() throws Exception {
            RecommendationActionRequest request = new RecommendationActionRequest();
            request.setAction("accept");

            mockMvc.perform(post("/api/v1/organizations/{orgId}/competitors/recommendations/{recId}/action",
                            testOrg.getId(), testRecommendation.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("ACCEPTED"));
        }
    }

    @Nested
    @DisplayName("Alert Operations")
    class AlertTests {

        @Test
        @DisplayName("Should get alert configurations")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldGetAlertConfigs() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/alerts/config", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }

        @Test
        @DisplayName("Should create alert configuration")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldCreateAlertConfig() throws Exception {
            AlertConfigRequest request = new AlertConfigRequest();
            request.setAlertType(AlertType.CONTENT_PUBLISHED);
            request.setIsEnabled(true);
            request.setNotifyInApp(true);
            request.setNotifyEmail(true);

            mockMvc.perform(post("/api/v1/organizations/{orgId}/competitors/alerts/config", testOrg.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.alertType").value("CONTENT_PUBLISHED"))
                    .andExpect(jsonPath("$.isEnabled").value(true));
        }

        @Test
        @DisplayName("Should get unread alert count")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldGetUnreadAlertCount() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/alerts/unread/count", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.count").exists());
        }
    }

    @Nested
    @DisplayName("Market Position")
    class MarketPositionTests {

        @Test
        @DisplayName("Should get current market position")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldGetCurrentMarketPosition() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/market-position", testOrg.getId()))
                    .andExpect(status().is2xxSuccessful()); // May be 200 or 404 if not yet calculated
        }

        @Test
        @DisplayName("Should get competitor comparison")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldGetCompetitorComparison() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/compare/{competitorId}",
                            testOrg.getId(), testCompetitor.getId()))
                    .andExpect(status().is2xxSuccessful()); // May be 200 or 404 if not yet calculated
        }
    }

    @Nested
    @DisplayName("Dashboard")
    class DashboardTests {

        @Test
        @DisplayName("Should get dashboard data")
        @WithMockUser(username = "test-competitor@example.com", roles = {"ADMIN"})
        void shouldGetDashboardData() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/competitors/dashboard", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalCompetitors").exists());
        }
    }
}
