package com.growlyt.integration.external;

import com.growlyt.module.external.dto.CmsConnectionDto;
import com.growlyt.module.external.dto.CmsPublishDto;
import com.growlyt.module.external.entity.*;
import com.growlyt.module.external.repository.*;
import com.growlyt.module.external.service.cms.*;
import com.growlyt.module.external.service.integration.CmsIntegrationService;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.system.service.AuditService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Integration tests for CmsIntegrationService (INT-160, INT-161, INT-162).
 * Tests unified CMS integration for WordPress, Wix, and Shopify.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CMS Integration Service Tests")
class CmsIntegrationServiceTest {

    @Mock
    private CmsConnectionRepository connectionRepository;

    @Mock
    private CmsPublishLogRepository publishLogRepository;

    @Mock
    private ExternalSiteRepository siteRepository;

    @Mock
    private CmsClientFactory clientFactory;

    @Mock
    private AuditService auditService;

    @Mock
    private WordPressClient wordPressClient;

    @Mock
    private WixClient wixClient;

    @Mock
    private ShopifyClient shopifyClient;

    @InjectMocks
    private CmsIntegrationService cmsIntegrationService;

    private UUID organizationId;
    private UUID siteId;
    private UUID userId;
    private Organization organization;
    private ExternalSite externalSite;
    private CmsConnection cmsConnection;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        siteId = UUID.randomUUID();
        userId = UUID.randomUUID();

        organization = new Organization();
        organization.setId(organizationId);

        externalSite = ExternalSite.builder()
                .id(siteId)
                .organization(organization)
                .name("Test Site")
                .siteUrl("https://example.com")
                .siteType(ExternalSiteType.WORDPRESS.name())
                .isActive(true)
                .build();

        cmsConnection = CmsConnection.builder()
                .id(UUID.randomUUID())
                .organization(organization)
                .externalSite(externalSite)
                .cmsType(ExternalSiteType.WORDPRESS.name())
                .authType(CmsAuthType.APPLICATION_PASSWORD.name())
                .status(CmsConnectionStatus.CONNECTED.name())
                .accessToken("test-token")
                .lastVerifiedAt(Instant.now())
                .build();
    }

    // ==================== Connection Tests ====================

    @Nested
    @DisplayName("API Key Connection Tests")
    class ApiKeyConnectionTests {

        @Test
        @DisplayName("Should successfully connect WordPress with application password")
        void shouldConnectWordPressWithApplicationPassword() {
            // Given
            CmsConnectionDto.ApiKeyConnectRequest request = new CmsConnectionDto.ApiKeyConnectRequest();
            request.setUsername("admin");
            request.setApiKey("xxxx xxxx xxxx xxxx");

            when(siteRepository.findByOrganizationIdAndId(organizationId, siteId))
                    .thenReturn(Optional.of(externalSite));
            when(connectionRepository.findByExternalSiteId(siteId))
                    .thenReturn(Optional.empty());
            when(connectionRepository.save(any(CmsConnection.class)))
                    .thenAnswer(inv -> inv.getArgument(0));
            when(clientFactory.getClient(ExternalSiteType.WORDPRESS))
                    .thenReturn(wordPressClient);
            when(wordPressClient.verifyConnection(any()))
                    .thenReturn(CmsConnectionDto.VerificationResponse.builder()
                            .valid(true)
                            .status("CONNECTED")
                            .message("Connection verified")
                            .lastVerifiedAt(Instant.now())
                            .build());

            // When
            CmsConnectionDto.ConnectionResponse response = cmsIntegrationService.connectWithCredentials(
                    organizationId, siteId, request, userId);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo("CONNECTED");
            verify(connectionRepository, times(2)).save(any(CmsConnection.class));
            verify(auditService).logAction(eq("CMS_CONNECTED"), eq(organizationId), anyMap());
        }

        @Test
        @DisplayName("Should handle connection verification failure")
        void shouldHandleConnectionVerificationFailure() {
            // Given
            CmsConnectionDto.ApiKeyConnectRequest request = new CmsConnectionDto.ApiKeyConnectRequest();
            request.setUsername("admin");
            request.setApiKey("invalid-key");

            when(siteRepository.findByOrganizationIdAndId(organizationId, siteId))
                    .thenReturn(Optional.of(externalSite));
            when(connectionRepository.findByExternalSiteId(siteId))
                    .thenReturn(Optional.empty());
            when(connectionRepository.save(any(CmsConnection.class)))
                    .thenAnswer(inv -> inv.getArgument(0));
            when(clientFactory.getClient(ExternalSiteType.WORDPRESS))
                    .thenReturn(wordPressClient);
            when(wordPressClient.verifyConnection(any()))
                    .thenReturn(CmsConnectionDto.VerificationResponse.builder()
                            .valid(false)
                            .status("ERROR")
                            .message("Invalid credentials")
                            .build());

            // When
            CmsConnectionDto.ConnectionResponse response = cmsIntegrationService.connectWithCredentials(
                    organizationId, siteId, request, userId);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo("ERROR");
            assertThat(response.getErrorMessage()).isEqualTo("Invalid credentials");
        }
    }

    // ==================== Content Publishing Tests ====================

    @Nested
    @DisplayName("Content Publishing Tests")
    class ContentPublishingTests {

        @Test
        @DisplayName("Should successfully publish content to WordPress")
        void shouldPublishContentToWordPress() {
            // Given
            CmsPublishDto.PublishRequest request = CmsPublishDto.PublishRequest.builder()
                    .title("Test Article")
                    .content("<p>This is test content</p>")
                    .excerpt("Test excerpt")
                    .slug("test-article")
                    .status("publish")
                    .build();

            when(connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId))
                    .thenReturn(Optional.of(cmsConnection));
            when(publishLogRepository.save(any(CmsPublishLog.class)))
                    .thenAnswer(inv -> {
                        CmsPublishLog log = inv.getArgument(0);
                        log.setId(UUID.randomUUID());
                        return log;
                    });
            when(clientFactory.getClient(ExternalSiteType.WORDPRESS))
                    .thenReturn(wordPressClient);
            when(wordPressClient.publishPost(eq(cmsConnection), any(CmsClient.PublishRequest.class)))
                    .thenReturn(new CmsClient.PublishResult(
                            true,
                            "123",
                            "https://example.com/test-article",
                            null,
                            Map.of()
                    ));
            when(siteRepository.save(any(ExternalSite.class)))
                    .thenReturn(externalSite);

            // When
            CmsPublishDto.PublishResponse response = cmsIntegrationService.publishContent(
                    organizationId, siteId, request, userId);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo("PUBLISHED");
            assertThat(response.getExternalPostId()).isEqualTo("123");
            assertThat(response.getPublishedUrl()).isEqualTo("https://example.com/test-article");
            verify(publishLogRepository, times(2)).save(any(CmsPublishLog.class));
        }

        @Test
        @DisplayName("Should handle publish failure gracefully")
        void shouldHandlePublishFailure() {
            // Given
            CmsPublishDto.PublishRequest request = CmsPublishDto.PublishRequest.builder()
                    .title("Test Article")
                    .content("<p>Content</p>")
                    .status("publish")
                    .build();

            when(connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId))
                    .thenReturn(Optional.of(cmsConnection));
            when(publishLogRepository.save(any(CmsPublishLog.class)))
                    .thenAnswer(inv -> {
                        CmsPublishLog log = inv.getArgument(0);
                        log.setId(UUID.randomUUID());
                        return log;
                    });
            when(clientFactory.getClient(ExternalSiteType.WORDPRESS))
                    .thenReturn(wordPressClient);
            when(wordPressClient.publishPost(eq(cmsConnection), any(CmsClient.PublishRequest.class)))
                    .thenReturn(new CmsClient.PublishResult(
                            false,
                            null,
                            null,
                            "API Error: Unauthorized",
                            null
                    ));

            // When
            CmsPublishDto.PublishResponse response = cmsIntegrationService.publishContent(
                    organizationId, siteId, request, userId);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo("FAILED");
            assertThat(response.getErrorMessage()).isEqualTo("API Error: Unauthorized");
        }

        @Test
        @DisplayName("Should throw exception when CMS not connected")
        void shouldThrowExceptionWhenCmsNotConnected() {
            // Given
            cmsConnection.setStatusEnum(CmsConnectionStatus.DISCONNECTED);
            CmsPublishDto.PublishRequest request = CmsPublishDto.PublishRequest.builder()
                    .title("Test")
                    .content("Content")
                    .build();

            when(connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId))
                    .thenReturn(Optional.of(cmsConnection));

            // When/Then
            assertThatThrownBy(() -> cmsIntegrationService.publishContent(
                    organizationId, siteId, request, userId))
                    .isInstanceOf(com.growlyt.common.exception.BusinessException.class)
                    .hasMessageContaining("not connected");
        }
    }

    // ==================== Verification Tests ====================

    @Nested
    @DisplayName("Connection Verification Tests")
    class VerificationTests {

        @Test
        @DisplayName("Should verify connection successfully")
        void shouldVerifyConnectionSuccessfully() {
            // Given
            when(connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId))
                    .thenReturn(Optional.of(cmsConnection));
            when(clientFactory.getClient(ExternalSiteType.WORDPRESS))
                    .thenReturn(wordPressClient);
            when(wordPressClient.verifyConnection(cmsConnection))
                    .thenReturn(CmsConnectionDto.VerificationResponse.builder()
                            .valid(true)
                            .status("CONNECTED")
                            .message("Connection verified")
                            .lastVerifiedAt(Instant.now())
                            .build());
            when(connectionRepository.save(any(CmsConnection.class)))
                    .thenReturn(cmsConnection);

            // When
            CmsConnectionDto.VerificationResponse response = cmsIntegrationService.verifyConnection(
                    organizationId, siteId);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.isValid()).isTrue();
            assertThat(response.getStatus()).isEqualTo("CONNECTED");
        }

        @Test
        @DisplayName("Should refresh token when near expiry before verification")
        void shouldRefreshTokenWhenNearExpiry() {
            // Given
            cmsConnection.setTokenExpiresAt(Instant.now().plusSeconds(60)); // Expires in 60 seconds
            cmsConnection.setRefreshToken("refresh-token");

            when(connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId))
                    .thenReturn(Optional.of(cmsConnection));
            when(clientFactory.getClient(ExternalSiteType.WORDPRESS))
                    .thenReturn(wordPressClient);
            when(wordPressClient.refreshToken(cmsConnection))
                    .thenReturn(new CmsClient.TokenRefreshResult(
                            true,
                            "new-access-token",
                            "new-refresh-token",
                            Instant.now().plusSeconds(3600),
                            null
                    ));
            when(wordPressClient.verifyConnection(any()))
                    .thenReturn(CmsConnectionDto.VerificationResponse.builder()
                            .valid(true)
                            .status("CONNECTED")
                            .lastVerifiedAt(Instant.now())
                            .build());
            when(connectionRepository.save(any(CmsConnection.class)))
                    .thenReturn(cmsConnection);

            // When
            CmsConnectionDto.VerificationResponse response = cmsIntegrationService.verifyConnection(
                    organizationId, siteId);

            // Then
            assertThat(response.isValid()).isTrue();
            verify(wordPressClient).refreshToken(any());
        }
    }

    // ==================== Disconnect Tests ====================

    @Nested
    @DisplayName("Disconnect Tests")
    class DisconnectTests {

        @Test
        @DisplayName("Should disconnect CMS successfully")
        void shouldDisconnectCmsSuccessfully() {
            // Given
            when(connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId))
                    .thenReturn(Optional.of(cmsConnection));
            when(connectionRepository.save(any(CmsConnection.class)))
                    .thenReturn(cmsConnection);

            // When
            cmsIntegrationService.disconnect(organizationId, siteId);

            // Then
            verify(connectionRepository).save(argThat(conn ->
                    conn.getStatusEnum() == CmsConnectionStatus.DISCONNECTED &&
                            conn.getAccessToken() == null &&
                            conn.getRefreshToken() == null
            ));
            verify(auditService).logAction(eq("CMS_DISCONNECTED"), eq(organizationId), anyMap());
        }
    }

    // ==================== Categories & Tags Tests ====================

    @Nested
    @DisplayName("Categories and Tags Tests")
    class CategoriesAndTagsTests {

        @Test
        @DisplayName("Should get categories from CMS")
        void shouldGetCategoriesFromCms() {
            // Given
            List<CmsClient.CmsCategory> categories = List.of(
                    new CmsClient.CmsCategory("1", "Technology", "technology", null),
                    new CmsClient.CmsCategory("2", "Business", "business", null)
            );

            when(connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId))
                    .thenReturn(Optional.of(cmsConnection));
            when(clientFactory.getClient(ExternalSiteType.WORDPRESS))
                    .thenReturn(wordPressClient);
            when(wordPressClient.getCategories(cmsConnection))
                    .thenReturn(categories);

            // When
            List<CmsClient.CmsCategory> result = cmsIntegrationService.getCategories(organizationId, siteId);

            // Then
            assertThat(result).hasSize(2);
            assertThat(result.get(0).name()).isEqualTo("Technology");
        }

        @Test
        @DisplayName("Should get tags from CMS")
        void shouldGetTagsFromCms() {
            // Given
            List<CmsClient.CmsTag> tags = List.of(
                    new CmsClient.CmsTag("1", "SEO", "seo"),
                    new CmsClient.CmsTag("2", "Marketing", "marketing")
            );

            when(connectionRepository.findByOrganizationIdAndExternalSiteId(organizationId, siteId))
                    .thenReturn(Optional.of(cmsConnection));
            when(clientFactory.getClient(ExternalSiteType.WORDPRESS))
                    .thenReturn(wordPressClient);
            when(wordPressClient.getTags(cmsConnection))
                    .thenReturn(tags);

            // When
            List<CmsClient.CmsTag> result = cmsIntegrationService.getTags(organizationId, siteId);

            // Then
            assertThat(result).hasSize(2);
            assertThat(result.get(0).name()).isEqualTo("SEO");
        }
    }
}
