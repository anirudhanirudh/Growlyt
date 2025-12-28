package com.growlyt.unit.distribution;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.distribution.config.DistributionProperties;
import com.growlyt.module.distribution.config.TokenEncryptionService;
import com.growlyt.module.distribution.dto.SocialAccountDto;
import com.growlyt.module.distribution.entity.SocialAccount;
import com.growlyt.module.distribution.repository.SocialAccountRepository;
import com.growlyt.module.distribution.service.SocialAccountService;
import com.growlyt.module.system.service.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SocialAccountService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SocialAccountService Tests")
class SocialAccountServiceTest {

    @Mock
    private SocialAccountRepository socialAccountRepository;
    @Mock
    private TokenEncryptionService encryptionService;
    @Mock
    private DistributionProperties properties;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private SocialAccountService socialAccountService;

    private UUID organizationId;
    private UUID accountId;
    private UUID userId;
    private SocialAccount testAccount;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        accountId = UUID.randomUUID();
        userId = UUID.randomUUID();

        testAccount = SocialAccount.builder()
                .id(accountId)
                .organizationId(organizationId)
                .platform("linkedin")
                .accountType("personal")
                .accountId("linkedin_123456")
                .accountName("Test Account")
                .accountHandle("@testaccount")
                .profileImageUrl("https://example.com/image.jpg")
                .accessToken("encrypted_access_token")
                .refreshToken("encrypted_refresh_token")
                .tokenExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS))
                .scopes(List.of("r_liteprofile", "w_member_social"))
                .isActive(true)
                .followerCount(5000)
                .connectedBy(userId)
                .lastSyncAt(Instant.now())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("getAccounts Tests")
    class GetAccountsTests {

        @Test
        @DisplayName("Should return all accounts for organization")
        void shouldReturnAllAccountsForOrganization() {
            SocialAccount twitterAccount = SocialAccount.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .platform("twitter")
                    .accountType("personal")
                    .accountId("twitter_123")
                    .accountName("Twitter Account")
                    .isActive(true)
                    .tokenExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS))
                    .build();

            when(socialAccountRepository.findByOrganizationId(organizationId))
                    .thenReturn(List.of(testAccount, twitterAccount));

            List<SocialAccountDto.Response> result = socialAccountService.getAccounts(organizationId);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getPlatform()).isEqualTo("linkedin");
            assertThat(result.get(1).getPlatform()).isEqualTo("twitter");
        }

        @Test
        @DisplayName("Should return empty list when no accounts exist")
        void shouldReturnEmptyListWhenNoAccountsExist() {
            when(socialAccountRepository.findByOrganizationId(organizationId))
                    .thenReturn(Collections.emptyList());

            List<SocialAccountDto.Response> result = socialAccountService.getAccounts(organizationId);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getActiveAccounts Tests")
    class GetActiveAccountsTests {

        @Test
        @DisplayName("Should return only active accounts")
        void shouldReturnOnlyActiveAccounts() {
            when(socialAccountRepository.findByOrganizationIdAndIsActiveTrue(organizationId))
                    .thenReturn(List.of(testAccount));

            List<SocialAccountDto.Response> result = socialAccountService.getActiveAccounts(organizationId);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getIsActive()).isTrue();
        }
    }

    @Nested
    @DisplayName("getAccountsByPlatform Tests")
    class GetAccountsByPlatformTests {

        @Test
        @DisplayName("Should return accounts for specific platform")
        void shouldReturnAccountsForSpecificPlatform() {
            when(socialAccountRepository.findByOrganizationIdAndPlatformAndIsActiveTrue(organizationId, "linkedin"))
                    .thenReturn(List.of(testAccount));

            List<SocialAccountDto.Response> result = socialAccountService.getAccountsByPlatform(organizationId, "linkedin");

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getPlatform()).isEqualTo("linkedin");
        }
    }

    @Nested
    @DisplayName("getAccount Tests")
    class GetAccountTests {

        @Test
        @DisplayName("Should return account by ID")
        void shouldReturnAccountById() {
            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));

            SocialAccountDto.Response result = socialAccountService.getAccount(organizationId, accountId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(accountId);
            assertThat(result.getPlatform()).isEqualTo("linkedin");
            assertThat(result.getAccountName()).isEqualTo("Test Account");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent account")
        void shouldThrowExceptionForNonExistentAccount() {
            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> socialAccountService.getAccount(organizationId, accountId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Social account not found");
        }
    }

    @Nested
    @DisplayName("getAccountsSummary Tests")
    class GetAccountsSummaryTests {

        @Test
        @DisplayName("Should return accounts summary")
        void shouldReturnAccountsSummary() {
            SocialAccount twitterAccount = SocialAccount.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .platform("twitter")
                    .isActive(true)
                    .tokenExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS))
                    .build();

            SocialAccount inactiveAccount = SocialAccount.builder()
                    .id(UUID.randomUUID())
                    .organizationId(organizationId)
                    .platform("facebook")
                    .isActive(false)
                    .build();

            when(socialAccountRepository.findByOrganizationId(organizationId))
                    .thenReturn(List.of(testAccount, twitterAccount, inactiveAccount));
            when(socialAccountRepository.getTotalFollowers(organizationId))
                    .thenReturn(10000L);

            SocialAccountDto.AccountsSummary result = socialAccountService.getAccountsSummary(organizationId);

            assertThat(result.getTotalAccounts()).isEqualTo(3);
            assertThat(result.getActiveAccounts()).isEqualTo(2);
            assertThat(result.getTotalFollowers()).isEqualTo(10000L);
            assertThat(result.getByPlatform()).containsKey("linkedin");
            assertThat(result.getByPlatform()).containsKey("twitter");
        }
    }

    @Nested
    @DisplayName("initiateOAuth Tests")
    class InitiateOAuthTests {

        @Test
        @DisplayName("Should initiate OAuth flow for valid platform")
        void shouldInitiateOAuthFlowForValidPlatform() {
            DistributionProperties.OAuth oauth = new DistributionProperties.OAuth();
            DistributionProperties.OAuth.Platform linkedinConfig = new DistributionProperties.OAuth.Platform();
            linkedinConfig.setClientId("test_client_id");
            linkedinConfig.setClientSecret("test_secret");
            linkedinConfig.setRedirectUri("https://example.com/callback");
            linkedinConfig.setScopes("r_liteprofile w_member_social");
            oauth.setLinkedin(linkedinConfig);

            when(properties.getOauth()).thenReturn(oauth);

            SocialAccountDto.OAuthInitiateResponse result = socialAccountService.initiateOAuth(organizationId, "linkedin");

            assertThat(result).isNotNull();
            assertThat(result.getAuthorizationUrl()).contains("linkedin.com");
            assertThat(result.getAuthorizationUrl()).contains("client_id=test_client_id");
            assertThat(result.getState()).isNotNull();
        }

        @Test
        @DisplayName("Should throw BusinessException for invalid platform")
        void shouldThrowExceptionForInvalidPlatform() {
            assertThatThrownBy(() -> socialAccountService.initiateOAuth(organizationId, "invalid_platform"))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Invalid platform");
        }
    }

    @Nested
    @DisplayName("disconnectAccount Tests")
    class DisconnectAccountTests {

        @Test
        @DisplayName("Should disconnect account successfully")
        void shouldDisconnectAccountSuccessfully() {
            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));
            when(socialAccountRepository.save(any(SocialAccount.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            socialAccountService.disconnectAccount(organizationId, accountId);

            verify(socialAccountRepository).save(argThat(account -> {
                assertThat(account.getIsActive()).isFalse();
                assertThat(account.getAccessToken()).isNull();
                assertThat(account.getRefreshToken()).isNull();
                return true;
            }));
            verify(auditService).log(eq("SOCIAL_ACCOUNT_DISCONNECTED"), eq("social_accounts"), eq(accountId), any());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent account")
        void shouldThrowExceptionForNonExistentAccount() {
            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> socialAccountService.disconnectAccount(organizationId, accountId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("refreshToken Tests")
    class RefreshTokenTests {

        @Test
        @DisplayName("Should return failure when no refresh token available")
        void shouldReturnFailureWhenNoRefreshTokenAvailable() {
            testAccount.setRefreshToken(null);
            when(socialAccountRepository.findById(accountId))
                    .thenReturn(Optional.of(testAccount));

            SocialAccountDto.TokenRefreshResponse result = socialAccountService.refreshToken(accountId);

            assertThat(result.getSuccess()).isFalse();
            assertThat(result.getErrorMessage()).contains("No refresh token available");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent account")
        void shouldThrowExceptionForNonExistentAccount() {
            when(socialAccountRepository.findById(accountId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> socialAccountService.refreshToken(accountId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getAccountHealth Tests")
    class GetAccountHealthTests {

        @Test
        @DisplayName("Should return healthy status for account with valid token")
        void shouldReturnHealthyStatusForValidToken() {
            testAccount.setTokenExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS));
            when(socialAccountRepository.findByOrganizationIdAndIsActiveTrue(organizationId))
                    .thenReturn(List.of(testAccount));

            List<SocialAccountDto.AccountHealthResponse> result = socialAccountService.getAccountHealth(organizationId);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getStatus()).isEqualTo("healthy");
            assertThat(result.get(0).getDaysUntilExpiry()).isGreaterThan(7);
        }

        @Test
        @DisplayName("Should return expiring_soon status for account expiring within 7 days")
        void shouldReturnExpiringSoonStatus() {
            testAccount.setTokenExpiresAt(Instant.now().plus(3, ChronoUnit.DAYS));
            when(socialAccountRepository.findByOrganizationIdAndIsActiveTrue(organizationId))
                    .thenReturn(List.of(testAccount));

            List<SocialAccountDto.AccountHealthResponse> result = socialAccountService.getAccountHealth(organizationId);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getStatus()).isEqualTo("expiring_soon");
        }

        @Test
        @DisplayName("Should return expired status for expired token")
        void shouldReturnExpiredStatus() {
            testAccount.setTokenExpiresAt(Instant.now().minus(1, ChronoUnit.DAYS));
            when(socialAccountRepository.findByOrganizationIdAndIsActiveTrue(organizationId))
                    .thenReturn(List.of(testAccount));

            List<SocialAccountDto.AccountHealthResponse> result = socialAccountService.getAccountHealth(organizationId);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getStatus()).isEqualTo("expired");
        }
    }

    @Nested
    @DisplayName("getAccessToken Tests")
    class GetAccessTokenTests {

        @Test
        @DisplayName("Should return decrypted access token")
        void shouldReturnDecryptedAccessToken() {
            when(socialAccountRepository.findById(accountId))
                    .thenReturn(Optional.of(testAccount));
            when(encryptionService.decrypt("encrypted_access_token"))
                    .thenReturn("decrypted_access_token");

            String result = socialAccountService.getAccessToken(accountId);

            assertThat(result).isEqualTo("decrypted_access_token");
        }

        @Test
        @DisplayName("Should throw BusinessException for inactive account")
        void shouldThrowExceptionForInactiveAccount() {
            testAccount.setIsActive(false);
            when(socialAccountRepository.findById(accountId))
                    .thenReturn(Optional.of(testAccount));

            assertThatThrownBy(() -> socialAccountService.getAccessToken(accountId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("not active");
        }

        @Test
        @DisplayName("Should throw BusinessException for expired token")
        void shouldThrowExceptionForExpiredToken() {
            testAccount.setTokenExpiresAt(Instant.now().minus(1, ChronoUnit.DAYS));
            when(socialAccountRepository.findById(accountId))
                    .thenReturn(Optional.of(testAccount));

            assertThatThrownBy(() -> socialAccountService.getAccessToken(accountId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("expired");
        }
    }

    @Nested
    @DisplayName("SocialAccount Entity Tests")
    class SocialAccountEntityTests {

        @Test
        @DisplayName("Should correctly identify token needing refresh")
        void shouldIdentifyTokenNeedingRefresh() {
            testAccount.setTokenExpiresAt(Instant.now().plusSeconds(60)); // Expires in 1 minute
            assertThat(testAccount.needsTokenRefresh()).isTrue();

            testAccount.setTokenExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS)); // Expires in 1 day
            assertThat(testAccount.needsTokenRefresh()).isFalse();
        }

        @Test
        @DisplayName("Should correctly identify expired token")
        void shouldIdentifyExpiredToken() {
            testAccount.setTokenExpiresAt(Instant.now().minus(1, ChronoUnit.HOURS));
            assertThat(testAccount.isTokenExpired()).isTrue();

            testAccount.setTokenExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS));
            assertThat(testAccount.isTokenExpired()).isFalse();
        }

        @Test
        @DisplayName("Should handle null token expiry")
        void shouldHandleNullTokenExpiry() {
            testAccount.setTokenExpiresAt(null);
            assertThat(testAccount.needsTokenRefresh()).isFalse();
            assertThat(testAccount.isTokenExpired()).isFalse();
        }
    }
}
