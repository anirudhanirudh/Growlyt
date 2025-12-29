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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProactiveSuggestionsService.
 */
@ExtendWith(MockitoExtension.class)
class ProactiveSuggestionsServiceTest {

    @Mock
    private AssistantSuggestionRepository suggestionRepository;

    @Mock
    private AIContextMemoryService contextMemoryService;

    @Mock
    private AssistantMapper mapper;

    @InjectMocks
    private ProactiveSuggestionsService suggestionsService;

    private UUID orgId;
    private UUID userId;
    private UUID suggestionId;

    @BeforeEach
    void setUp() {
        orgId = UUID.randomUUID();
        userId = UUID.randomUUID();
        suggestionId = UUID.randomUUID();
    }

    @Nested
    @DisplayName("Get Suggestions Tests")
    class GetSuggestionsTests {

        @Test
        @DisplayName("Should get active suggestions for user")
        void shouldGetActiveSuggestions() {
            // Arrange
            List<AssistantSuggestion> suggestions = List.of(
                    AssistantSuggestion.builder()
                            .id(UUID.randomUUID())
                            .type("recommendation")
                            .category("seo")
                            .title("Optimize meta descriptions")
                            .status("active")
                            .priority(75)
                            .build(),
                    AssistantSuggestion.builder()
                            .id(UUID.randomUUID())
                            .type("opportunity")
                            .category("content")
                            .title("New content opportunity")
                            .status("active")
                            .priority(60)
                            .build()
            );

            when(suggestionRepository.findActiveSuggestionsForUser(eq(orgId), eq(userId), any()))
                    .thenReturn(suggestions);
            when(mapper.toSuggestionResponse(any())).thenReturn(SuggestionResponse.builder().build());

            // Act
            List<SuggestionResponse> result = suggestionsService.getSuggestions(orgId, userId, 10);

            // Assert
            assertThat(result).hasSize(2);
            verify(suggestionRepository).findActiveSuggestionsForUser(eq(orgId), eq(userId), any());
        }

        @Test
        @DisplayName("Should get alerts for user")
        void shouldGetAlerts() {
            // Arrange
            List<AssistantSuggestion> alerts = List.of(
                    AssistantSuggestion.builder()
                            .id(UUID.randomUUID())
                            .type("alert")
                            .category("traffic")
                            .title("Traffic anomaly detected")
                            .status("active")
                            .priority(90)
                            .build()
            );

            when(suggestionRepository.findAlertsByUser(eq(orgId), eq(userId), any()))
                    .thenReturn(alerts);
            when(mapper.toSuggestionResponse(any())).thenReturn(SuggestionResponse.builder()
                    .type("alert")
                    .build());

            // Act
            List<SuggestionResponse> result = suggestionsService.getAlerts(orgId, userId, 5);

            // Assert
            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("Should get suggestions by category")
        void shouldGetSuggestionsByCategory() {
            // Arrange
            String category = "seo";
            List<AssistantSuggestion> suggestions = List.of(
                    AssistantSuggestion.builder()
                            .id(UUID.randomUUID())
                            .category(category)
                            .build()
            );

            when(suggestionRepository.findByOrganizationIdAndUserIdAndCategoryAndStatus(
                    orgId, userId, category, "active"))
                    .thenReturn(suggestions);
            when(mapper.toSuggestionResponse(any())).thenReturn(SuggestionResponse.builder().build());

            // Act
            List<SuggestionResponse> result = suggestionsService.getSuggestionsByCategory(
                    orgId, userId, category);

            // Assert
            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Act On Suggestion Tests")
    class ActOnSuggestionTests {

        @Test
        @DisplayName("Should mark suggestion as acted upon")
        void shouldMarkSuggestionAsActed() {
            // Arrange
            AssistantSuggestion suggestion = AssistantSuggestion.builder()
                    .id(suggestionId)
                    .organizationId(orgId)
                    .userId(userId)
                    .status("active")
                    .build();

            when(suggestionRepository.findByIdAndOrganizationIdAndUserId(suggestionId, orgId, userId))
                    .thenReturn(Optional.of(suggestion));
            when(suggestionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(mapper.toSuggestionResponse(any())).thenReturn(SuggestionResponse.builder()
                    .id(suggestionId)
                    .status("acted")
                    .build());

            // Act
            SuggestionResponse result = suggestionsService.actOnSuggestion(orgId, userId, suggestionId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(suggestion.getStatus()).isEqualTo("acted");
            assertThat(suggestion.getActedAt()).isNotNull();
            verify(suggestionRepository).save(suggestion);
        }

        @Test
        @DisplayName("Should throw when suggestion not found")
        void shouldThrowWhenSuggestionNotFound() {
            // Arrange
            when(suggestionRepository.findByIdAndOrganizationIdAndUserId(suggestionId, orgId, userId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> suggestionsService.actOnSuggestion(orgId, userId, suggestionId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Suggestion not found");
        }
    }

    @Nested
    @DisplayName("Dismiss Suggestion Tests")
    class DismissSuggestionTests {

        @Test
        @DisplayName("Should dismiss suggestion")
        void shouldDismissSuggestion() {
            // Arrange
            AssistantSuggestion suggestion = AssistantSuggestion.builder()
                    .id(suggestionId)
                    .organizationId(orgId)
                    .userId(userId)
                    .status("active")
                    .build();

            when(suggestionRepository.findByIdAndOrganizationIdAndUserId(suggestionId, orgId, userId))
                    .thenReturn(Optional.of(suggestion));

            // Act
            suggestionsService.dismissSuggestion(orgId, userId, suggestionId);

            // Assert
            assertThat(suggestion.getStatus()).isEqualTo("dismissed");
            assertThat(suggestion.getDismissedAt()).isNotNull();
            verify(suggestionRepository).save(suggestion);
        }
    }

    @Nested
    @DisplayName("Create Suggestion Tests")
    class CreateSuggestionTests {

        @Test
        @DisplayName("Should create new suggestion")
        void shouldCreateSuggestion() {
            // Arrange
            String type = "recommendation";
            String category = "seo";
            String title = "Improve page speed";
            String content = "Your page speed is below average";
            int priority = 70;

            AssistantSuggestion savedSuggestion = AssistantSuggestion.builder()
                    .id(suggestionId)
                    .organizationId(orgId)
                    .userId(userId)
                    .type(type)
                    .category(category)
                    .title(title)
                    .content(content)
                    .priority(priority)
                    .status("active")
                    .build();

            when(suggestionRepository.save(any(AssistantSuggestion.class))).thenReturn(savedSuggestion);
            when(mapper.toSuggestionResponse(any())).thenReturn(SuggestionResponse.builder()
                    .id(suggestionId)
                    .type(type)
                    .category(category)
                    .title(title)
                    .priority(priority)
                    .build());

            // Act
            SuggestionResponse result = suggestionsService.createSuggestion(
                    orgId, userId, type, category, title, content, priority, null, null);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getType()).isEqualTo(type);
            assertThat(result.getCategory()).isEqualTo(category);
            verify(suggestionRepository).save(any(AssistantSuggestion.class));
        }

        @Test
        @DisplayName("Should create suggestion with suggested actions")
        void shouldCreateSuggestionWithActions() {
            // Arrange
            List<SuggestedAction> actions = List.of(
                    SuggestedAction.builder()
                            .label("Fix now")
                            .actionType("run_pagespeed_optimization")
                            .build()
            );

            AssistantSuggestion savedSuggestion = AssistantSuggestion.builder()
                    .id(suggestionId)
                    .suggestedActions(actions)
                    .build();

            when(suggestionRepository.save(any())).thenReturn(savedSuggestion);
            when(mapper.toSuggestionResponse(any())).thenReturn(SuggestionResponse.builder()
                    .suggestedActions(actions)
                    .build());

            // Act
            SuggestionResponse result = suggestionsService.createSuggestion(
                    orgId, userId, "recommendation", "performance",
                    "Speed issue", "Content", 70, actions, null);

            // Assert
            assertThat(result.getSuggestedActions()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Expire Suggestions Tests")
    class ExpireSuggestionsTests {

        @Test
        @DisplayName("Should expire old suggestions")
        void shouldExpireOldSuggestions() {
            // Arrange
            List<AssistantSuggestion> expiredSuggestions = List.of(
                    AssistantSuggestion.builder()
                            .id(UUID.randomUUID())
                            .status("active")
                            .expiresAt(Instant.now().minusSeconds(3600))
                            .build()
            );

            when(suggestionRepository.findExpiredSuggestions(any())).thenReturn(expiredSuggestions);

            // Act
            suggestionsService.expireOldSuggestions();

            // Assert
            verify(suggestionRepository).saveAll(argThat(suggestions -> {
                AssistantSuggestion s = suggestions.iterator().next();
                return "expired".equals(s.getStatus());
            }));
        }
    }

    @Nested
    @DisplayName("Priority Calculation Tests")
    class PriorityCalculationTests {

        @Test
        @DisplayName("Should calculate priority for alert type")
        void shouldCalculatePriorityForAlert() {
            // Act
            int priority = suggestionsService.calculatePriority("alert", "traffic", null);

            // Assert
            assertThat(priority).isGreaterThanOrEqualTo(80);
        }

        @Test
        @DisplayName("Should calculate priority for recommendation")
        void shouldCalculatePriorityForRecommendation() {
            // Act
            int priority = suggestionsService.calculatePriority("recommendation", "seo", null);

            // Assert
            assertThat(priority).isBetween(40, 80);
        }

        @Test
        @DisplayName("Should calculate priority for opportunity")
        void shouldCalculatePriorityForOpportunity() {
            // Act
            int priority = suggestionsService.calculatePriority("opportunity", "content", null);

            // Assert
            assertThat(priority).isBetween(30, 70);
        }
    }
}
