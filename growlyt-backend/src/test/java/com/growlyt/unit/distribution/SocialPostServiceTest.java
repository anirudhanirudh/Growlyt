package com.growlyt.unit.distribution;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.distribution.config.DistributionProperties;
import com.growlyt.module.distribution.dto.SocialPostDto;
import com.growlyt.module.distribution.entity.PostingTimeInsight;
import com.growlyt.module.distribution.entity.SocialAccount;
import com.growlyt.module.distribution.entity.SocialPost;
import com.growlyt.module.distribution.repository.PostingTimeInsightRepository;
import com.growlyt.module.distribution.repository.SocialAccountRepository;
import com.growlyt.module.distribution.repository.SocialPostRepository;
import com.growlyt.module.distribution.service.SocialAccountService;
import com.growlyt.module.distribution.service.SocialPostService;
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
import org.springframework.data.jpa.domain.Specification;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SocialPostService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SocialPostService Tests")
class SocialPostServiceTest {

    @Mock
    private SocialPostRepository socialPostRepository;
    @Mock
    private SocialAccountRepository socialAccountRepository;
    @Mock
    private PostingTimeInsightRepository postingTimeInsightRepository;
    @Mock
    private SocialAccountService socialAccountService;
    @Mock
    private DistributionProperties properties;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private SocialPostService socialPostService;

    private UUID organizationId;
    private UUID accountId;
    private UUID postId;
    private UUID userId;
    private SocialAccount testAccount;
    private SocialPost testPost;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        accountId = UUID.randomUUID();
        postId = UUID.randomUUID();
        userId = UUID.randomUUID();

        testAccount = SocialAccount.builder()
                .id(accountId)
                .organizationId(organizationId)
                .platform("linkedin")
                .accountType("personal")
                .accountId("linkedin_123456")
                .accountName("Test Account")
                .accountHandle("@testaccount")
                .isActive(true)
                .tokenExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS))
                .build();

        testPost = SocialPost.builder()
                .id(postId)
                .organizationId(organizationId)
                .socialAccountId(accountId)
                .platform("linkedin")
                .postType("text")
                .content("Test post content for LinkedIn platform")
                .status("draft")
                .hashtags(List.of("#test", "#linkedin"))
                .mentions(List.of())
                .mediaUrls(List.of())
                .retryCount(0)
                .isAiGenerated(false)
                .createdBy(userId)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("getPost Tests")
    class GetPostTests {

        @Test
        @DisplayName("Should return post by ID")
        void shouldReturnPostById() {
            when(socialPostRepository.findByOrganizationIdAndId(organizationId, postId))
                    .thenReturn(Optional.of(testPost));
            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));

            SocialPostDto.Response result = socialPostService.getPost(organizationId, postId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(postId);
            assertThat(result.getPlatform()).isEqualTo("linkedin");
            assertThat(result.getContent()).isEqualTo("Test post content for LinkedIn platform");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent post")
        void shouldThrowExceptionForNonExistentPost() {
            when(socialPostRepository.findByOrganizationIdAndId(organizationId, postId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> socialPostService.getPost(organizationId, postId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Social post not found");
        }
    }

    @Nested
    @DisplayName("createPost Tests")
    class CreatePostTests {

        @Test
        @DisplayName("Should create draft post successfully")
        void shouldCreateDraftPostSuccessfully() {
            SocialPostDto.CreateRequest request = SocialPostDto.CreateRequest.builder()
                    .socialAccountId(accountId)
                    .content("New post content")
                    .hashtags(List.of("#newpost"))
                    .build();

            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));
            when(socialPostRepository.save(any(SocialPost.class)))
                    .thenAnswer(inv -> {
                        SocialPost post = inv.getArgument(0);
                        post.setId(UUID.randomUUID());
                        return post;
                    });

            SocialPostDto.Response result = socialPostService.createPost(organizationId, request, userId);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo("draft");
            assertThat(result.getContent()).isEqualTo("New post content");
            verify(auditService).log(eq("SOCIAL_POST_CREATED"), eq("social_posts"), any(), any());
        }

        @Test
        @DisplayName("Should create scheduled post")
        void shouldCreateScheduledPost() {
            Instant scheduledTime = Instant.now().plus(1, ChronoUnit.DAYS);
            SocialPostDto.CreateRequest request = SocialPostDto.CreateRequest.builder()
                    .socialAccountId(accountId)
                    .content("Scheduled post content")
                    .scheduledAt(scheduledTime)
                    .build();

            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));
            when(socialPostRepository.save(any(SocialPost.class)))
                    .thenAnswer(inv -> {
                        SocialPost post = inv.getArgument(0);
                        post.setId(UUID.randomUUID());
                        return post;
                    });

            SocialPostDto.Response result = socialPostService.createPost(organizationId, request, userId);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo("scheduled");
            assertThat(result.getScheduledAt()).isEqualTo(scheduledTime);
        }

        @Test
        @DisplayName("Should throw ValidationException for past scheduled time")
        void shouldThrowExceptionForPastScheduledTime() {
            SocialPostDto.CreateRequest request = SocialPostDto.CreateRequest.builder()
                    .socialAccountId(accountId)
                    .content("Post content")
                    .scheduledAt(Instant.now().minus(1, ChronoUnit.HOURS))
                    .build();

            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));

            assertThatThrownBy(() -> socialPostService.createPost(organizationId, request, userId))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("Scheduled time must be in the future");
        }

        @Test
        @DisplayName("Should throw BusinessException for inactive account")
        void shouldThrowExceptionForInactiveAccount() {
            testAccount.setIsActive(false);
            SocialPostDto.CreateRequest request = SocialPostDto.CreateRequest.builder()
                    .socialAccountId(accountId)
                    .content("Post content")
                    .build();

            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));

            assertThatThrownBy(() -> socialPostService.createPost(organizationId, request, userId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("not active");
        }

        @Test
        @DisplayName("Should throw ValidationException for empty content")
        void shouldThrowExceptionForEmptyContent() {
            SocialPostDto.CreateRequest request = SocialPostDto.CreateRequest.builder()
                    .socialAccountId(accountId)
                    .content("")
                    .build();

            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));

            assertThatThrownBy(() -> socialPostService.createPost(organizationId, request, userId))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("Content is required");
        }

        @Test
        @DisplayName("Should throw ValidationException for content exceeding Twitter limit")
        void shouldThrowExceptionForExceedingTwitterLimit() {
            testAccount.setPlatform("twitter");
            String longContent = "A".repeat(300); // Exceeds 280 character limit

            SocialPostDto.CreateRequest request = SocialPostDto.CreateRequest.builder()
                    .socialAccountId(accountId)
                    .content(longContent)
                    .build();

            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));

            assertThatThrownBy(() -> socialPostService.createPost(organizationId, request, userId))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("exceeds twitter character limit");
        }
    }

    @Nested
    @DisplayName("updatePost Tests")
    class UpdatePostTests {

        @Test
        @DisplayName("Should update post successfully")
        void shouldUpdatePostSuccessfully() {
            SocialPostDto.UpdateRequest request = SocialPostDto.UpdateRequest.builder()
                    .content("Updated content")
                    .hashtags(List.of("#updated"))
                    .build();

            when(socialPostRepository.findByOrganizationIdAndId(organizationId, postId))
                    .thenReturn(Optional.of(testPost));
            when(socialPostRepository.save(any(SocialPost.class)))
                    .thenAnswer(inv -> inv.getArgument(0));
            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));

            SocialPostDto.Response result = socialPostService.updatePost(organizationId, postId, request);

            assertThat(result.getContent()).isEqualTo("Updated content");
        }

        @Test
        @DisplayName("Should throw BusinessException when updating published post")
        void shouldThrowExceptionWhenUpdatingPublishedPost() {
            testPost.setStatus("published");
            SocialPostDto.UpdateRequest request = SocialPostDto.UpdateRequest.builder()
                    .content("Updated content")
                    .build();

            when(socialPostRepository.findByOrganizationIdAndId(organizationId, postId))
                    .thenReturn(Optional.of(testPost));

            assertThatThrownBy(() -> socialPostService.updatePost(organizationId, postId, request))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Cannot update a published post");
        }
    }

    @Nested
    @DisplayName("deletePost Tests")
    class DeletePostTests {

        @Test
        @DisplayName("Should delete draft post")
        void shouldDeleteDraftPost() {
            when(socialPostRepository.findByOrganizationIdAndId(organizationId, postId))
                    .thenReturn(Optional.of(testPost));

            socialPostService.deletePost(organizationId, postId);

            verify(socialPostRepository).delete(testPost);
        }

        @Test
        @DisplayName("Should throw BusinessException when deleting published post")
        void shouldThrowExceptionWhenDeletingPublishedPost() {
            testPost.setStatus("published");

            when(socialPostRepository.findByOrganizationIdAndId(organizationId, postId))
                    .thenReturn(Optional.of(testPost));

            assertThatThrownBy(() -> socialPostService.deletePost(organizationId, postId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Cannot delete a published post");
        }
    }

    @Nested
    @DisplayName("reschedulePost Tests")
    class ReschedulePostTests {

        @Test
        @DisplayName("Should reschedule post successfully")
        void shouldReschedulePostSuccessfully() {
            Instant newTime = Instant.now().plus(2, ChronoUnit.DAYS);

            when(socialPostRepository.findByOrganizationIdAndId(organizationId, postId))
                    .thenReturn(Optional.of(testPost));
            when(socialPostRepository.save(any(SocialPost.class)))
                    .thenAnswer(inv -> inv.getArgument(0));
            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));

            SocialPostDto.Response result = socialPostService.reschedulePost(organizationId, postId, newTime);

            assertThat(result.getScheduledAt()).isEqualTo(newTime);
            assertThat(result.getStatus()).isEqualTo("scheduled");
        }

        @Test
        @DisplayName("Should throw ValidationException for past time")
        void shouldThrowExceptionForPastTime() {
            Instant pastTime = Instant.now().minus(1, ChronoUnit.HOURS);

            when(socialPostRepository.findByOrganizationIdAndId(organizationId, postId))
                    .thenReturn(Optional.of(testPost));

            assertThatThrownBy(() -> socialPostService.reschedulePost(organizationId, postId, pastTime))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("Scheduled time must be in the future");
        }
    }

    @Nested
    @DisplayName("getUpcomingPosts Tests")
    class GetUpcomingPostsTests {

        @Test
        @DisplayName("Should return upcoming posts")
        void shouldReturnUpcomingPosts() {
            testPost.setStatus("scheduled");
            testPost.setScheduledAt(Instant.now().plus(1, ChronoUnit.HOURS));

            when(socialPostRepository.findUpcomingPosts(eq(organizationId), any(Pageable.class)))
                    .thenReturn(List.of(testPost));
            when(socialAccountRepository.findByOrganizationIdAndId(organizationId, accountId))
                    .thenReturn(Optional.of(testAccount));

            List<SocialPostDto.Response> result = socialPostService.getUpcomingPosts(organizationId, 10);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getStatus()).isEqualTo("scheduled");
        }
    }

    @Nested
    @DisplayName("getOptimalTimes Tests")
    class GetOptimalTimesTests {

        @Test
        @DisplayName("Should return default optimal times when no accounts exist")
        void shouldReturnDefaultOptimalTimesWhenNoAccounts() {
            when(socialAccountRepository.findByOrganizationIdAndPlatformAndIsActiveTrue(organizationId, "linkedin"))
                    .thenReturn(Collections.emptyList());

            List<SocialPostDto.OptimalTimeSuggestion> result = socialPostService.getOptimalTimes(organizationId, "linkedin");

            assertThat(result).isNotEmpty();
            assertThat(result.get(0).getDayOfWeek()).isEqualTo(2); // Tuesday
        }
    }

    @Nested
    @DisplayName("suggestHashtags Tests")
    class SuggestHashtagsTests {

        @Test
        @DisplayName("Should return hashtag suggestions")
        void shouldReturnHashtagSuggestions() {
            String content = "Great content about marketing strategies and digital growth";

            List<SocialPostDto.HashtagSuggestion> result = socialPostService.suggestHashtags(content, "linkedin");

            assertThat(result).isNotEmpty();
            assertThat(result).allMatch(h -> h.getHashtag().startsWith("#"));
        }
    }

    @Nested
    @DisplayName("generateLinkPreview Tests")
    class GenerateLinkPreviewTests {

        @Test
        @DisplayName("Should generate link preview")
        void shouldGenerateLinkPreview() {
            String url = "https://example.com/article";

            SocialPostDto.LinkPreviewResponse result = socialPostService.generateLinkPreview(url);

            assertThat(result).isNotNull();
            assertThat(result.getUrl()).isEqualTo(url);
            assertThat(result.getSiteName()).isEqualTo("example.com");
        }
    }

    @Nested
    @DisplayName("SocialPost Entity Tests")
    class SocialPostEntityTests {

        @Test
        @DisplayName("Should correctly check if post is due for publishing")
        void shouldCheckIfDueForPublishing() {
            testPost.setStatus("scheduled");
            testPost.setScheduledAt(Instant.now().minus(1, ChronoUnit.MINUTES));
            assertThat(testPost.isDueForPublishing()).isTrue();

            testPost.setScheduledAt(Instant.now().plus(1, ChronoUnit.HOURS));
            assertThat(testPost.isDueForPublishing()).isFalse();

            testPost.setStatus("draft");
            assertThat(testPost.isDueForPublishing()).isFalse();
        }

        @Test
        @DisplayName("Should correctly check if post can retry")
        void shouldCheckIfCanRetry() {
            testPost.setStatus("failed");
            testPost.setRetryCount(0);
            assertThat(testPost.canRetry()).isTrue();

            testPost.setRetryCount(3);
            assertThat(testPost.canRetry()).isFalse();

            testPost.setStatus("published");
            assertThat(testPost.canRetry()).isFalse();
        }

        @Test
        @DisplayName("Should correctly calculate content length")
        void shouldCalculateContentLength() {
            testPost.setContent("Test content");
            assertThat(testPost.getContentLength()).isEqualTo(12);

            testPost.setContent(null);
            assertThat(testPost.getContentLength()).isEqualTo(0);
        }

        @Test
        @DisplayName("Should correctly check if exceeds platform limit")
        void shouldCheckIfExceedsPlatformLimit() {
            testPost.setPlatform("twitter");
            testPost.setContent("A".repeat(280));
            assertThat(testPost.exceedsPlatformLimit()).isFalse();

            testPost.setContent("A".repeat(281));
            assertThat(testPost.exceedsPlatformLimit()).isTrue();

            testPost.setPlatform("linkedin");
            testPost.setContent("A".repeat(3001));
            assertThat(testPost.exceedsPlatformLimit()).isTrue();
        }
    }
}
