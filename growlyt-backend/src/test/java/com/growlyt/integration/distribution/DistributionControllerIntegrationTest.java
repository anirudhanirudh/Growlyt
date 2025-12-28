package com.growlyt.integration.distribution;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.growlyt.module.distribution.dto.SocialAccountDto;
import com.growlyt.module.distribution.dto.SocialPostDto;
import com.growlyt.module.distribution.dto.NewsletterDto;
import com.growlyt.module.distribution.dto.RepurposedContentDto;
import com.growlyt.module.distribution.entity.*;
import com.growlyt.module.distribution.repository.*;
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
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Distribution module controllers.
 * Tests the full HTTP request/response cycle for distribution operations.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Distribution Controller Integration Tests")
@Transactional
class DistributionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private SocialAccountRepository socialAccountRepository;

    @Autowired
    private SocialPostRepository socialPostRepository;

    @Autowired
    private RepurposedContentRepository repurposedContentRepository;

    @Autowired
    private EmailIntegrationRepository emailIntegrationRepository;

    @Autowired
    private NewsletterRepository newsletterRepository;

    @Autowired
    private SyndicationChannelRepository syndicationChannelRepository;

    private Organization testOrg;
    private SocialAccount testAccount;
    private SocialPost testPost;
    private RepurposedContent testRepurposedContent;
    private EmailIntegration testEmailIntegration;
    private Newsletter testNewsletter;
    private SyndicationChannel testSyndicationChannel;

    @BeforeEach
    void setUp() {
        // Create test organization
        testOrg = Organization.builder()
                .name("Distribution Test Org")
                .slug("dist-test-org-" + UUID.randomUUID().toString().substring(0, 8))
                .subscriptionTier(SubscriptionTier.GROWTH)
                .build();
        testOrg = organizationRepository.save(testOrg);

        // Create test social account
        testAccount = SocialAccount.builder()
                .organizationId(testOrg.getId())
                .platform("linkedin")
                .accountType("personal")
                .accountId("linkedin_test_123")
                .accountName("Test LinkedIn Account")
                .accountHandle("@testaccount")
                .accessToken("encrypted_access_token")
                .refreshToken("encrypted_refresh_token")
                .tokenExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS))
                .scopes(List.of("r_liteprofile", "w_member_social"))
                .isActive(true)
                .followerCount(5000)
                .build();
        testAccount = socialAccountRepository.save(testAccount);

        // Create test social post
        testPost = SocialPost.builder()
                .organizationId(testOrg.getId())
                .socialAccountId(testAccount.getId())
                .platform("linkedin")
                .postType("text")
                .content("Test post content for integration testing")
                .hashtags(List.of("#test", "#integration"))
                .mentions(List.of())
                .mediaUrls(List.of())
                .status("draft")
                .retryCount(0)
                .isAiGenerated(false)
                .build();
        testPost = socialPostRepository.save(testPost);

        // Create test repurposed content
        testRepurposedContent = RepurposedContent.builder()
                .organizationId(testOrg.getId())
                .sourceArticleId(UUID.randomUUID())
                .contentType("linkedin_post")
                .platform("linkedin")
                .title("Generated LinkedIn Post")
                .content("Professional content for LinkedIn")
                .threadParts(new ArrayList<>())
                .hashtagSuggestions(List.of("#ContentMarketing"))
                .mediaSuggestions(new ArrayList<>())
                .status("suggested")
                .generatedAt(Instant.now())
                .build();
        testRepurposedContent = repurposedContentRepository.save(testRepurposedContent);

        // Create test email integration
        testEmailIntegration = EmailIntegration.builder()
                .organizationId(testOrg.getId())
                .platform("mailchimp")
                .accountName("Test Mailchimp")
                .accessToken("encrypted_token")
                .tokenExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS))
                .isActive(true)
                .subscriberCount(1000)
                .build();
        testEmailIntegration = emailIntegrationRepository.save(testEmailIntegration);

        // Create test newsletter
        testNewsletter = Newsletter.builder()
                .organizationId(testOrg.getId())
                .emailIntegrationId(testEmailIntegration.getId())
                .name("Weekly Newsletter")
                .subject("Your Weekly Update")
                .previewText("Check out what's new")
                .fromName("Test Sender")
                .fromEmail("test@example.com")
                .replyTo("reply@example.com")
                .recipientListId("list_123")
                .contentJson(List.of(Map.of("type", "heading", "content", "Hello")))
                .contentHtml("<html><body>Hello</body></html>")
                .includedArticles(new ArrayList<>())
                .status("draft")
                .build();
        testNewsletter = newsletterRepository.save(testNewsletter);

        // Create test syndication channel
        testSyndicationChannel = SyndicationChannel.builder()
                .organizationId(testOrg.getId())
                .platform("medium")
                .channelName("Test Medium Publication")
                .channelType("publication")
                .accessToken("encrypted_token")
                .isActive(true)
                .build();
        testSyndicationChannel = syndicationChannelRepository.save(testSyndicationChannel);
    }

    @Nested
    @DisplayName("Social Account Controller Tests")
    class SocialAccountControllerTests {

        @Test
        @DisplayName("Should list all social accounts")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldListSocialAccounts() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/social-accounts", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                    .andExpect(jsonPath("$[0].platform").value("linkedin"));
        }

        @Test
        @DisplayName("Should get accounts summary")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetAccountsSummary() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/social-accounts/summary", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalAccounts").exists())
                    .andExpect(jsonPath("$.activeAccounts").exists())
                    .andExpect(jsonPath("$.byPlatform").exists());
        }

        @Test
        @DisplayName("Should get account by ID")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetAccountById() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/social-accounts/{accountId}",
                            testOrg.getId(), testAccount.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(testAccount.getId().toString()))
                    .andExpect(jsonPath("$.platform").value("linkedin"))
                    .andExpect(jsonPath("$.accountName").value("Test LinkedIn Account"));
        }

        @Test
        @DisplayName("Should return 404 for non-existent account")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldReturn404ForNonExistentAccount() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/social-accounts/{accountId}",
                            testOrg.getId(), UUID.randomUUID()))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should get account health status")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetAccountHealth() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/social-accounts/health", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$[0].accountId").exists())
                    .andExpect(jsonPath("$[0].status").exists());
        }

        @Test
        @DisplayName("Should disconnect account")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldDisconnectAccount() throws Exception {
            mockMvc.perform(delete("/api/v1/organizations/{orgId}/distribution/social-accounts/{accountId}",
                            testOrg.getId(), testAccount.getId()))
                    .andExpect(status().isNoContent());

            // Verify account is disconnected
            SocialAccount updated = socialAccountRepository.findById(testAccount.getId()).orElseThrow();
            Assertions.assertFalse(updated.getIsActive());
        }
    }

    @Nested
    @DisplayName("Social Post Controller Tests")
    class SocialPostControllerTests {

        @Test
        @DisplayName("Should list social posts")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldListSocialPosts() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/social-posts", testOrg.getId())
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items").isArray())
                    .andExpect(jsonPath("$.pagination").exists())
                    .andExpect(jsonPath("$.summary").exists());
        }

        @Test
        @DisplayName("Should get post by ID")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetPostById() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/social-posts/{postId}",
                            testOrg.getId(), testPost.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(testPost.getId().toString()))
                    .andExpect(jsonPath("$.platform").value("linkedin"))
                    .andExpect(jsonPath("$.content").value("Test post content for integration testing"));
        }

        @Test
        @DisplayName("Should create a new post")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldCreatePost() throws Exception {
            SocialPostDto.CreateRequest request = SocialPostDto.CreateRequest.builder()
                    .socialAccountId(testAccount.getId())
                    .content("New integration test post")
                    .hashtags(List.of("#newpost"))
                    .build();

            mockMvc.perform(post("/api/v1/organizations/{orgId}/distribution/social-posts", testOrg.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.content").value("New integration test post"))
                    .andExpect(jsonPath("$.status").value("draft"));
        }

        @Test
        @DisplayName("Should update a post")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldUpdatePost() throws Exception {
            SocialPostDto.UpdateRequest request = SocialPostDto.UpdateRequest.builder()
                    .content("Updated post content")
                    .build();

            mockMvc.perform(put("/api/v1/organizations/{orgId}/distribution/social-posts/{postId}",
                            testOrg.getId(), testPost.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").value("Updated post content"));
        }

        @Test
        @DisplayName("Should delete a draft post")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldDeleteDraftPost() throws Exception {
            mockMvc.perform(delete("/api/v1/organizations/{orgId}/distribution/social-posts/{postId}",
                            testOrg.getId(), testPost.getId()))
                    .andExpect(status().isNoContent());

            Assertions.assertFalse(socialPostRepository.existsById(testPost.getId()));
        }

        @Test
        @DisplayName("Should get calendar view")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetCalendarView() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/social-posts/calendar", testOrg.getId())
                            .param("month", "2024-12"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.month").exists())
                    .andExpect(jsonPath("$.days").isArray());
        }

        @Test
        @DisplayName("Should get optimal times")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetOptimalTimes() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/social-posts/optimal-times", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }
    }

    @Nested
    @DisplayName("Repurposed Content Controller Tests")
    class RepurposedContentControllerTests {

        @Test
        @DisplayName("Should list repurposed content suggestions")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldListSuggestions() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/repurposed-content", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }

        @Test
        @DisplayName("Should get suggestion by ID")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetSuggestionById() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/repurposed-content/{suggestionId}",
                            testOrg.getId(), testRepurposedContent.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(testRepurposedContent.getId().toString()))
                    .andExpect(jsonPath("$.contentType").value("linkedin_post"));
        }

        @Test
        @DisplayName("Should get available content types")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetContentTypes() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/repurposed-content/content-types", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$[?(@.type == 'linkedin_post')]").exists());
        }

        @Test
        @DisplayName("Should dismiss suggestion")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldDismissSuggestion() throws Exception {
            RepurposedContentDto.DismissRequest request = RepurposedContentDto.DismissRequest.builder()
                    .reason("Not relevant")
                    .build();

            mockMvc.perform(post("/api/v1/organizations/{orgId}/distribution/repurposed-content/{suggestionId}/dismiss",
                            testOrg.getId(), testRepurposedContent.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("dismissed"));
        }
    }

    @Nested
    @DisplayName("Newsletter Controller Tests")
    class NewsletterControllerTests {

        @Test
        @DisplayName("Should list newsletters")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldListNewsletters() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/newsletters", testOrg.getId())
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items").isArray())
                    .andExpect(jsonPath("$.summary").exists());
        }

        @Test
        @DisplayName("Should get newsletter by ID")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetNewsletterById() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/newsletters/{newsletterId}",
                            testOrg.getId(), testNewsletter.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(testNewsletter.getId().toString()))
                    .andExpect(jsonPath("$.name").value("Weekly Newsletter"));
        }

        @Test
        @DisplayName("Should create a newsletter")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldCreateNewsletter() throws Exception {
            NewsletterDto.CreateRequest request = NewsletterDto.CreateRequest.builder()
                    .emailIntegrationId(testEmailIntegration.getId())
                    .name("New Newsletter")
                    .subject("Test Subject")
                    .fromName("Sender")
                    .fromEmail("sender@example.com")
                    .recipientListId("list_456")
                    .contentBlocks(List.of(
                            NewsletterDto.ContentBlock.builder()
                                    .type("heading")
                                    .content("Welcome")
                                    .build()
                    ))
                    .build();

            mockMvc.perform(post("/api/v1/organizations/{orgId}/distribution/newsletters", testOrg.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.name").value("New Newsletter"))
                    .andExpect(jsonPath("$.status").value("draft"));
        }

        @Test
        @DisplayName("Should update newsletter")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldUpdateNewsletter() throws Exception {
            NewsletterDto.UpdateRequest request = NewsletterDto.UpdateRequest.builder()
                    .name("Updated Newsletter")
                    .subject("Updated Subject")
                    .build();

            mockMvc.perform(put("/api/v1/organizations/{orgId}/distribution/newsletters/{newsletterId}",
                            testOrg.getId(), testNewsletter.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Updated Newsletter"))
                    .andExpect(jsonPath("$.subject").value("Updated Subject"));
        }

        @Test
        @DisplayName("Should duplicate newsletter")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldDuplicateNewsletter() throws Exception {
            mockMvc.perform(post("/api/v1/organizations/{orgId}/distribution/newsletters/{newsletterId}/duplicate",
                            testOrg.getId(), testNewsletter.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Weekly Newsletter (Copy)"))
                    .andExpect(jsonPath("$.status").value("draft"));
        }

        @Test
        @DisplayName("Should delete newsletter")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldDeleteNewsletter() throws Exception {
            mockMvc.perform(delete("/api/v1/organizations/{orgId}/distribution/newsletters/{newsletterId}",
                            testOrg.getId(), testNewsletter.getId()))
                    .andExpect(status().isNoContent());

            Assertions.assertFalse(newsletterRepository.existsById(testNewsletter.getId()));
        }

        @Test
        @DisplayName("Should get available articles for newsletter")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetAvailableArticles() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/newsletters/available-articles", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }
    }

    @Nested
    @DisplayName("Syndication Controller Tests")
    class SyndicationControllerTests {

        @Test
        @DisplayName("Should list syndication channels")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldListChannels() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/syndication/channels", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
        }

        @Test
        @DisplayName("Should get channel by ID")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetChannelById() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/syndication/channels/{channelId}",
                            testOrg.getId(), testSyndicationChannel.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(testSyndicationChannel.getId().toString()))
                    .andExpect(jsonPath("$.platform").value("medium"));
        }

        @Test
        @DisplayName("Should get syndication summary")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetSyndicationSummary() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/syndication/summary", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.activeChannels").exists())
                    .andExpect(jsonPath("$.totalSubmissions").exists());
        }
    }

    @Nested
    @DisplayName("Distribution Dashboard Controller Tests")
    class DashboardControllerTests {

        @Test
        @DisplayName("Should get dashboard overview")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetDashboardOverview() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/dashboard", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.connectedAccounts").exists())
                    .andExpect(jsonPath("$.scheduledPosts").exists())
                    .andExpect(jsonPath("$.newsletterSubscribers").exists());
        }

        @Test
        @DisplayName("Should get quick stats")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetQuickStats() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/dashboard/quick-stats", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalReach").exists())
                    .andExpect(jsonPath("$.postsThisWeek").exists())
                    .andExpect(jsonPath("$.engagementRate").exists());
        }

        @Test
        @DisplayName("Should get recent activity")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetRecentActivity() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/dashboard/recent-activity", testOrg.getId())
                            .param("limit", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }
    }

    @Nested
    @DisplayName("Social Analytics Controller Tests")
    class SocialAnalyticsControllerTests {

        @Test
        @DisplayName("Should get analytics overview")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetAnalyticsOverview() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/analytics/overview", testOrg.getId())
                            .param("period", "30d"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalPosts").exists())
                    .andExpect(jsonPath("$.totalEngagement").exists());
        }

        @Test
        @DisplayName("Should get platform breakdown")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetPlatformBreakdown() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/analytics/by-platform", testOrg.getId())
                            .param("period", "30d"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }

        @Test
        @DisplayName("Should get engagement heatmap")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetEngagementHeatmap() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/analytics/heatmap", testOrg.getId())
                            .param("period", "30d"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }
    }

    @Nested
    @DisplayName("Email Integration Controller Tests")
    class EmailIntegrationControllerTests {

        @Test
        @DisplayName("Should list email integrations")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldListIntegrations() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/email-integrations", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
        }

        @Test
        @DisplayName("Should get integration summary")
        @WithMockUser(username = "test@example.com", roles = {"ADMIN"})
        void shouldGetIntegrationSummary() throws Exception {
            mockMvc.perform(get("/api/v1/organizations/{orgId}/distribution/email-integrations/summary", testOrg.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.connectedPlatforms").exists())
                    .andExpect(jsonPath("$.totalSubscribers").exists())
                    .andExpect(jsonPath("$.totalLists").exists());
        }
    }
}
