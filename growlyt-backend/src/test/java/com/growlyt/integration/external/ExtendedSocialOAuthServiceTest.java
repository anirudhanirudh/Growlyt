package com.growlyt.integration.external;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.module.distribution.config.TokenEncryptionService;
import com.growlyt.module.external.dto.ExtendedSocialAccountDto;
import com.growlyt.module.external.entity.ExtendedSocialAccount;
import com.growlyt.module.external.repository.ExtendedSocialAccountRepository;
import com.growlyt.module.external.service.integration.ExtendedSocialOAuthService;
import com.growlyt.module.external.service.social.*;
import com.growlyt.module.system.service.AuditService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Integration tests for ExtendedSocialOAuthService (INT-163).
 * Tests OAuth flows for YouTube, TikTok, Pinterest, and Threads.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Extended Social OAuth Service Tests")
class ExtendedSocialOAuthServiceTest {

    @Mock
    private ExtendedSocialAccountRepository accountRepository;

    @Mock
    private TokenEncryptionService encryptionService;

    @Mock
    private AuditService auditService;

    @Mock
    private YouTubeClient youTubeClient;

    @Mock
    private TikTokClient tikTokClient;

    @Mock
    private PinterestClient pinterestClient;

    @Mock
    private ThreadsClient threadsClient;

    @InjectMocks
    private ExtendedSocialOAuthService oauthService;

    private UUID organizationId;
    private UUID userId;
    private UUID accountId;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        userId = UUID.randomUUID();
        accountId = UUID.randomUUID();
    }

    // ==================== Platform Info Tests ====================

    @Nested
    @DisplayName("Supported Platforms Tests")
    class SupportedPlatformsTests {

        @Test
        @DisplayName("Should return all supported platforms")
        void shouldReturnAllSupportedPlatforms() {
            // When
            List<ExtendedSocialAccountDto.PlatformInfo> platforms = oauthService.getSupportedPlatforms();

            // Then
            assertThat(platforms).hasSize(4);
            assertThat(platforms).extracting(ExtendedSocialAccountDto.PlatformInfo::getPlatform)
                    .containsExactlyInAnyOrder("youtube", "tiktok", "pinterest", "threads");
        }

        @Test
        @DisplayName("Should include OAuth type and scopes for each platform")
        void shouldIncludeOAuthTypeAndScopes() {
            // When
            List<ExtendedSocialAccountDto.PlatformInfo> platforms = oauthService.getSupportedPlatforms();

            // Then
            assertThat(platforms).allMatch(p -> p.getAuthType() != null && !p.getAuthType().isEmpty());
            assertThat(platforms).allMatch(p -> p.getDefaultScopes() != null && !p.getDefaultScopes().isEmpty());
        }
    }

    // ==================== OAuth Initiation Tests ====================

    @Nested
    @DisplayName("OAuth Initiation Tests")
    class OAuthInitiationTests {

        @Test
        @DisplayName("Should initiate YouTube OAuth successfully")
        void shouldInitiateYouTubeOAuth() {
            // Given
            ExtendedSocialAccountDto.ConnectRequest request = new ExtendedSocialAccountDto.ConnectRequest();
            request.setRedirectUrl("https://app.growlyt.site/oauth/callback");

            ExtendedSocialAccountDto.AuthorizationUrl expectedAuth =
                    ExtendedSocialAccountDto.AuthorizationUrl.builder()
                            .authUrl("https://accounts.google.com/o/oauth2/v2/auth?...")
                            .state("test-state")
                            .platform("youtube")
                            .expiresAt(Instant.now().plusSeconds(600))
                            .build();

            when(youTubeClient.getAuthorizationUrl(anyString(), anyString(), any()))
                    .thenReturn(expectedAuth);

            // When
            ExtendedSocialAccountDto.AuthorizationUrl result = oauthService.initiateOAuth(
                    organizationId, "youtube", request, userId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getPlatform()).isEqualTo("youtube");
            assertThat(result.getAuthUrl()).isNotNull();
        }

        @Test
        @DisplayName("Should initiate TikTok OAuth successfully")
        void shouldInitiateTikTokOAuth() {
            // Given
            ExtendedSocialAccountDto.ConnectRequest request = new ExtendedSocialAccountDto.ConnectRequest();
            request.setRedirectUrl("https://app.growlyt.site/oauth/callback");

            when(tikTokClient.getAuthorizationUrl(anyString(), anyString(), any()))
                    .thenReturn(ExtendedSocialAccountDto.AuthorizationUrl.builder()
                            .authUrl("https://www.tiktok.com/v2/auth/authorize/?...")
                            .state("test-state")
                            .platform("tiktok")
                            .expiresAt(Instant.now().plusSeconds(600))
                            .build());

            // When
            ExtendedSocialAccountDto.AuthorizationUrl result = oauthService.initiateOAuth(
                    organizationId, "tiktok", request, userId);

            // Then
            assertThat(result.getPlatform()).isEqualTo("tiktok");
        }

        @Test
        @DisplayName("Should throw exception for unsupported platform")
        void shouldThrowExceptionForUnsupportedPlatform() {
            // Given
            ExtendedSocialAccountDto.ConnectRequest request = new ExtendedSocialAccountDto.ConnectRequest();
            request.setRedirectUrl("https://app.growlyt.site/oauth/callback");

            // When/Then
            assertThatThrownBy(() -> oauthService.initiateOAuth(
                    organizationId, "unsupported_platform", request, userId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Unsupported platform");
        }

        @Test
        @DisplayName("Should use custom scopes when provided")
        void shouldUseCustomScopesWhenProvided() {
            // Given
            ExtendedSocialAccountDto.ConnectRequest request = new ExtendedSocialAccountDto.ConnectRequest();
            request.setRedirectUrl("https://app.growlyt.site/oauth/callback");
            request.setScopes(List.of("user.info.basic", "video.upload"));

            when(youTubeClient.getAuthorizationUrl(anyString(), anyString(), any()))
                    .thenReturn(ExtendedSocialAccountDto.AuthorizationUrl.builder()
                            .authUrl("https://accounts.google.com/...")
                            .platform("youtube")
                            .build());

            // When
            oauthService.initiateOAuth(organizationId, "youtube", request, userId);

            // Then
            verify(youTubeClient).getAuthorizationUrl(
                    eq("https://app.growlyt.site/oauth/callback"),
                    anyString(),
                    eq(new String[]{"user.info.basic", "video.upload"})
            );
        }
    }

    // ==================== OAuth Callback Tests ====================

    @Nested
    @DisplayName("OAuth Callback Tests")
    class OAuthCallbackTests {

        @Test
        @DisplayName("Should handle OAuth error callback")
        void shouldHandleOAuthErrorCallback() {
            // Given
            ExtendedSocialAccountDto.OAuthCallbackRequest request =
                    new ExtendedSocialAccountDto.OAuthCallbackRequest();
            request.setError("access_denied");
            request.setErrorDescription("User denied access");
            request.setState("some-state");

            // When/Then
            assertThatThrownBy(() -> oauthService.handleOAuthCallback("youtube", request))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("User denied access");
        }

        @Test
        @DisplayName("Should reject invalid state")
        void shouldRejectInvalidState() {
            // Given
            ExtendedSocialAccountDto.OAuthCallbackRequest request =
                    new ExtendedSocialAccountDto.OAuthCallbackRequest();
            request.setCode("auth-code");
            request.setState("invalid-state");

            // When/Then
            assertThatThrownBy(() -> oauthService.handleOAuthCallback("youtube", request))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Invalid OAuth state");
        }
    }

    // ==================== Token Refresh Tests ====================

    @Nested
    @DisplayName("Token Refresh Tests")
    class TokenRefreshTests {

        @Test
        @DisplayName("Should refresh token successfully")
        void shouldRefreshTokenSuccessfully() {
            // Given
            ExtendedSocialAccount account = createMockAccount("youtube");
            account.setRefreshToken("encrypted-refresh-token");

            when(accountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(account));
            when(encryptionService.decrypt("encrypted-refresh-token"))
                    .thenReturn("actual-refresh-token");
            when(youTubeClient.refreshToken("actual-refresh-token"))
                    .thenReturn(new ExtendedSocialClient.TokenResponse(
                            "new-access-token",
                            "new-refresh-token",
                            3600L,
                            "Bearer",
                            "youtube.readonly"
                    ));
            when(encryptionService.encrypt(anyString())).thenReturn("encrypted-token");
            when(accountRepository.save(any())).thenReturn(account);

            // When
            ExtendedSocialAccountDto.TokenRefreshResponse result =
                    oauthService.refreshAccountToken(organizationId, accountId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getPlatform()).isEqualTo("youtube");
            verify(accountRepository).save(any(ExtendedSocialAccount.class));
        }

        @Test
        @DisplayName("Should fail refresh when no refresh token exists")
        void shouldFailRefreshWhenNoRefreshToken() {
            // Given
            ExtendedSocialAccount account = createMockAccount("youtube");
            account.setRefreshToken(null);

            when(accountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(account));

            // When/Then
            assertThatThrownBy(() -> oauthService.refreshAccountToken(organizationId, accountId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("does not have a refresh token");
        }

        @Test
        @DisplayName("Should handle refresh failure gracefully")
        void shouldHandleRefreshFailureGracefully() {
            // Given
            ExtendedSocialAccount account = createMockAccount("youtube");
            account.setRefreshToken("encrypted-refresh-token");

            when(accountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(account));
            when(encryptionService.decrypt("encrypted-refresh-token"))
                    .thenReturn("actual-refresh-token");
            when(youTubeClient.refreshToken(anyString()))
                    .thenThrow(new RuntimeException("Token expired"));
            when(accountRepository.save(any())).thenReturn(account);

            // When
            ExtendedSocialAccountDto.TokenRefreshResponse result =
                    oauthService.refreshAccountToken(organizationId, accountId);

            // Then
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getMessage()).contains("Token refresh failed");
        }
    }

    // ==================== Connection Verification Tests ====================

    @Nested
    @DisplayName("Connection Verification Tests")
    class ConnectionVerificationTests {

        @Test
        @DisplayName("Should verify connection successfully")
        void shouldVerifyConnectionSuccessfully() {
            // Given
            ExtendedSocialAccount account = createMockAccount("pinterest");
            account.setAccessToken("encrypted-access-token");
            account.setTokenExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS));

            when(accountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(account));
            when(encryptionService.decrypt("encrypted-access-token"))
                    .thenReturn("actual-access-token");
            when(pinterestClient.verifyConnection("actual-access-token"))
                    .thenReturn(true);
            when(accountRepository.save(any())).thenReturn(account);

            // When
            ExtendedSocialAccountDto.VerificationResponse result =
                    oauthService.verifyAccountConnection(organizationId, accountId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.isValid()).isTrue();
            assertThat(result.getMessage()).contains("valid");
        }

        @Test
        @DisplayName("Should refresh token before verification if expired")
        void shouldRefreshTokenBeforeVerificationIfExpired() {
            // Given
            ExtendedSocialAccount account = createMockAccount("youtube");
            account.setAccessToken("encrypted-access-token");
            account.setRefreshToken("encrypted-refresh-token");
            account.setTokenExpiresAt(Instant.now().minus(5, ChronoUnit.MINUTES)); // Expired

            when(accountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(account));
            when(encryptionService.decrypt("encrypted-refresh-token"))
                    .thenReturn("refresh-token");
            when(youTubeClient.refreshToken("refresh-token"))
                    .thenReturn(new ExtendedSocialClient.TokenResponse(
                            "new-access-token",
                            null,
                            3600L,
                            "Bearer",
                            null
                    ));
            when(encryptionService.encrypt(anyString())).thenReturn("new-encrypted-token");
            when(accountRepository.save(any())).thenReturn(account);
            when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
            when(encryptionService.decrypt(any())).thenReturn("new-access-token");
            when(youTubeClient.verifyConnection(any())).thenReturn(true);

            // When
            ExtendedSocialAccountDto.VerificationResponse result =
                    oauthService.verifyAccountConnection(organizationId, accountId);

            // Then
            verify(youTubeClient).refreshToken(anyString());
        }
    }

    // ==================== Disconnect Tests ====================

    @Nested
    @DisplayName("Disconnect Tests")
    class DisconnectTests {

        @Test
        @DisplayName("Should disconnect account successfully")
        void shouldDisconnectAccountSuccessfully() {
            // Given
            ExtendedSocialAccount account = createMockAccount("tiktok");

            when(accountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(account));
            when(accountRepository.save(any())).thenReturn(account);

            // When
            ExtendedSocialAccountDto.DisconnectResponse result =
                    oauthService.disconnectAccount(organizationId, accountId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.isDisconnected()).isTrue();
            assertThat(result.getPlatform()).isEqualTo("tiktok");
            verify(accountRepository).save(argThat(acc ->
                    !acc.getIsActive() &&
                            acc.getAccessToken() == null &&
                            acc.getRefreshToken() == null
            ));
            verify(auditService).logAction(eq("SOCIAL_PLATFORM_DISCONNECTED"), eq(organizationId), anyMap());
        }
    }

    // ==================== Access Token Tests ====================

    @Nested
    @DisplayName("Access Token Tests")
    class AccessTokenTests {

        @Test
        @DisplayName("Should return decrypted access token for active account")
        void shouldReturnDecryptedAccessTokenForActiveAccount() {
            // Given
            ExtendedSocialAccount account = createMockAccount("youtube");
            account.setAccessToken("encrypted-token");
            account.setIsActive(true);

            when(accountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(account));
            when(encryptionService.decrypt("encrypted-token"))
                    .thenReturn("actual-token");

            // When
            String result = oauthService.getDecryptedAccessToken(organizationId, accountId);

            // Then
            assertThat(result).isEqualTo("actual-token");
        }

        @Test
        @DisplayName("Should throw exception for inactive account")
        void shouldThrowExceptionForInactiveAccount() {
            // Given
            ExtendedSocialAccount account = createMockAccount("youtube");
            account.setIsActive(false);

            when(accountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(account));

            // When/Then
            assertThatThrownBy(() -> oauthService.getDecryptedAccessToken(organizationId, accountId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("not active");
        }
    }

    // ==================== Helper Methods ====================

    private ExtendedSocialAccount createMockAccount(String platform) {
        return ExtendedSocialAccount.builder()
                .id(accountId)
                .organizationId(organizationId)
                .platform(platform)
                .platformUserId("platform-user-123")
                .accountName("Test Account")
                .accountHandle("@testaccount")
                .isActive(true)
                .isVerified(true)
                .connectedBy(userId)
                .scopes(List.of("read", "write"))
                .build();
    }
}
