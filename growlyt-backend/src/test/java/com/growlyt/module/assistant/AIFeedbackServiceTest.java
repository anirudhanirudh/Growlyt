package com.growlyt.module.assistant;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.assistant.dto.*;
import com.growlyt.module.assistant.entity.*;
import com.growlyt.module.assistant.repository.*;
import com.growlyt.module.assistant.service.*;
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
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AIFeedbackService.
 */
@ExtendWith(MockitoExtension.class)
class AIFeedbackServiceTest {

    @Mock
    private AssistantFeedbackRepository feedbackRepository;

    @Mock
    private AssistantMessageRepository messageRepository;

    @Mock
    private AssistantMapper mapper;

    @InjectMocks
    private AIFeedbackService feedbackService;

    private UUID orgId;
    private UUID userId;
    private UUID messageId;
    private UUID feedbackId;

    @BeforeEach
    void setUp() {
        orgId = UUID.randomUUID();
        userId = UUID.randomUUID();
        messageId = UUID.randomUUID();
        feedbackId = UUID.randomUUID();
    }

    @Nested
    @DisplayName("Submit Feedback Tests")
    class SubmitFeedbackTests {

        @Test
        @DisplayName("Should submit positive feedback")
        void shouldSubmitPositiveFeedback() {
            // Arrange
            FeedbackRequest request = FeedbackRequest.builder()
                    .messageId(messageId)
                    .rating(1)
                    .build();

            AssistantMessage message = AssistantMessage.builder()
                    .id(messageId)
                    .conversationId(UUID.randomUUID())
                    .role("assistant")
                    .content("Here is your SEO analysis...")
                    .build();

            AssistantFeedback savedFeedback = AssistantFeedback.builder()
                    .id(feedbackId)
                    .organizationId(orgId)
                    .userId(userId)
                    .messageId(messageId)
                    .rating(1)
                    .build();

            when(messageRepository.findById(messageId)).thenReturn(Optional.of(message));
            when(feedbackRepository.save(any(AssistantFeedback.class))).thenReturn(savedFeedback);

            // Act
            feedbackService.submitFeedback(orgId, userId, request);

            // Assert
            verify(feedbackRepository).save(argThat(feedback ->
                    feedback.getRating() == 1 &&
                    feedback.getMessageId().equals(messageId)
            ));
        }

        @Test
        @DisplayName("Should submit negative feedback with comment")
        void shouldSubmitNegativeFeedbackWithComment() {
            // Arrange
            FeedbackRequest request = FeedbackRequest.builder()
                    .messageId(messageId)
                    .rating(-1)
                    .feedbackText("The response was not helpful")
                    .feedbackCategory("accuracy")
                    .build();

            AssistantMessage message = AssistantMessage.builder()
                    .id(messageId)
                    .conversationId(UUID.randomUUID())
                    .role("assistant")
                    .build();

            AssistantFeedback savedFeedback = AssistantFeedback.builder()
                    .id(feedbackId)
                    .rating(-1)
                    .feedbackText(request.getFeedbackText())
                    .feedbackCategory(request.getFeedbackCategory())
                    .build();

            when(messageRepository.findById(messageId)).thenReturn(Optional.of(message));
            when(feedbackRepository.save(any())).thenReturn(savedFeedback);

            // Act
            feedbackService.submitFeedback(orgId, userId, request);

            // Assert
            verify(feedbackRepository).save(argThat(feedback ->
                    feedback.getRating() == -1 &&
                    "The response was not helpful".equals(feedback.getFeedbackText()) &&
                    "accuracy".equals(feedback.getFeedbackCategory())
            ));
        }

        @Test
        @DisplayName("Should throw when message not found")
        void shouldThrowWhenMessageNotFound() {
            // Arrange
            FeedbackRequest request = FeedbackRequest.builder()
                    .messageId(messageId)
                    .rating(1)
                    .build();

            when(messageRepository.findById(messageId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> feedbackService.submitFeedback(orgId, userId, request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Message not found");
        }

        @Test
        @DisplayName("Should update existing feedback for same message")
        void shouldUpdateExistingFeedback() {
            // Arrange
            FeedbackRequest request = FeedbackRequest.builder()
                    .messageId(messageId)
                    .rating(1)
                    .build();

            AssistantMessage message = AssistantMessage.builder()
                    .id(messageId)
                    .conversationId(UUID.randomUUID())
                    .build();

            AssistantFeedback existingFeedback = AssistantFeedback.builder()
                    .id(feedbackId)
                    .organizationId(orgId)
                    .userId(userId)
                    .messageId(messageId)
                    .rating(-1)
                    .build();

            when(messageRepository.findById(messageId)).thenReturn(Optional.of(message));
            when(feedbackRepository.findByUserIdAndMessageId(userId, messageId))
                    .thenReturn(Optional.of(existingFeedback));
            when(feedbackRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            // Act
            feedbackService.submitFeedback(orgId, userId, request);

            // Assert
            assertThat(existingFeedback.getRating()).isEqualTo(1);
            verify(feedbackRepository).save(existingFeedback);
        }
    }

    @Nested
    @DisplayName("Get Feedback Stats Tests")
    class GetFeedbackStatsTests {

        @Test
        @DisplayName("Should get feedback stats for organization")
        void shouldGetFeedbackStats() {
            // Arrange
            when(feedbackRepository.countByOrganizationIdAndRating(orgId, 1)).thenReturn(100L);
            when(feedbackRepository.countByOrganizationIdAndRating(orgId, -1)).thenReturn(20L);
            when(feedbackRepository.countByOrganizationId(orgId)).thenReturn(120L);

            // Act
            FeedbackStatsResponse result = feedbackService.getFeedbackStats(orgId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getPositiveCount()).isEqualTo(100);
            assertThat(result.getNegativeCount()).isEqualTo(20);
            assertThat(result.getTotalCount()).isEqualTo(120);
            assertThat(result.getPositiveRate()).isCloseTo(0.833, within(0.01));
        }

        @Test
        @DisplayName("Should handle zero feedback")
        void shouldHandleZeroFeedback() {
            // Arrange
            when(feedbackRepository.countByOrganizationIdAndRating(orgId, 1)).thenReturn(0L);
            when(feedbackRepository.countByOrganizationIdAndRating(orgId, -1)).thenReturn(0L);
            when(feedbackRepository.countByOrganizationId(orgId)).thenReturn(0L);

            // Act
            FeedbackStatsResponse result = feedbackService.getFeedbackStats(orgId);

            // Assert
            assertThat(result.getTotalCount()).isEqualTo(0);
            assertThat(result.getPositiveRate()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Should get stats for date range")
        void shouldGetStatsForDateRange() {
            // Arrange
            Instant from = Instant.now().minus(7, ChronoUnit.DAYS);
            Instant to = Instant.now();

            when(feedbackRepository.countByOrganizationIdAndRatingAndCreatedAtBetween(
                    orgId, 1, from, to)).thenReturn(50L);
            when(feedbackRepository.countByOrganizationIdAndRatingAndCreatedAtBetween(
                    orgId, -1, from, to)).thenReturn(10L);
            when(feedbackRepository.countByOrganizationIdAndCreatedAtBetween(
                    orgId, from, to)).thenReturn(60L);

            // Act
            FeedbackStatsResponse result = feedbackService.getFeedbackStats(orgId, from, to);

            // Assert
            assertThat(result.getPositiveCount()).isEqualTo(50);
            assertThat(result.getNegativeCount()).isEqualTo(10);
        }
    }

    @Nested
    @DisplayName("Category Distribution Tests")
    class CategoryDistributionTests {

        @Test
        @DisplayName("Should get feedback category distribution")
        void shouldGetCategoryDistribution() {
            // Arrange
            when(feedbackRepository.countByOrganizationIdAndFeedbackCategory(orgId, "accuracy"))
                    .thenReturn(30L);
            when(feedbackRepository.countByOrganizationIdAndFeedbackCategory(orgId, "relevance"))
                    .thenReturn(20L);
            when(feedbackRepository.countByOrganizationIdAndFeedbackCategory(orgId, "speed"))
                    .thenReturn(10L);
            when(feedbackRepository.countByOrganizationIdAndFeedbackCategory(orgId, "tone"))
                    .thenReturn(5L);

            // Act
            var result = feedbackService.getCategoryDistribution(orgId);

            // Assert
            assertThat(result).containsEntry("accuracy", 30L);
            assertThat(result).containsEntry("relevance", 20L);
        }
    }

    @Nested
    @DisplayName("Learning from Feedback Tests")
    class LearningFromFeedbackTests {

        @Test
        @DisplayName("Should identify patterns from negative feedback")
        void shouldIdentifyPatternsFromNegativeFeedback() {
            // Arrange
            when(feedbackRepository.countByOrganizationIdAndFeedbackCategory(eq(orgId), anyString()))
                    .thenReturn(5L);
            when(feedbackRepository.countByOrganizationIdAndRating(orgId, -1)).thenReturn(50L);

            // Act
            var patterns = feedbackService.analyzeNegativeFeedbackPatterns(orgId);

            // Assert
            assertThat(patterns).isNotNull();
        }

        @Test
        @DisplayName("Should calculate response quality score")
        void shouldCalculateResponseQualityScore() {
            // Arrange
            when(feedbackRepository.countByOrganizationIdAndRating(orgId, 1)).thenReturn(80L);
            when(feedbackRepository.countByOrganizationIdAndRating(orgId, -1)).thenReturn(20L);
            when(feedbackRepository.countByOrganizationId(orgId)).thenReturn(100L);

            // Act
            double qualityScore = feedbackService.calculateQualityScore(orgId);

            // Assert
            assertThat(qualityScore).isBetween(0.0, 100.0);
            assertThat(qualityScore).isCloseTo(80.0, within(5.0));
        }
    }
}
