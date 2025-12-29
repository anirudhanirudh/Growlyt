package com.growlyt.unit.integration;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.integration.dto.*;
import com.growlyt.module.integration.entity.Webhook;
import com.growlyt.module.integration.entity.WebhookDelivery;
import com.growlyt.module.integration.entity.WebhookStatus;
import com.growlyt.module.integration.repository.WebhookDeliveryRepository;
import com.growlyt.module.integration.repository.WebhookRepository;
import com.growlyt.module.integration.service.WebhookService;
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
 * Unit tests for WebhookService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WebhookService Tests")
class WebhookServiceTest {

    @Mock
    private WebhookRepository webhookRepository;
    @Mock
    private WebhookDeliveryRepository deliveryRepository;
    @Mock
    private OrganizationRepository organizationRepository;
    @Mock
    private OrganizationMemberRepository organizationMemberRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private WebhookService webhookService;

    private UUID organizationId;
    private UUID userId;
    private UUID webhookId;
    private Organization organization;
    private User user;
    private OrganizationMember member;
    private Webhook testWebhook;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        userId = UUID.randomUUID();
        webhookId = UUID.randomUUID();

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

        testWebhook = Webhook.builder()
                .id(webhookId)
                .organization(organization)
                .name("Test Webhook")
                .url("https://example.com/webhook")
                .secretHash("hashedsecret")
                .events(List.of("lead.created", "lead.updated"))
                .headers(new HashMap<>())
                .isActive(true)
                .retryCount(3)
                .timeoutSeconds(30)
                .consecutiveFailures(0)
                .createdBy(user)
                .createdAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("listWebhooks Tests")
    class ListWebhooksTests {

        @Test
        @DisplayName("Should return paginated webhooks for organization")
        void shouldReturnPaginatedWebhooks() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Webhook> webhookPage = new PageImpl<>(List.of(testWebhook));

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(webhookRepository.findByOrganization_IdOrderByCreatedAtDesc(organizationId, pageable))
                    .thenReturn(webhookPage);

            Page<WebhookResponse> result = webhookService.listWebhooks(organizationId, userId, pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getName()).isEqualTo("Test Webhook");
        }
    }

    @Nested
    @DisplayName("getWebhook Tests")
    class GetWebhookTests {

        @Test
        @DisplayName("Should return webhook by ID")
        void shouldReturnWebhookById() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(webhookRepository.findById(webhookId)).thenReturn(Optional.of(testWebhook));

            WebhookResponse result = webhookService.getWebhook(webhookId, organizationId, userId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(webhookId);
            assertThat(result.getName()).isEqualTo("Test Webhook");
            assertThat(result.getEvents()).containsExactly("lead.created", "lead.updated");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent webhook")
        void shouldThrowExceptionForNonExistentWebhook() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(webhookRepository.findById(webhookId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> webhookService.getWebhook(webhookId, organizationId, userId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Webhook");
        }
    }

    @Nested
    @DisplayName("createWebhook Tests")
    class CreateWebhookTests {

        @Test
        @DisplayName("Should create webhook with valid data")
        void shouldCreateWebhookWithValidData() {
            CreateWebhookRequest request = new CreateWebhookRequest();
            request.setName("New Webhook");
            request.setUrl("https://example.com/hook");
            request.setEvents(List.of("lead.created"));
            request.setRetryCount(3);
            request.setTimeoutSeconds(30);

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(webhookRepository.existsByOrganization_IdAndName(organizationId, "New Webhook")).thenReturn(false);
            when(webhookRepository.countByOrganization_Id(organizationId)).thenReturn(0L);
            when(webhookRepository.save(any(Webhook.class))).thenAnswer(inv -> {
                Webhook webhook = inv.getArgument(0);
                webhook.setId(UUID.randomUUID());
                return webhook;
            });

            WebhookResponse result = webhookService.createWebhook(organizationId, request, userId);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("New Webhook");
            assertThat(result.getSecret()).isNotNull(); // Should return secret on creation
            verify(auditService).logAsync(eq("Webhook"), any(), eq("CREATE"), isNull(), any());
        }

        @Test
        @DisplayName("Should throw BusinessException for duplicate name")
        void shouldThrowExceptionForDuplicateName() {
            CreateWebhookRequest request = new CreateWebhookRequest();
            request.setName("Existing Webhook");
            request.setUrl("https://example.com/hook");
            request.setEvents(List.of("lead.created"));

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(webhookRepository.existsByOrganization_IdAndName(organizationId, "Existing Webhook")).thenReturn(true);

            assertThatThrownBy(() -> webhookService.createWebhook(organizationId, request, userId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("already exists");
        }

        @Test
        @DisplayName("Should throw BusinessException when webhook limit reached")
        void shouldThrowExceptionWhenLimitReached() {
            CreateWebhookRequest request = new CreateWebhookRequest();
            request.setName("New Webhook");
            request.setUrl("https://example.com/hook");
            request.setEvents(List.of("lead.created"));

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(webhookRepository.existsByOrganization_IdAndName(organizationId, "New Webhook")).thenReturn(false);
            when(webhookRepository.countByOrganization_Id(organizationId)).thenReturn(50L);

            assertThatThrownBy(() -> webhookService.createWebhook(organizationId, request, userId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Maximum number");
        }
    }

    @Nested
    @DisplayName("updateWebhook Tests")
    class UpdateWebhookTests {

        @Test
        @DisplayName("Should update webhook successfully")
        void shouldUpdateWebhookSuccessfully() {
            UpdateWebhookRequest request = new UpdateWebhookRequest();
            request.setName("Updated Webhook");
            request.setUrl("https://example.com/updated");

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(webhookRepository.findById(webhookId)).thenReturn(Optional.of(testWebhook));
            when(webhookRepository.save(any(Webhook.class))).thenReturn(testWebhook);

            WebhookResponse result = webhookService.updateWebhook(webhookId, organizationId, request, userId);

            assertThat(result).isNotNull();
            verify(webhookRepository).save(any(Webhook.class));
        }

        @Test
        @DisplayName("Should toggle webhook active status")
        void shouldToggleWebhookActiveStatus() {
            UpdateWebhookRequest request = new UpdateWebhookRequest();
            request.setIsActive(false);

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(webhookRepository.findById(webhookId)).thenReturn(Optional.of(testWebhook));
            when(webhookRepository.save(any(Webhook.class))).thenReturn(testWebhook);

            webhookService.updateWebhook(webhookId, organizationId, request, userId);

            assertThat(testWebhook.getIsActive()).isFalse();
        }
    }

    @Nested
    @DisplayName("deleteWebhook Tests")
    class DeleteWebhookTests {

        @Test
        @DisplayName("Should delete webhook")
        void shouldDeleteWebhook() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(webhookRepository.findById(webhookId)).thenReturn(Optional.of(testWebhook));

            webhookService.deleteWebhook(webhookId, organizationId, userId);

            verify(webhookRepository).delete(testWebhook);
            verify(auditService).logAsync(eq("Webhook"), eq(webhookId), eq("DELETE"), isNull(), any());
        }
    }

    @Nested
    @DisplayName("getDeliveryLogs Tests")
    class GetDeliveryLogsTests {

        @Test
        @DisplayName("Should return delivery logs for webhook")
        void shouldReturnDeliveryLogs() {
            Pageable pageable = PageRequest.of(0, 10);
            WebhookDelivery delivery = WebhookDelivery.builder()
                    .id(UUID.randomUUID())
                    .webhook(testWebhook)
                    .eventType("lead.created")
                    .eventId(UUID.randomUUID().toString())
                    .status(WebhookStatus.SUCCESS)
                    .attemptNumber(1)
                    .responseStatusCode(200)
                    .responseTimeMs(150)
                    .deliveredAt(Instant.now())
                    .createdAt(Instant.now())
                    .build();

            Page<WebhookDelivery> deliveryPage = new PageImpl<>(List.of(delivery));

            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(webhookRepository.findById(webhookId)).thenReturn(Optional.of(testWebhook));
            when(deliveryRepository.findByWebhook_IdOrderByCreatedAtDesc(webhookId, pageable))
                    .thenReturn(deliveryPage);

            Page<WebhookDeliveryResponse> result = webhookService.getDeliveryLogs(webhookId, organizationId, userId, pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getEventType()).isEqualTo("lead.created");
            assertThat(result.getContent().get(0).getStatus()).isEqualTo(WebhookStatus.SUCCESS);
        }
    }

    @Nested
    @DisplayName("sendTestEvent Tests")
    class SendTestEventTests {

        @Test
        @DisplayName("Should create test delivery record")
        void shouldCreateTestDeliveryRecord() {
            when(organizationRepository.findById(organizationId)).thenReturn(Optional.of(organization));
            when(organizationMemberRepository.findByOrganization_IdAndUser_Id(organizationId, userId))
                    .thenReturn(Optional.of(member));
            when(webhookRepository.findById(webhookId)).thenReturn(Optional.of(testWebhook));
            when(deliveryRepository.save(any(WebhookDelivery.class))).thenAnswer(inv -> {
                WebhookDelivery d = inv.getArgument(0);
                d.setId(UUID.randomUUID());
                return d;
            });

            WebhookDeliveryResponse result = webhookService.sendTestEvent(webhookId, organizationId, userId);

            assertThat(result).isNotNull();
            assertThat(result.getEventType()).isEqualTo("webhook.test");
            verify(deliveryRepository).save(any(WebhookDelivery.class));
        }
    }

    @Nested
    @DisplayName("getEventTypes Tests")
    class GetEventTypesTests {

        @Test
        @DisplayName("Should return all available event types")
        void shouldReturnAllEventTypes() {
            WebhookEventTypes result = webhookService.getEventTypes();

            assertThat(result).isNotNull();
            assertThat(result.getCategories()).isNotEmpty();

            // Should have lead, content, and other categories
            List<String> categoryKeys = result.getCategories().stream()
                    .map(WebhookEventTypes.EventCategory::getKey)
                    .toList();

            assertThat(categoryKeys).contains("leads");
        }
    }
}
