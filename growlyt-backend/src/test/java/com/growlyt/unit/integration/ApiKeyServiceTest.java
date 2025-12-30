package com.growlyt.unit.integration;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.integration.dto.*;
import com.growlyt.module.integration.entity.ApiKey;
import com.growlyt.module.integration.entity.ApiUsage;
import com.growlyt.module.integration.repository.ApiKeyRepository;
import com.growlyt.module.integration.repository.ApiUsageRepository;
import com.growlyt.module.integration.service.ApiKeyService;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.entity.OrganizationRole;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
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
 * Unit tests for ApiKeyService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ApiKeyService Tests")
class ApiKeyServiceTest {

    @Mock
    private ApiKeyRepository apiKeyRepository;
    @Mock
    private ApiUsageRepository apiUsageRepository;
    @Mock
    private OrganizationRepository organizationRepository;
    @Mock
    private OrganizationMemberRepository organizationMemberRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private ApiKeyService apiKeyService;

    private UUID organizationId;
    private UUID userId;
    private UUID apiKeyId;
    private Organization organization;
    private User user;
    private OrganizationMember member;
    private ApiKey testApiKey;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        userId = UUID.randomUUID();
        apiKeyId = UUID.randomUUID();

        organization = Organization.builder()
                .id(organizationId)
                .name("Test Org")
                .build();

        user = User.builder()
                .id(userId)
                .email("test@example.com")
                .build();

        OrganizationRole adminRole = OrganizationRole.builder()
                .name("Admin")
                .permissions(List.of("*"))
                .build();

        member = OrganizationMember.builder()
                .organization(organization)
                .user(user)
                .role(adminRole)
                .build();

        testApiKey = ApiKey.builder()
                .id(apiKeyId)
                .organization(organization)
                .name("Test API Key")
                .keyPrefix("gly_live_")
                .keyHash("$2a$10$hashedvalue")
                .scopes(List.of("read", "write"))
                .rateLimit(1000)
                .isActive(true)
                .usageCount(100L)
                .createdBy(user)
                .createdAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("listApiKeys Tests")
    class ListApiKeysTests {

        @Test
        @DisplayName("Should return paginated API keys for organization")
        void shouldReturnPaginatedApiKeys() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<ApiKey> apiKeyPage = new PageImpl<>(List.of(testApiKey));

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(apiKeyRepository.findByOrganization_IdOrderByCreatedAtDesc(organizationId, pageable))
                    .thenReturn(apiKeyPage);

            Page<ApiKeyResponse> result = apiKeyService.listApiKeys(organizationId, userId, pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getName()).isEqualTo("Test API Key");
        }

        @Test
        @DisplayName("Should throw ForbiddenException when user is not a member")
        void shouldThrowExceptionWhenNotMember() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> apiKeyService.listApiKeys(organizationId, userId, PageRequest.of(0, 10)))
                    .isInstanceOf(ForbiddenException.class)
                    .hasMessageContaining("Not a member");
        }
    }

    @Nested
    @DisplayName("getApiKey Tests")
    class GetApiKeyTests {

        @Test
        @DisplayName("Should return API key by ID")
        void shouldReturnApiKeyById() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(apiKeyRepository.findById(apiKeyId)).thenReturn(Optional.of(testApiKey));

            ApiKeyResponse result = apiKeyService.getApiKey(apiKeyId, organizationId, userId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(apiKeyId);
            assertThat(result.getName()).isEqualTo("Test API Key");
            assertThat(result.getScopes()).containsExactly("read", "write");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent API key")
        void shouldThrowExceptionForNonExistentKey() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(apiKeyRepository.findById(apiKeyId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> apiKeyService.getApiKey(apiKeyId, organizationId, userId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("ApiKey");
        }

        @Test
        @DisplayName("Should throw ForbiddenException when API key belongs to different org")
        void shouldThrowExceptionWhenKeyBelongsToDifferentOrg() {
            Organization otherOrg = Organization.builder().id(UUID.randomUUID()).build();
            testApiKey.setOrganization(otherOrg);

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(apiKeyRepository.findById(apiKeyId)).thenReturn(Optional.of(testApiKey));

            assertThatThrownBy(() -> apiKeyService.getApiKey(apiKeyId, organizationId, userId))
                    .isInstanceOf(ForbiddenException.class)
                    .hasMessageContaining("does not belong");
        }
    }

    @Nested
    @DisplayName("createApiKey Tests")
    class CreateApiKeyTests {

        @Test
        @DisplayName("Should create API key with valid data")
        void shouldCreateApiKeyWithValidData() {
            CreateApiKeyRequest request = new CreateApiKeyRequest();
            request.setName("New API Key");
            request.setScopes(List.of("read"));
            request.setRateLimit(500);
            request.setEnvironment("live");

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(apiKeyRepository.existsByOrganization_IdAndName(organizationId, "New API Key")).thenReturn(false);
            when(apiKeyRepository.countActiveByOrganizationId(organizationId)).thenReturn(0L);
            when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(inv -> {
                ApiKey key = inv.getArgument(0);
                key.setId(UUID.randomUUID());
                return key;
            });

            ApiKeyResponse result = apiKeyService.createApiKey(organizationId, request, userId);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("New API Key");
            assertThat(result.getKey()).isNotNull();
            assertThat(result.getKey()).startsWith("gly_live_");
            assertThat(result.getMessage()).contains("Copy this key");
            verify(auditService).logAsync(eq("ApiKey"), any(), eq("CREATE"), isNull(), any());
        }

        @Test
        @DisplayName("Should throw BusinessException for duplicate name")
        void shouldThrowExceptionForDuplicateName() {
            CreateApiKeyRequest request = new CreateApiKeyRequest();
            request.setName("Existing Key");

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(apiKeyRepository.existsByOrganization_IdAndName(organizationId, "Existing Key")).thenReturn(true);

            assertThatThrownBy(() -> apiKeyService.createApiKey(organizationId, request, userId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("already exists");
        }

        @Test
        @DisplayName("Should throw BusinessException when key limit reached")
        void shouldThrowExceptionWhenKeyLimitReached() {
            CreateApiKeyRequest request = new CreateApiKeyRequest();
            request.setName("New Key");

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(apiKeyRepository.existsByOrganization_IdAndName(organizationId, "New Key")).thenReturn(false);
            when(apiKeyRepository.countActiveByOrganizationId(organizationId)).thenReturn(10L);

            assertThatThrownBy(() -> apiKeyService.createApiKey(organizationId, request, userId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Maximum number");
        }

        @Test
        @DisplayName("Should create test API key with test prefix")
        void shouldCreateTestApiKey() {
            CreateApiKeyRequest request = new CreateApiKeyRequest();
            request.setName("Test Key");
            request.setEnvironment("test");

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(apiKeyRepository.existsByOrganization_IdAndName(organizationId, "Test Key")).thenReturn(false);
            when(apiKeyRepository.countActiveByOrganizationId(organizationId)).thenReturn(0L);
            when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(inv -> {
                ApiKey key = inv.getArgument(0);
                key.setId(UUID.randomUUID());
                return key;
            });

            ApiKeyResponse result = apiKeyService.createApiKey(organizationId, request, userId);

            assertThat(result.getKey()).startsWith("gly_test_");
        }
    }

    @Nested
    @DisplayName("rotateApiKey Tests")
    class RotateApiKeyTests {

        @Test
        @DisplayName("Should rotate API key successfully")
        void shouldRotateApiKeySuccessfully() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(apiKeyRepository.findById(apiKeyId)).thenReturn(Optional.of(testApiKey));
            when(apiKeyRepository.save(any(ApiKey.class))).thenReturn(testApiKey);

            ApiKeyResponse result = apiKeyService.rotateApiKey(apiKeyId, organizationId, userId);

            assertThat(result).isNotNull();
            assertThat(result.getKey()).isNotNull();
            assertThat(result.getKey()).startsWith("gly_live_");
            assertThat(result.getMessage()).contains("rotated");
            verify(auditService).logAsync(eq("ApiKey"), eq(apiKeyId), eq("UPDATE"), isNull(), argThat(map ->
                "rotated".equals(((Map<?,?>)map).get("action"))
            ));
        }
    }

    @Nested
    @DisplayName("revokeApiKey Tests")
    class RevokeApiKeyTests {

        @Test
        @DisplayName("Should revoke API key")
        void shouldRevokeApiKey() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(apiKeyRepository.findById(apiKeyId)).thenReturn(Optional.of(testApiKey));
            when(apiKeyRepository.save(any(ApiKey.class))).thenReturn(testApiKey);

            apiKeyService.revokeApiKey(apiKeyId, organizationId, userId);

            assertThat(testApiKey.getIsActive()).isFalse();
            verify(apiKeyRepository).save(testApiKey);
            verify(auditService).logAsync(eq("ApiKey"), eq(apiKeyId), eq("UPDATE"), isNull(), argThat(map ->
                "revoked".equals(((Map<?,?>)map).get("action"))
            ));
        }
    }

    @Nested
    @DisplayName("deleteApiKey Tests")
    class DeleteApiKeyTests {

        @Test
        @DisplayName("Should delete API key")
        void shouldDeleteApiKey() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(apiKeyRepository.findById(apiKeyId)).thenReturn(Optional.of(testApiKey));

            apiKeyService.deleteApiKey(apiKeyId, organizationId, userId);

            verify(apiKeyRepository).delete(testApiKey);
            verify(auditService).logAsync(eq("ApiKey"), eq(apiKeyId), eq("DELETE"), isNull(), any());
        }
    }

    @Nested
    @DisplayName("getUsageStats Tests")
    class GetUsageStatsTests {

        @Test
        @DisplayName("Should return usage statistics")
        void shouldReturnUsageStatistics() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(apiKeyRepository.findById(apiKeyId)).thenReturn(Optional.of(testApiKey));
            when(apiUsageRepository.countRequestsSince(eq(apiKeyId), any())).thenReturn(1000L);
            when(apiUsageRepository.countErrors(eq(apiKeyId), any())).thenReturn(50L);
            when(apiUsageRepository.getAverageResponseTime(eq(apiKeyId), any())).thenReturn(150.0);
            when(apiUsageRepository.getEndpointUsage(eq(apiKeyId), any())).thenReturn(List.of(
                    new Object[]{"/api/leads", 500L},
                    new Object[]{"/api/content", 300L}
            ));
            when(apiUsageRepository.getDailyUsage(eq(apiKeyId), any())).thenReturn(List.of(
                    new Object[]{"2024-01-01", 100L},
                    new Object[]{"2024-01-02", 150L}
            ));

            ApiKeyUsageResponse result = apiKeyService.getUsageStats(apiKeyId, organizationId, userId, 30);

            assertThat(result).isNotNull();
            assertThat(result.getTotalRequests()).isEqualTo(1000L);
            assertThat(result.getSuccessfulRequests()).isEqualTo(950L);
            assertThat(result.getFailedRequests()).isEqualTo(50L);
            assertThat(result.getAverageResponseTimeMs()).isEqualTo(150.0);
            assertThat(result.getErrorRate()).isEqualTo(5.0);
            assertThat(result.getEndpointUsage()).hasSize(2);
            assertThat(result.getDailyUsage()).hasSize(2);
        }
    }

    @Nested
    @DisplayName("isRateLimited Tests")
    class IsRateLimitedTests {

        @Test
        @DisplayName("Should return true when rate limit exceeded")
        void shouldReturnTrueWhenRateLimitExceeded() {
            when(apiKeyRepository.findById(apiKeyId)).thenReturn(Optional.of(testApiKey));
            when(apiUsageRepository.countRequestsSince(eq(apiKeyId), any())).thenReturn(1500L);

            boolean result = apiKeyService.isRateLimited(apiKeyId);

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return false when under rate limit")
        void shouldReturnFalseWhenUnderRateLimit() {
            when(apiKeyRepository.findById(apiKeyId)).thenReturn(Optional.of(testApiKey));
            when(apiUsageRepository.countRequestsSince(eq(apiKeyId), any())).thenReturn(500L);

            boolean result = apiKeyService.isRateLimited(apiKeyId);

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should return true when API key not found")
        void shouldReturnTrueWhenKeyNotFound() {
            when(apiKeyRepository.findById(apiKeyId)).thenReturn(Optional.empty());

            boolean result = apiKeyService.isRateLimited(apiKeyId);

            assertThat(result).isTrue();
        }
    }

    @Nested
    @DisplayName("recordUsage Tests")
    class RecordUsageTests {

        @Test
        @DisplayName("Should record API usage")
        void shouldRecordApiUsage() {
            when(apiKeyRepository.findById(apiKeyId)).thenReturn(Optional.of(testApiKey));

            apiKeyService.recordUsage(apiKeyId, "/api/leads", "GET", 200, 50, "192.168.1.1", "Mozilla/5.0");

            verify(apiUsageRepository).save(argThat(usage ->
                    usage.getEndpoint().equals("/api/leads") &&
                    usage.getMethod().equals("GET") &&
                    usage.getStatusCode() == 200 &&
                    usage.getResponseTimeMs() == 50
            ));
        }
    }
}
