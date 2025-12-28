package com.growlyt.unit.distribution;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.distribution.dto.NewsletterDto;
import com.growlyt.module.distribution.entity.EmailIntegration;
import com.growlyt.module.distribution.entity.Newsletter;
import com.growlyt.module.distribution.entity.NewsletterSend;
import com.growlyt.module.distribution.repository.EmailIntegrationRepository;
import com.growlyt.module.distribution.repository.NewsletterRepository;
import com.growlyt.module.distribution.repository.NewsletterSendRepository;
import com.growlyt.module.distribution.service.EmailIntegrationService;
import com.growlyt.module.distribution.service.NewsletterService;
import com.growlyt.module.system.service.AuditService;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for NewsletterService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("NewsletterService Tests")
class NewsletterServiceTest {

    @Mock
    private NewsletterRepository newsletterRepository;
    @Mock
    private NewsletterSendRepository sendRepository;
    @Mock
    private EmailIntegrationRepository integrationRepository;
    @Mock
    private EmailIntegrationService integrationService;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private NewsletterService newsletterService;

    private UUID organizationId;
    private UUID newsletterId;
    private UUID integrationId;
    private UUID userId;
    private Newsletter testNewsletter;
    private EmailIntegration testIntegration;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        newsletterId = UUID.randomUUID();
        integrationId = UUID.randomUUID();
        userId = UUID.randomUUID();

        testIntegration = EmailIntegration.builder()
                .id(integrationId)
                .organizationId(organizationId)
                .platform("mailchimp")
                .isActive(true)
                .build();

        List<Map<String, Object>> contentJson = new ArrayList<>();
        contentJson.add(Map.of(
                "id", UUID.randomUUID().toString(),
                "type", "heading",
                "content", "Welcome to our Newsletter"
        ));
        contentJson.add(Map.of(
                "id", UUID.randomUUID().toString(),
                "type", "text",
                "content", "This is our weekly newsletter content."
        ));

        testNewsletter = Newsletter.builder()
                .id(newsletterId)
                .organizationId(organizationId)
                .emailIntegrationId(integrationId)
                .name("Weekly Newsletter")
                .subject("Your Weekly Update")
                .previewText("Check out what's new this week")
                .fromName("Company Name")
                .fromEmail("newsletter@company.com")
                .replyTo("reply@company.com")
                .recipientListId("list_123")
                .contentJson(contentJson)
                .contentHtml("<html><body>Newsletter content</body></html>")
                .includedArticles(new ArrayList<>())
                .status("draft")
                .createdBy(userId)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("getNewsletters Tests")
    class GetNewslettersTests {

        @Test
        @DisplayName("Should return paginated newsletters")
        void shouldReturnPaginatedNewsletters() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Newsletter> page = new PageImpl<>(List.of(testNewsletter));

            when(newsletterRepository.findByOrganizationId(organizationId, pageable))
                    .thenReturn(page);
            when(newsletterRepository.findByOrganizationIdAndStatus(eq(organizationId), anyString(), any()))
                    .thenReturn(Page.empty());
            when(integrationRepository.findById(integrationId))
                    .thenReturn(Optional.of(testIntegration));

            NewsletterDto.ListResponse result = newsletterService.getNewsletters(organizationId, null, pageable);

            assertThat(result).isNotNull();
            assertThat(result.getItems()).hasSize(1);
            assertThat(result.getItems().get(0).getName()).isEqualTo("Weekly Newsletter");
        }

        @Test
        @DisplayName("Should filter newsletters by status")
        void shouldFilterNewslettersByStatus() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Newsletter> page = new PageImpl<>(List.of(testNewsletter));

            when(newsletterRepository.findByOrganizationIdAndStatus(organizationId, "draft", pageable))
                    .thenReturn(page);
            when(newsletterRepository.findByOrganizationIdAndStatus(eq(organizationId), anyString(), any()))
                    .thenReturn(Page.empty());
            when(integrationRepository.findById(integrationId))
                    .thenReturn(Optional.of(testIntegration));

            NewsletterDto.ListResponse result = newsletterService.getNewsletters(organizationId, "draft", pageable);

            assertThat(result.getItems()).hasSize(1);
            verify(newsletterRepository).findByOrganizationIdAndStatus(organizationId, "draft", pageable);
        }
    }

    @Nested
    @DisplayName("getNewsletter Tests")
    class GetNewsletterTests {

        @Test
        @DisplayName("Should return newsletter by ID")
        void shouldReturnNewsletterById() {
            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));
            when(integrationRepository.findById(integrationId))
                    .thenReturn(Optional.of(testIntegration));

            NewsletterDto.Response result = newsletterService.getNewsletter(organizationId, newsletterId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(newsletterId);
            assertThat(result.getName()).isEqualTo("Weekly Newsletter");
            assertThat(result.getContentBlocks()).hasSize(2);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent newsletter")
        void shouldThrowExceptionForNonExistentNewsletter() {
            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> newsletterService.getNewsletter(organizationId, newsletterId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Newsletter not found");
        }
    }

    @Nested
    @DisplayName("createNewsletter Tests")
    class CreateNewsletterTests {

        @Test
        @DisplayName("Should create newsletter successfully")
        void shouldCreateNewsletterSuccessfully() {
            NewsletterDto.CreateRequest request = NewsletterDto.CreateRequest.builder()
                    .emailIntegrationId(integrationId)
                    .name("New Newsletter")
                    .subject("New Subject")
                    .fromName("Sender")
                    .fromEmail("sender@example.com")
                    .recipientListId("list_abc")
                    .contentBlocks(List.of(
                            NewsletterDto.ContentBlock.builder()
                                    .type("heading")
                                    .content("Hello World")
                                    .build()
                    ))
                    .build();

            when(integrationRepository.findByOrganizationIdAndId(organizationId, integrationId))
                    .thenReturn(Optional.of(testIntegration));
            when(newsletterRepository.save(any(Newsletter.class)))
                    .thenAnswer(inv -> {
                        Newsletter n = inv.getArgument(0);
                        n.setId(UUID.randomUUID());
                        return n;
                    });
            when(integrationRepository.findById(integrationId))
                    .thenReturn(Optional.of(testIntegration));

            NewsletterDto.Response result = newsletterService.createNewsletter(organizationId, request, userId);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("New Newsletter");
            assertThat(result.getStatus()).isEqualTo("draft");
            verify(auditService).log(eq("NEWSLETTER_CREATED"), eq("newsletters"), any(), any());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent integration")
        void shouldThrowExceptionForNonExistentIntegration() {
            NewsletterDto.CreateRequest request = NewsletterDto.CreateRequest.builder()
                    .emailIntegrationId(integrationId)
                    .name("New Newsletter")
                    .subject("Subject")
                    .build();

            when(integrationRepository.findByOrganizationIdAndId(organizationId, integrationId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> newsletterService.createNewsletter(organizationId, request, userId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Email integration not found");
        }
    }

    @Nested
    @DisplayName("updateNewsletter Tests")
    class UpdateNewsletterTests {

        @Test
        @DisplayName("Should update newsletter successfully")
        void shouldUpdateNewsletterSuccessfully() {
            NewsletterDto.UpdateRequest request = NewsletterDto.UpdateRequest.builder()
                    .name("Updated Newsletter")
                    .subject("Updated Subject")
                    .build();

            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));
            when(newsletterRepository.save(any(Newsletter.class)))
                    .thenAnswer(inv -> inv.getArgument(0));
            when(integrationRepository.findById(integrationId))
                    .thenReturn(Optional.of(testIntegration));

            NewsletterDto.Response result = newsletterService.updateNewsletter(organizationId, newsletterId, request);

            assertThat(result.getName()).isEqualTo("Updated Newsletter");
            assertThat(result.getSubject()).isEqualTo("Updated Subject");
        }

        @Test
        @DisplayName("Should throw BusinessException when updating sent newsletter")
        void shouldThrowExceptionWhenUpdatingSentNewsletter() {
            testNewsletter.setStatus("sent");
            NewsletterDto.UpdateRequest request = NewsletterDto.UpdateRequest.builder()
                    .name("Updated")
                    .build();

            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));

            assertThatThrownBy(() -> newsletterService.updateNewsletter(organizationId, newsletterId, request))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Cannot update a sent newsletter");
        }
    }

    @Nested
    @DisplayName("deleteNewsletter Tests")
    class DeleteNewsletterTests {

        @Test
        @DisplayName("Should delete draft newsletter")
        void shouldDeleteDraftNewsletter() {
            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));

            newsletterService.deleteNewsletter(organizationId, newsletterId);

            verify(newsletterRepository).delete(testNewsletter);
        }

        @Test
        @DisplayName("Should throw BusinessException when deleting sending newsletter")
        void shouldThrowExceptionWhenDeletingSendingNewsletter() {
            testNewsletter.setStatus("sending");

            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));

            assertThatThrownBy(() -> newsletterService.deleteNewsletter(organizationId, newsletterId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Cannot delete a newsletter that is sending");
        }
    }

    @Nested
    @DisplayName("scheduleNewsletter Tests")
    class ScheduleNewsletterTests {

        @Test
        @DisplayName("Should schedule newsletter successfully")
        void shouldScheduleNewsletterSuccessfully() {
            Instant scheduledTime = Instant.now().plus(1, ChronoUnit.DAYS);
            NewsletterDto.ScheduleRequest request = NewsletterDto.ScheduleRequest.builder()
                    .scheduledAt(scheduledTime)
                    .build();

            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));
            when(newsletterRepository.save(any(Newsletter.class)))
                    .thenAnswer(inv -> inv.getArgument(0));
            when(integrationRepository.findById(integrationId))
                    .thenReturn(Optional.of(testIntegration));

            NewsletterDto.Response result = newsletterService.scheduleNewsletter(organizationId, newsletterId, request);

            assertThat(result.getStatus()).isEqualTo("scheduled");
            assertThat(result.getScheduledAt()).isEqualTo(scheduledTime);
            verify(auditService).log(eq("NEWSLETTER_SCHEDULED"), eq("newsletters"), eq(newsletterId), any());
        }

        @Test
        @DisplayName("Should throw ValidationException for past scheduled time")
        void shouldThrowExceptionForPastScheduledTime() {
            NewsletterDto.ScheduleRequest request = NewsletterDto.ScheduleRequest.builder()
                    .scheduledAt(Instant.now().minus(1, ChronoUnit.HOURS))
                    .build();

            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));

            assertThatThrownBy(() -> newsletterService.scheduleNewsletter(organizationId, newsletterId, request))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("Scheduled time must be in the future");
        }

        @Test
        @DisplayName("Should throw BusinessException for already sent newsletter")
        void shouldThrowExceptionForAlreadySentNewsletter() {
            testNewsletter.setStatus("sent");
            NewsletterDto.ScheduleRequest request = NewsletterDto.ScheduleRequest.builder()
                    .scheduledAt(Instant.now().plus(1, ChronoUnit.DAYS))
                    .build();

            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));

            assertThatThrownBy(() -> newsletterService.scheduleNewsletter(organizationId, newsletterId, request))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("already been sent");
        }
    }

    @Nested
    @DisplayName("unscheduleNewsletter Tests")
    class UnscheduleNewsletterTests {

        @Test
        @DisplayName("Should unschedule newsletter successfully")
        void shouldUnscheduleNewsletterSuccessfully() {
            testNewsletter.setStatus("scheduled");
            testNewsletter.setScheduledAt(Instant.now().plus(1, ChronoUnit.DAYS));

            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));
            when(newsletterRepository.save(any(Newsletter.class)))
                    .thenAnswer(inv -> inv.getArgument(0));
            when(integrationRepository.findById(integrationId))
                    .thenReturn(Optional.of(testIntegration));

            NewsletterDto.Response result = newsletterService.unscheduleNewsletter(organizationId, newsletterId);

            assertThat(result.getStatus()).isEqualTo("draft");
            assertThat(result.getScheduledAt()).isNull();
        }

        @Test
        @DisplayName("Should throw BusinessException when newsletter is not scheduled")
        void shouldThrowExceptionWhenNotScheduled() {
            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));

            assertThatThrownBy(() -> newsletterService.unscheduleNewsletter(organizationId, newsletterId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("not scheduled");
        }
    }

    @Nested
    @DisplayName("sendNow Tests")
    class SendNowTests {

        @Test
        @DisplayName("Should throw BusinessException when already sent")
        void shouldThrowExceptionWhenAlreadySent() {
            testNewsletter.setStatus("sent");

            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));

            assertThatThrownBy(() -> newsletterService.sendNow(organizationId, newsletterId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("already sent or sending");
        }

        @Test
        @DisplayName("Should throw ValidationException when subject is missing")
        void shouldThrowExceptionWhenSubjectMissing() {
            testNewsletter.setSubject(null);

            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));

            assertThatThrownBy(() -> newsletterService.sendNow(organizationId, newsletterId))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("Subject is required");
        }
    }

    @Nested
    @DisplayName("sendTest Tests")
    class SendTestTests {

        @Test
        @DisplayName("Should send test email successfully")
        void shouldSendTestEmailSuccessfully() {
            NewsletterDto.SendTestRequest request = NewsletterDto.SendTestRequest.builder()
                    .recipients(List.of("test@example.com"))
                    .build();

            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));
            when(newsletterRepository.save(any(Newsletter.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            newsletterService.sendTest(organizationId, newsletterId, request);

            verify(newsletterRepository).save(argThat(n -> {
                assertThat(n.getTestSentAt()).isNotNull();
                assertThat(n.getTestRecipients()).contains("test@example.com");
                return true;
            }));
        }

        @Test
        @DisplayName("Should throw ValidationException for empty recipients")
        void shouldThrowExceptionForEmptyRecipients() {
            NewsletterDto.SendTestRequest request = NewsletterDto.SendTestRequest.builder()
                    .recipients(List.of())
                    .build();

            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));

            assertThatThrownBy(() -> newsletterService.sendTest(organizationId, newsletterId, request))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("At least one test recipient is required");
        }

        @Test
        @DisplayName("Should throw ValidationException for invalid email")
        void shouldThrowExceptionForInvalidEmail() {
            NewsletterDto.SendTestRequest request = NewsletterDto.SendTestRequest.builder()
                    .recipients(List.of("invalid-email"))
                    .build();

            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));

            assertThatThrownBy(() -> newsletterService.sendTest(organizationId, newsletterId, request))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("Invalid email address");
        }
    }

    @Nested
    @DisplayName("duplicateNewsletter Tests")
    class DuplicateNewsletterTests {

        @Test
        @DisplayName("Should duplicate newsletter successfully")
        void shouldDuplicateNewsletterSuccessfully() {
            when(newsletterRepository.findByOrganizationIdAndId(organizationId, newsletterId))
                    .thenReturn(Optional.of(testNewsletter));
            when(newsletterRepository.save(any(Newsletter.class)))
                    .thenAnswer(inv -> {
                        Newsletter n = inv.getArgument(0);
                        n.setId(UUID.randomUUID());
                        return n;
                    });
            when(integrationRepository.findById(integrationId))
                    .thenReturn(Optional.of(testIntegration));

            NewsletterDto.Response result = newsletterService.duplicateNewsletter(organizationId, newsletterId, userId);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Weekly Newsletter (Copy)");
            assertThat(result.getStatus()).isEqualTo("draft");
        }
    }

    @Nested
    @DisplayName("getAvailableArticles Tests")
    class GetAvailableArticlesTests {

        @Test
        @DisplayName("Should return available articles")
        void shouldReturnAvailableArticles() {
            List<NewsletterDto.ArticleOption> result = newsletterService.getAvailableArticles(organizationId);

            assertThat(result).isNotEmpty();
            assertThat(result).allMatch(a -> a.getId() != null && a.getTitle() != null);
        }
    }

    @Nested
    @DisplayName("Newsletter Entity Tests")
    class NewsletterEntityTests {

        @Test
        @DisplayName("Should correctly check if newsletter has content")
        void shouldCheckIfHasContent() {
            assertThat(testNewsletter.hasContent()).isTrue();

            testNewsletter.setContentJson(new ArrayList<>());
            testNewsletter.setContentHtml("");
            assertThat(testNewsletter.hasContent()).isFalse();
        }

        @Test
        @DisplayName("Should handle status transitions")
        void shouldHandleStatusTransitions() {
            testNewsletter.markSending();
            assertThat(testNewsletter.getStatus()).isEqualTo("sending");

            testNewsletter.markSent(100);
            assertThat(testNewsletter.getStatus()).isEqualTo("sent");
            assertThat(testNewsletter.getSentAt()).isNotNull();
            assertThat(testNewsletter.getRecipientCount()).isEqualTo(100);
        }

        @Test
        @DisplayName("Should handle failed marking")
        void shouldHandleFailedMarking() {
            testNewsletter.markFailed();
            assertThat(testNewsletter.getStatus()).isEqualTo("failed");
        }
    }
}
