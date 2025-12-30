package com.growlyt.unit.integration;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.integration.dto.*;
import com.growlyt.module.integration.entity.*;
import com.growlyt.module.integration.repository.IntegrationRepository;
import com.growlyt.module.integration.repository.IntegrationSyncLogRepository;
import com.growlyt.module.integration.service.IntegrationService;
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

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for IntegrationService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("IntegrationService Tests")
class IntegrationServiceTest {

    @Mock
    private IntegrationRepository integrationRepository;
    @Mock
    private IntegrationSyncLogRepository syncLogRepository;
    @Mock
    private OrganizationRepository organizationRepository;
    @Mock
    private OrganizationMemberRepository organizationMemberRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private IntegrationService integrationService;

    private UUID organizationId;
    private UUID userId;
    private UUID integrationId;
    private Organization organization;
    private User user;
    private OrganizationMember member;
    private Integration testIntegration;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        userId = UUID.randomUUID();
        integrationId = UUID.randomUUID();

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

        testIntegration = Integration.builder()
                .id(integrationId)
                .organization(organization)
                .integrationType(IntegrationType.CRM)
                .provider(IntegrationProvider.HUBSPOT)
                .name("HubSpot")
                .status(IntegrationStatus.ACTIVE)
                .syncConfig(new HashMap<>())
                .config(new HashMap<>())
                .metadata(new HashMap<>())
                .connectedBy(user)
                .createdAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("getIntegrationCatalog Tests")
    class GetIntegrationCatalogTests {

        @Test
        @DisplayName("Should return integration catalog with categories")
        void shouldReturnIntegrationCatalog() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(integrationRepository.findByOrganization_Id(organizationId)).thenReturn(List.of(testIntegration));

            IntegrationCatalogResponse result = integrationService.getIntegrationCatalog(organizationId, userId);

            assertThat(result).isNotNull();
            assertThat(result.getCategories()).isNotEmpty();

            // Should have CRM category with HubSpot marked as connected
            boolean hasConnectedHubSpot = result.getCategories().stream()
                    .filter(c -> "crm".equals(c.getKey()))
                    .flatMap(c -> c.getIntegrations().stream())
                    .anyMatch(i -> "hubspot".equals(i.getProvider()) && i.getIsConnected());

            assertThat(hasConnectedHubSpot).isTrue();
        }
    }

    @Nested
    @DisplayName("getConnectedIntegrations Tests")
    class GetConnectedIntegrationsTests {

        @Test
        @DisplayName("Should return list of connected integrations")
        void shouldReturnConnectedIntegrations() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(integrationRepository.findByOrganization_Id(organizationId)).thenReturn(List.of(testIntegration));

            List<IntegrationResponse> result = integrationService.getConnectedIntegrations(organizationId, userId);

            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getProvider()).isEqualTo(IntegrationProvider.HUBSPOT);
            assertThat(result.get(0).getStatus()).isEqualTo(IntegrationStatus.ACTIVE);
        }
    }

    @Nested
    @DisplayName("getIntegration Tests")
    class GetIntegrationTests {

        @Test
        @DisplayName("Should return integration by ID")
        void shouldReturnIntegrationById() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(integrationRepository.findById(integrationId)).thenReturn(Optional.of(testIntegration));

            IntegrationResponse result = integrationService.getIntegration(integrationId, organizationId, userId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(integrationId);
            assertThat(result.getProvider()).isEqualTo(IntegrationProvider.HUBSPOT);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent integration")
        void shouldThrowExceptionForNonExistentIntegration() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(integrationRepository.findById(integrationId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> integrationService.getIntegration(integrationId, organizationId, userId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Integration");
        }
    }

    @Nested
    @DisplayName("connectWithApiKey Tests")
    class ConnectWithApiKeyTests {

        @Test
        @DisplayName("Should connect integration with API key")
        void shouldConnectWithApiKey() {
            ConnectIntegrationRequest request = new ConnectIntegrationRequest();
            request.setProvider("hubspot");
            request.setName("My HubSpot");
            request.setCredentials(Map.of("apiKey", "test-api-key"));

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(integrationRepository.existsByOrganization_IdAndProvider(organizationId, IntegrationProvider.HUBSPOT))
                    .thenReturn(false);
            when(integrationRepository.save(any(Integration.class))).thenAnswer(inv -> {
                Integration i = inv.getArgument(0);
                i.setId(UUID.randomUUID());
                return i;
            });

            IntegrationResponse result = integrationService.connectWithApiKey(
                    IntegrationProvider.HUBSPOT.name(), organizationId, request, userId);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("My HubSpot");
            assertThat(result.getStatus()).isEqualTo(IntegrationStatus.ACTIVE);
            verify(auditService).logAsync(eq("Integration"), any(), eq("CREATE"), isNull(), any());
        }

        @Test
        @DisplayName("Should throw BusinessException for already connected provider")
        void shouldThrowExceptionForDuplicateConnection() {
            ConnectIntegrationRequest request = new ConnectIntegrationRequest();
            request.setProvider("hubspot");
            request.setCredentials(Map.of("apiKey", "test-api-key"));

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(integrationRepository.existsByOrganization_IdAndProvider(organizationId, IntegrationProvider.HUBSPOT))
                    .thenReturn(true);

            assertThatThrownBy(() -> integrationService.connectWithApiKey(
                    IntegrationProvider.HUBSPOT.name(), organizationId, request, userId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("already connected");
        }
    }

    @Nested
    @DisplayName("disconnect Tests")
    class DisconnectTests {

        @Test
        @DisplayName("Should disconnect integration")
        void shouldDisconnectIntegration() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(integrationRepository.findById(integrationId)).thenReturn(Optional.of(testIntegration));

            integrationService.disconnect(integrationId, organizationId, userId);

            verify(integrationRepository).delete(testIntegration);
            verify(auditService).logAsync(eq("Integration"), eq(integrationId), eq("DELETE"), isNull(), any());
        }
    }

    @Nested
    @DisplayName("updateConfig Tests")
    class UpdateConfigTests {

        @Test
        @DisplayName("Should update integration configuration")
        void shouldUpdateIntegrationConfig() {
            UpdateIntegrationConfigRequest request = new UpdateIntegrationConfigRequest();
            request.setSyncConfig(Map.of("syncLeads", true, "syncCompanies", false));

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(integrationRepository.findById(integrationId)).thenReturn(Optional.of(testIntegration));
            when(integrationRepository.save(any(Integration.class))).thenReturn(testIntegration);

            IntegrationResponse result = integrationService.updateConfig(integrationId, organizationId, request, userId);

            assertThat(result).isNotNull();
            verify(integrationRepository).save(any(Integration.class));
        }
    }

    @Nested
    @DisplayName("triggerSync Tests")
    class TriggerSyncTests {

        @Test
        @DisplayName("Should trigger full sync")
        void shouldTriggerFullSync() {
            TriggerSyncRequest request = new TriggerSyncRequest();
            request.setSyncType(SyncType.FULL);

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(integrationRepository.findById(integrationId)).thenReturn(Optional.of(testIntegration));
            when(syncLogRepository.save(any(IntegrationSyncLog.class))).thenAnswer(inv -> {
                IntegrationSyncLog log = inv.getArgument(0);
                log.setId(UUID.randomUUID());
                return log;
            });

            SyncStatusResponse result = integrationService.triggerSync(integrationId, organizationId, request, userId);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(SyncStatus.STARTED);
            assertThat(result.getSyncType()).isEqualTo(SyncType.FULL);
            verify(syncLogRepository).save(any(IntegrationSyncLog.class));
        }

        @Test
        @DisplayName("Should throw BusinessException for inactive integration")
        void shouldThrowExceptionForInactiveIntegration() {
            testIntegration.setStatus(IntegrationStatus.DISCONNECTED);
            TriggerSyncRequest request = new TriggerSyncRequest();

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(integrationRepository.findById(integrationId)).thenReturn(Optional.of(testIntegration));

            assertThatThrownBy(() -> integrationService.triggerSync(integrationId, organizationId, request, userId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("not active");
        }
    }

    @Nested
    @DisplayName("getSyncStatus Tests")
    class GetSyncStatusTests {

        @Test
        @DisplayName("Should return current sync status")
        void shouldReturnSyncStatus() {
            IntegrationSyncLog lastSync = IntegrationSyncLog.builder()
                    .id(UUID.randomUUID())
                    .integration(testIntegration)
                    .status(SyncStatus.COMPLETED)
                    .syncType(SyncType.INCREMENTAL)
                    .direction(SyncDirection.BIDIRECTIONAL)
                    .recordsProcessed(100)
                    .recordsCreated(50)
                    .recordsUpdated(30)
                    .recordsFailed(0)
                    .startedAt(Instant.now().minusSeconds(60))
                    .completedAt(Instant.now())
                    .build();

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(integrationRepository.findById(integrationId)).thenReturn(Optional.of(testIntegration));
            when(syncLogRepository.findLatestByIntegrationId(integrationId)).thenReturn(Optional.of(lastSync));

            SyncStatusResponse result = integrationService.getSyncStatus(integrationId, organizationId, userId);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(SyncStatus.COMPLETED);
            assertThat(result.getRecordsProcessed()).isEqualTo(100);
            assertThat(result.getRecordsCreated()).isEqualTo(50);
        }

        @Test
        @DisplayName("Should return never_synced status when no sync history")
        void shouldReturnNeverSyncedStatus() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(integrationRepository.findById(integrationId)).thenReturn(Optional.of(testIntegration));
            when(syncLogRepository.findLatestByIntegrationId(integrationId)).thenReturn(Optional.empty());

            SyncStatusResponse result = integrationService.getSyncStatus(integrationId, organizationId, userId);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(SyncStatus.NEVER_SYNCED);
            assertThat(result.getMessage()).contains("never been synced");
        }
    }
}
