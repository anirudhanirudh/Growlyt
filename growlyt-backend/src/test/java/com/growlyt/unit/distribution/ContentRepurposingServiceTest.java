package com.growlyt.unit.distribution;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.distribution.config.DistributionProperties;
import com.growlyt.module.distribution.dto.RepurposedContentDto;
import com.growlyt.module.distribution.entity.RepurposedContent;
import com.growlyt.module.distribution.entity.SocialAccount;
import com.growlyt.module.distribution.entity.SocialPost;
import com.growlyt.module.distribution.repository.RepurposedContentRepository;
import com.growlyt.module.distribution.repository.SocialAccountRepository;
import com.growlyt.module.distribution.repository.SocialPostRepository;
import com.growlyt.module.distribution.service.ContentRepurposingService;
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

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ContentRepurposingService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ContentRepurposingService Tests")
class ContentRepurposingServiceTest {

    @Mock
    private RepurposedContentRepository repurposedContentRepository;
    @Mock
    private SocialAccountRepository socialAccountRepository;
    @Mock
    private SocialPostRepository socialPostRepository;
    @Mock
    private DistributionProperties properties;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private ContentRepurposingService contentRepurposingService;

    private UUID organizationId;
    private UUID articleId;
    private UUID suggestionId;
    private UUID accountId;
    private RepurposedContent testContent;
    private SocialAccount testAccount;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        articleId = UUID.randomUUID();
        suggestionId = UUID.randomUUID();
        accountId = UUID.randomUUID();

        testContent = RepurposedContent.builder()
                .id(suggestionId)
                .organizationId(organizationId)
                .sourceArticleId(articleId)
                .contentType("linkedin_post")
                .platform("linkedin")
                .title("Generated LinkedIn Post")
                .content("Professional content for LinkedIn about our latest insights")
                .threadParts(new ArrayList<>())
                .hashtagSuggestions(List.of("#ContentMarketing", "#DigitalMarketing"))
                .mediaSuggestions(new ArrayList<>())
                .status("suggested")
                .generatedAt(Instant.now())
                .build();

        testAccount = SocialAccount.builder()
                .id(accountId)
                .organizationId(organizationId)
                .platform("linkedin")
                .accountType("personal")
                .accountName("Test Account")
                .isActive(true)
                .tokenExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS))
                .build();
    }

    @Nested
    @DisplayName("getSuggestions Tests")
    class GetSuggestionsTests {

        @Test
        @DisplayName("Should return all suggestions for organization")
        void shouldReturnAllSuggestionsForOrganization() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<RepurposedContent> page = new PageImpl<>(List.of(testContent));

            when(repurposedContentRepository.findByOrganizationId(organizationId, pageable))
                    .thenReturn(page);

            List<RepurposedContentDto.Response> result = contentRepurposingService.getSuggestions(organizationId, null, pageable);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getContentType()).isEqualTo("linkedin_post");
        }

        @Test
        @DisplayName("Should filter suggestions by status")
        void shouldFilterSuggestionsByStatus() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<RepurposedContent> page = new PageImpl<>(List.of(testContent));

            when(repurposedContentRepository.findByOrganizationIdAndStatus(organizationId, "suggested", pageable))
                    .thenReturn(page);

            List<RepurposedContentDto.Response> result = contentRepurposingService.getSuggestions(organizationId, "suggested", pageable);

            assertThat(result).hasSize(1);
            verify(repurposedContentRepository).findByOrganizationIdAndStatus(organizationId, "suggested", pageable);
        }
    }

    @Nested
    @DisplayName("getArticleSuggestions Tests")
    class GetArticleSuggestionsTests {

        @Test
        @DisplayName("Should return suggestions for specific article")
        void shouldReturnSuggestionsForArticle() {
            when(repurposedContentRepository.findBySourceArticleId(articleId))
                    .thenReturn(List.of(testContent));

            List<RepurposedContentDto.Response> result = contentRepurposingService.getArticleSuggestions(organizationId, articleId);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getSourceArticleId()).isEqualTo(articleId);
        }

        @Test
        @DisplayName("Should filter out suggestions from other organizations")
        void shouldFilterOutOtherOrganizations() {
            RepurposedContent otherOrgContent = RepurposedContent.builder()
                    .id(UUID.randomUUID())
                    .organizationId(UUID.randomUUID()) // Different org
                    .sourceArticleId(articleId)
                    .contentType("twitter_thread")
                    .status("suggested")
                    .build();

            when(repurposedContentRepository.findBySourceArticleId(articleId))
                    .thenReturn(List.of(testContent, otherOrgContent));

            List<RepurposedContentDto.Response> result = contentRepurposingService.getArticleSuggestions(organizationId, articleId);

            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("getSuggestion Tests")
    class GetSuggestionTests {

        @Test
        @DisplayName("Should return suggestion by ID")
        void shouldReturnSuggestionById() {
            when(repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId))
                    .thenReturn(Optional.of(testContent));

            RepurposedContentDto.Response result = contentRepurposingService.getSuggestion(organizationId, suggestionId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(suggestionId);
            assertThat(result.getContentType()).isEqualTo("linkedin_post");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent suggestion")
        void shouldThrowExceptionForNonExistentSuggestion() {
            when(repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> contentRepurposingService.getSuggestion(organizationId, suggestionId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Repurposed content not found");
        }
    }

    @Nested
    @DisplayName("getSuggestionsSummary Tests")
    class GetSuggestionsSummaryTests {

        @Test
        @DisplayName("Should return suggestions summary")
        void shouldReturnSuggestionsSummary() {
            when(repurposedContentRepository.countPendingSuggestions(organizationId))
                    .thenReturn(5L);
            when(repurposedContentRepository.countByContentType(organizationId))
                    .thenReturn(List.of(
                            new Object[]{"linkedin_post", 3L},
                            new Object[]{"twitter_thread", 2L}
                    ));
            when(repurposedContentRepository.countSuggestionsByArticle(organizationId))
                    .thenReturn(List.of());

            RepurposedContentDto.SuggestionsSummary result = contentRepurposingService.getSuggestionsSummary(organizationId);

            assertThat(result.getPendingSuggestions()).isEqualTo(5);
            assertThat(result.getByContentType()).containsKey("linkedin_post");
            assertThat(result.getByContentType().get("linkedin_post")).isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("generateSuggestions Tests")
    class GenerateSuggestionsTests {

        @Test
        @DisplayName("Should generate suggestions for specified content types")
        void shouldGenerateSuggestionsForSpecifiedTypes() {
            RepurposedContentDto.GenerateRequest request = RepurposedContentDto.GenerateRequest.builder()
                    .articleId(articleId)
                    .contentTypes(List.of("linkedin_post", "twitter_thread"))
                    .build();

            when(repurposedContentRepository.save(any(RepurposedContent.class)))
                    .thenAnswer(inv -> {
                        RepurposedContent content = inv.getArgument(0);
                        content.setId(UUID.randomUUID());
                        return content;
                    });

            List<RepurposedContentDto.Response> result = contentRepurposingService.generateSuggestions(organizationId, request);

            assertThat(result).hasSize(2);
            verify(repurposedContentRepository, times(2)).save(any(RepurposedContent.class));
        }

        @Test
        @DisplayName("Should use default content types when none specified")
        void shouldUseDefaultContentTypesWhenNoneSpecified() {
            RepurposedContentDto.GenerateRequest request = RepurposedContentDto.GenerateRequest.builder()
                    .articleId(articleId)
                    .build();

            DistributionProperties.Repurposing repurposing = new DistributionProperties.Repurposing();
            repurposing.setContentTypes(new String[]{"linkedin_post"});
            when(properties.getRepurposing()).thenReturn(repurposing);
            when(repurposedContentRepository.save(any(RepurposedContent.class)))
                    .thenAnswer(inv -> {
                        RepurposedContent content = inv.getArgument(0);
                        content.setId(UUID.randomUUID());
                        return content;
                    });

            List<RepurposedContentDto.Response> result = contentRepurposingService.generateSuggestions(organizationId, request);

            assertThat(result).isNotEmpty();
        }
    }

    @Nested
    @DisplayName("approveSuggestion Tests")
    class ApproveSuggestionTests {

        @Test
        @DisplayName("Should approve suggestion successfully")
        void shouldApproveSuggestionSuccessfully() {
            RepurposedContentDto.ApproveRequest request = RepurposedContentDto.ApproveRequest.builder()
                    .socialAccountId(accountId)
                    .build();

            when(repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId))
                    .thenReturn(Optional.of(testContent));
            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));
            when(repurposedContentRepository.save(any(RepurposedContent.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            RepurposedContentDto.Response result = contentRepurposingService.approveSuggestion(organizationId, suggestionId, request);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo("approved");
            verify(auditService).log(eq("REPURPOSED_CONTENT_APPROVED"), eq("repurposed_content"), eq(suggestionId), any());
        }

        @Test
        @DisplayName("Should approve and schedule suggestion")
        void shouldApproveAndScheduleSuggestion() {
            Instant scheduledTime = Instant.now().plus(1, ChronoUnit.DAYS);
            RepurposedContentDto.ApproveRequest request = RepurposedContentDto.ApproveRequest.builder()
                    .socialAccountId(accountId)
                    .scheduledAt(scheduledTime)
                    .build();

            when(repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId))
                    .thenReturn(Optional.of(testContent));
            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));
            when(socialPostRepository.save(any(SocialPost.class)))
                    .thenAnswer(inv -> {
                        SocialPost post = inv.getArgument(0);
                        post.setId(UUID.randomUUID());
                        return post;
                    });
            when(repurposedContentRepository.save(any(RepurposedContent.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            RepurposedContentDto.Response result = contentRepurposingService.approveSuggestion(organizationId, suggestionId, request);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo("scheduled");
            verify(socialPostRepository).save(any(SocialPost.class));
        }

        @Test
        @DisplayName("Should update edited content during approval")
        void shouldUpdateEditedContent() {
            RepurposedContentDto.ApproveRequest request = RepurposedContentDto.ApproveRequest.builder()
                    .socialAccountId(accountId)
                    .editedContent("Edited content for the post")
                    .hashtags(List.of("#NewHashtag"))
                    .build();

            when(repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId))
                    .thenReturn(Optional.of(testContent));
            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));
            when(repurposedContentRepository.save(any(RepurposedContent.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            RepurposedContentDto.Response result = contentRepurposingService.approveSuggestion(organizationId, suggestionId, request);

            assertThat(result.getContent()).isEqualTo("Edited content for the post");
        }

        @Test
        @DisplayName("Should throw BusinessException for non-suggested status")
        void shouldThrowExceptionForNonSuggestedStatus() {
            testContent.setStatus("approved");
            RepurposedContentDto.ApproveRequest request = RepurposedContentDto.ApproveRequest.builder()
                    .socialAccountId(accountId)
                    .build();

            when(repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId))
                    .thenReturn(Optional.of(testContent));

            assertThatThrownBy(() -> contentRepurposingService.approveSuggestion(organizationId, suggestionId, request))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("not in suggested status");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent account")
        void shouldThrowExceptionForNonExistentAccount() {
            RepurposedContentDto.ApproveRequest request = RepurposedContentDto.ApproveRequest.builder()
                    .socialAccountId(accountId)
                    .build();

            when(repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId))
                    .thenReturn(Optional.of(testContent));
            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> contentRepurposingService.approveSuggestion(organizationId, suggestionId, request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Social account not found");
        }
    }

    @Nested
    @DisplayName("dismissSuggestion Tests")
    class DismissSuggestionTests {

        @Test
        @DisplayName("Should dismiss suggestion successfully")
        void shouldDismissSuggestionSuccessfully() {
            RepurposedContentDto.DismissRequest request = RepurposedContentDto.DismissRequest.builder()
                    .reason("Not relevant to current campaign")
                    .build();

            when(repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId))
                    .thenReturn(Optional.of(testContent));
            when(repurposedContentRepository.save(any(RepurposedContent.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            RepurposedContentDto.Response result = contentRepurposingService.dismissSuggestion(organizationId, suggestionId, request);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo("dismissed");
            assertThat(result.getDismissedReason()).isEqualTo("Not relevant to current campaign");
        }

        @Test
        @DisplayName("Should dismiss without reason")
        void shouldDismissWithoutReason() {
            when(repurposedContentRepository.findByOrganizationIdAndId(organizationId, suggestionId))
                    .thenReturn(Optional.of(testContent));
            when(repurposedContentRepository.save(any(RepurposedContent.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            RepurposedContentDto.Response result = contentRepurposingService.dismissSuggestion(organizationId, suggestionId, null);

            assertThat(result.getStatus()).isEqualTo("dismissed");
        }
    }

    @Nested
    @DisplayName("getContentTypes Tests")
    class GetContentTypesTests {

        @Test
        @DisplayName("Should return all available content types")
        void shouldReturnAllContentTypes() {
            List<RepurposedContentDto.ContentTypeInfo> result = contentRepurposingService.getContentTypes();

            assertThat(result).isNotEmpty();
            assertThat(result.stream().map(RepurposedContentDto.ContentTypeInfo::getType))
                    .contains("twitter_thread", "linkedin_post", "instagram_caption", "quote_graphic", "newsletter_section", "video_script");
        }

        @Test
        @DisplayName("Should return content types with proper metadata")
        void shouldReturnContentTypesWithProperMetadata() {
            List<RepurposedContentDto.ContentTypeInfo> result = contentRepurposingService.getContentTypes();

            RepurposedContentDto.ContentTypeInfo twitterThread = result.stream()
                    .filter(ct -> "twitter_thread".equals(ct.getType()))
                    .findFirst()
                    .orElse(null);

            assertThat(twitterThread).isNotNull();
            assertThat(twitterThread.getPlatform()).isEqualTo("twitter");
            assertThat(twitterThread.getCharacterLimit()).isEqualTo(280);
            assertThat(twitterThread.getSupportsThread()).isTrue();
        }
    }

    @Nested
    @DisplayName("RepurposedContent Entity Tests")
    class RepurposedContentEntityTests {

        @Test
        @DisplayName("Should correctly identify Twitter thread")
        void shouldIdentifyTwitterThread() {
            testContent.setContentType("twitter_thread");
            testContent.setThreadParts(List.of("Tweet 1", "Tweet 2", "Tweet 3"));

            assertThat(testContent.isTwitterThread()).isTrue();
            assertThat(testContent.getThreadPartCount()).isEqualTo(3);
        }

        @Test
        @DisplayName("Should handle approve action")
        void shouldHandleApproveAction() {
            testContent.approve();

            assertThat(testContent.getStatus()).isEqualTo("approved");
            assertThat(testContent.getApprovedAt()).isNotNull();
        }

        @Test
        @DisplayName("Should handle dismiss action")
        void shouldHandleDismissAction() {
            testContent.dismiss("Too long");

            assertThat(testContent.getStatus()).isEqualTo("dismissed");
            assertThat(testContent.getDismissedAt()).isNotNull();
            assertThat(testContent.getDismissedReason()).isEqualTo("Too long");
        }

        @Test
        @DisplayName("Should handle scheduled marking")
        void shouldHandleScheduledMarking() {
            UUID postId = UUID.randomUUID();
            testContent.markScheduled(postId);

            assertThat(testContent.getStatus()).isEqualTo("scheduled");
            assertThat(testContent.getSocialPostId()).isEqualTo(postId);
        }
    }
}
