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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AIContextMemoryService.
 */
@ExtendWith(MockitoExtension.class)
class AIContextMemoryServiceTest {

    @Mock
    private AssistantContextRepository contextRepository;

    @Mock
    private AssistantMapper mapper;

    @InjectMocks
    private AIContextMemoryService contextMemoryService;

    private UUID orgId;
    private UUID contextId;

    @BeforeEach
    void setUp() {
        orgId = UUID.randomUUID();
        contextId = UUID.randomUUID();
    }

    @Nested
    @DisplayName("Store Context Tests")
    class StoreContextTests {

        @Test
        @DisplayName("Should store new context")
        void shouldStoreNewContext() {
            // Arrange
            ContextRequest request = ContextRequest.builder()
                    .contextType("business_goal")
                    .contextKey("primary_goal")
                    .contextValue(Map.of("goal", "Increase organic traffic by 50%"))
                    .source("user_input")
                    .build();

            AssistantContext savedContext = AssistantContext.builder()
                    .id(contextId)
                    .organizationId(orgId)
                    .contextType(request.getContextType())
                    .contextKey(request.getContextKey())
                    .contextValue(request.getContextValue())
                    .source(request.getSource())
                    .confidence(1.0)
                    .build();

            when(contextRepository.findByOrganizationIdAndContextKey(orgId, request.getContextKey()))
                    .thenReturn(Optional.empty());
            when(contextRepository.save(any(AssistantContext.class))).thenReturn(savedContext);
            when(mapper.toContextResponse(any())).thenReturn(ContextResponse.builder()
                    .id(contextId)
                    .contextType(request.getContextType())
                    .contextKey(request.getContextKey())
                    .confidence(1.0)
                    .build());

            // Act
            ContextResponse result = contextMemoryService.storeContext(orgId, request);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContextType()).isEqualTo("business_goal");
            assertThat(result.getConfidence()).isEqualTo(1.0);
            verify(contextRepository).save(any(AssistantContext.class));
        }

        @Test
        @DisplayName("Should update existing context")
        void shouldUpdateExistingContext() {
            // Arrange
            ContextRequest request = ContextRequest.builder()
                    .contextType("business_goal")
                    .contextKey("primary_goal")
                    .contextValue(Map.of("goal", "Updated goal"))
                    .source("user_input")
                    .build();

            AssistantContext existingContext = AssistantContext.builder()
                    .id(contextId)
                    .organizationId(orgId)
                    .contextType("business_goal")
                    .contextKey("primary_goal")
                    .contextValue(Map.of("goal", "Old goal"))
                    .confidence(0.8)
                    .usageCount(5)
                    .build();

            when(contextRepository.findByOrganizationIdAndContextKey(orgId, request.getContextKey()))
                    .thenReturn(Optional.of(existingContext));
            when(contextRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(mapper.toContextResponse(any())).thenReturn(ContextResponse.builder()
                    .id(contextId)
                    .build());

            // Act
            contextMemoryService.storeContext(orgId, request);

            // Assert
            assertThat(existingContext.getContextValue()).isEqualTo(request.getContextValue());
            assertThat(existingContext.getConfidence()).isEqualTo(1.0);
        }

        @Test
        @DisplayName("Should set confidence based on source")
        void shouldSetConfidenceBasedOnSource() {
            // Arrange
            ContextRequest userInputRequest = ContextRequest.builder()
                    .contextType("preference")
                    .contextKey("test_key")
                    .contextValue(Map.of("value", "test"))
                    .source("user_input")
                    .build();

            ContextRequest inferredRequest = ContextRequest.builder()
                    .contextType("preference")
                    .contextKey("test_key_2")
                    .contextValue(Map.of("value", "test"))
                    .source("inferred")
                    .build();

            when(contextRepository.findByOrganizationIdAndContextKey(any(), any()))
                    .thenReturn(Optional.empty());
            when(contextRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(mapper.toContextResponse(any())).thenReturn(ContextResponse.builder().build());

            // Act & Assert - User input should have confidence 1.0
            contextMemoryService.storeContext(orgId, userInputRequest);
            verify(contextRepository).save(argThat(ctx -> ctx.getConfidence() == 1.0));

            // Reset
            reset(contextRepository);
            when(contextRepository.findByOrganizationIdAndContextKey(any(), any()))
                    .thenReturn(Optional.empty());
            when(contextRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            // Act & Assert - Inferred should have lower confidence
            contextMemoryService.storeContext(orgId, inferredRequest);
            verify(contextRepository).save(argThat(ctx -> ctx.getConfidence() < 1.0));
        }
    }

    @Nested
    @DisplayName("Get Context Tests")
    class GetContextTests {

        @Test
        @DisplayName("Should get all context for organization")
        void shouldGetAllContext() {
            // Arrange
            List<AssistantContext> contexts = List.of(
                    AssistantContext.builder().id(UUID.randomUUID()).contextKey("key1").build(),
                    AssistantContext.builder().id(UUID.randomUUID()).contextKey("key2").build()
            );

            when(contextRepository.findByOrganizationIdOrderByConfidenceDesc(orgId))
                    .thenReturn(contexts);
            when(mapper.toContextResponse(any())).thenReturn(ContextResponse.builder().build());

            // Act
            List<ContextResponse> result = contextMemoryService.getContext(orgId);

            // Assert
            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("Should get context by type")
        void shouldGetContextByType() {
            // Arrange
            String contextType = "business_goal";
            List<AssistantContext> contexts = List.of(
                    AssistantContext.builder().id(UUID.randomUUID()).contextType(contextType).build()
            );

            when(contextRepository.findByOrganizationIdAndContextTypeOrderByConfidenceDesc(orgId, contextType))
                    .thenReturn(contexts);
            when(mapper.toContextResponse(any())).thenReturn(ContextResponse.builder().build());

            // Act
            List<ContextResponse> result = contextMemoryService.getContextByType(orgId, contextType);

            // Assert
            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("Should get high confidence context")
        void shouldGetHighConfidenceContext() {
            // Arrange
            List<AssistantContext> contexts = List.of(
                    AssistantContext.builder().id(UUID.randomUUID()).confidence(0.9).build(),
                    AssistantContext.builder().id(UUID.randomUUID()).confidence(0.85).build()
            );

            when(contextRepository.findHighConfidenceContext(eq(orgId), eq(0.8)))
                    .thenReturn(contexts);
            when(mapper.toContextResponse(any())).thenReturn(ContextResponse.builder().build());

            // Act
            List<ContextResponse> result = contextMemoryService.getHighConfidenceContext(orgId, 0.8);

            // Assert
            assertThat(result).hasSize(2);
        }
    }

    @Nested
    @DisplayName("Context for Prompt Tests")
    class ContextForPromptTests {

        @Test
        @DisplayName("Should build context prompt string")
        void shouldBuildContextPromptString() {
            // Arrange
            List<AssistantContext> contexts = List.of(
                    AssistantContext.builder()
                            .contextType("business_goal")
                            .contextKey("primary_goal")
                            .contextValue(Map.of("goal", "Increase traffic"))
                            .confidence(0.95)
                            .build(),
                    AssistantContext.builder()
                            .contextType("industry")
                            .contextKey("industry_type")
                            .contextValue(Map.of("industry", "SaaS"))
                            .confidence(0.9)
                            .build()
            );

            when(contextRepository.findHighConfidenceContext(eq(orgId), anyDouble()))
                    .thenReturn(contexts);

            // Act
            String result = contextMemoryService.getContextForPrompt(orgId);

            // Assert
            assertThat(result).isNotEmpty();
            assertThat(result).contains("business_goal");
            assertThat(result).contains("primary_goal");
        }

        @Test
        @DisplayName("Should return empty string when no context")
        void shouldReturnEmptyStringWhenNoContext() {
            // Arrange
            when(contextRepository.findHighConfidenceContext(eq(orgId), anyDouble()))
                    .thenReturn(List.of());

            // Act
            String result = contextMemoryService.getContextForPrompt(orgId);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Delete Context Tests")
    class DeleteContextTests {

        @Test
        @DisplayName("Should delete context by id")
        void shouldDeleteContextById() {
            // Arrange
            AssistantContext context = AssistantContext.builder()
                    .id(contextId)
                    .organizationId(orgId)
                    .build();

            when(contextRepository.findByIdAndOrganizationId(contextId, orgId))
                    .thenReturn(Optional.of(context));

            // Act
            contextMemoryService.deleteContext(orgId, contextId);

            // Assert
            verify(contextRepository).delete(context);
        }

        @Test
        @DisplayName("Should throw when context not found")
        void shouldThrowWhenContextNotFound() {
            // Arrange
            when(contextRepository.findByIdAndOrganizationId(contextId, orgId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> contextMemoryService.deleteContext(orgId, contextId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Context not found");
        }
    }

    @Nested
    @DisplayName("Decay Confidence Tests")
    class DecayConfidenceTests {

        @Test
        @DisplayName("Should decay confidence for stale context")
        void shouldDecayConfidenceForStaleContext() {
            // Arrange
            Instant staleDate = Instant.now().minus(40, ChronoUnit.DAYS);
            List<AssistantContext> staleContexts = List.of(
                    AssistantContext.builder()
                            .id(contextId)
                            .confidence(0.8)
                            .lastUsedAt(staleDate)
                            .build()
            );

            when(contextRepository.findStaleContext(any())).thenReturn(staleContexts);

            // Act
            contextMemoryService.decayStaleContext();

            // Assert
            verify(contextRepository).saveAll(argThat(contexts -> {
                AssistantContext ctx = contexts.iterator().next();
                return ctx.getConfidence() < 0.8;
            }));
        }
    }

    @Nested
    @DisplayName("Increment Usage Tests")
    class IncrementUsageTests {

        @Test
        @DisplayName("Should increment usage count")
        void shouldIncrementUsageCount() {
            // Arrange
            AssistantContext context = AssistantContext.builder()
                    .id(contextId)
                    .organizationId(orgId)
                    .usageCount(5)
                    .build();

            when(contextRepository.findByIdAndOrganizationId(contextId, orgId))
                    .thenReturn(Optional.of(context));

            // Act
            contextMemoryService.incrementUsage(orgId, contextId);

            // Assert
            assertThat(context.getUsageCount()).isEqualTo(6);
            assertThat(context.getLastUsedAt()).isNotNull();
            verify(contextRepository).save(context);
        }
    }
}
