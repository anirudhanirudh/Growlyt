package com.growlyt.module.assistant;

import com.growlyt.common.exception.RateLimitExceededException;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AIChatEngineService.
 */
@ExtendWith(MockitoExtension.class)
class AIChatEngineServiceTest {

    @Mock
    private AssistantConversationRepository conversationRepository;

    @Mock
    private AssistantMessageRepository messageRepository;

    @Mock
    private AssistantTokenUsageRepository tokenUsageRepository;

    @Mock
    private AssistantPreferencesRepository preferencesRepository;

    @Mock
    private AIContextMemoryService contextMemoryService;

    @Mock
    private AIFunctionCallingService functionCallingService;

    @Mock
    private AssistantMapper mapper;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private AIChatEngineService chatEngineService;

    private UUID orgId;
    private UUID userId;
    private UUID conversationId;

    @BeforeEach
    void setUp() {
        orgId = UUID.randomUUID();
        userId = UUID.randomUUID();
        conversationId = UUID.randomUUID();
    }

    @Nested
    @DisplayName("Process Message Tests")
    class ProcessMessageTests {

        @Test
        @DisplayName("Should create new conversation when conversationId is null")
        void shouldCreateNewConversation() {
            // Arrange
            ChatRequest request = ChatRequest.builder()
                    .message("Hello, how is my SEO doing?")
                    .stream(false)
                    .build();

            AssistantConversation newConversation = AssistantConversation.builder()
                    .id(conversationId)
                    .organizationId(orgId)
                    .userId(userId)
                    .status("active")
                    .build();

            AssistantMessage userMessage = AssistantMessage.builder()
                    .id(UUID.randomUUID())
                    .conversationId(conversationId)
                    .role("user")
                    .content(request.getMessage())
                    .build();

            AssistantMessage assistantMessage = AssistantMessage.builder()
                    .id(UUID.randomUUID())
                    .conversationId(conversationId)
                    .role("assistant")
                    .content("Based on your current SEO performance...")
                    .tokensUsed(100)
                    .modelUsed("claude-3-5-sonnet")
                    .build();

            AssistantPreferences preferences = AssistantPreferences.createDefault(userId, orgId);

            when(tokenUsageRepository.getTotalMessagesForUserToday(eq(userId), any())).thenReturn(0);
            when(conversationRepository.save(any())).thenReturn(newConversation);
            when(messageRepository.save(any(AssistantMessage.class)))
                    .thenReturn(userMessage)
                    .thenReturn(assistantMessage);
            when(messageRepository.findLastMessages(eq(conversationId), any())).thenReturn(List.of());
            when(contextMemoryService.getContextForPrompt(orgId)).thenReturn("");
            when(preferencesRepository.findByUserIdAndOrganizationId(userId, orgId))
                    .thenReturn(Optional.of(preferences));

            // Act
            ChatResponse response = chatEngineService.processMessage(orgId, userId, request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getConversationId()).isEqualTo(conversationId);
            verify(conversationRepository).save(any(AssistantConversation.class));
        }

        @Test
        @DisplayName("Should use existing conversation when conversationId is provided")
        void shouldUseExistingConversation() {
            // Arrange
            ChatRequest request = ChatRequest.builder()
                    .conversationId(conversationId)
                    .message("What about my content?")
                    .stream(false)
                    .build();

            AssistantConversation existingConversation = AssistantConversation.builder()
                    .id(conversationId)
                    .organizationId(orgId)
                    .userId(userId)
                    .status("active")
                    .build();

            AssistantMessage previousMessage = AssistantMessage.builder()
                    .role("user")
                    .content("Previous message")
                    .build();

            AssistantPreferences preferences = AssistantPreferences.createDefault(userId, orgId);

            when(tokenUsageRepository.getTotalMessagesForUserToday(eq(userId), any())).thenReturn(0);
            when(conversationRepository.findByIdAndOrganizationIdAndUserId(conversationId, orgId, userId))
                    .thenReturn(Optional.of(existingConversation));
            when(messageRepository.save(any(AssistantMessage.class))).thenAnswer(inv -> inv.getArgument(0));
            when(messageRepository.findLastMessages(eq(conversationId), any())).thenReturn(List.of(previousMessage));
            when(contextMemoryService.getContextForPrompt(orgId)).thenReturn("");
            when(preferencesRepository.findByUserIdAndOrganizationId(userId, orgId))
                    .thenReturn(Optional.of(preferences));

            // Act
            ChatResponse response = chatEngineService.processMessage(orgId, userId, request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getConversationId()).isEqualTo(conversationId);
            verify(conversationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when rate limit exceeded")
        void shouldThrowExceptionWhenRateLimitExceeded() {
            // Arrange
            ChatRequest request = ChatRequest.builder()
                    .message("Hello")
                    .stream(false)
                    .build();

            when(tokenUsageRepository.getTotalMessagesForUserToday(eq(userId), any())).thenReturn(100);

            // Act & Assert
            assertThatThrownBy(() -> chatEngineService.processMessage(orgId, userId, request))
                    .isInstanceOf(RateLimitExceededException.class)
                    .hasMessageContaining("Rate limit exceeded");
        }

        @Test
        @DisplayName("Should throw exception when conversation not found")
        void shouldThrowExceptionWhenConversationNotFound() {
            // Arrange
            ChatRequest request = ChatRequest.builder()
                    .conversationId(conversationId)
                    .message("Hello")
                    .stream(false)
                    .build();

            when(tokenUsageRepository.getTotalMessagesForUserToday(eq(userId), any())).thenReturn(0);
            when(conversationRepository.findByIdAndOrganizationIdAndUserId(conversationId, orgId, userId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> chatEngineService.processMessage(orgId, userId, request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Conversation not found");
        }
    }

    @Nested
    @DisplayName("Conversation Management Tests")
    class ConversationManagementTests {

        @Test
        @DisplayName("Should get conversations for user")
        void shouldGetConversations() {
            // Arrange
            List<AssistantConversation> conversations = List.of(
                    AssistantConversation.builder().id(UUID.randomUUID()).title("Conversation 1").build(),
                    AssistantConversation.builder().id(UUID.randomUUID()).title("Conversation 2").build()
            );
            Page<AssistantConversation> page = new PageImpl<>(conversations);

            when(conversationRepository.findByOrganizationIdAndUserIdAndStatusOrderByLastMessageAtDesc(
                    eq(orgId), eq(userId), eq("active"), any()))
                    .thenReturn(page);
            when(mapper.toConversationResponseBasic(any())).thenReturn(ConversationResponse.builder().build());

            // Act
            Page<ConversationResponse> result = chatEngineService.getConversations(
                    orgId, userId, PageRequest.of(0, 10));

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(2);
        }

        @Test
        @DisplayName("Should delete conversation")
        void shouldDeleteConversation() {
            // Arrange
            AssistantConversation conversation = AssistantConversation.builder()
                    .id(conversationId)
                    .organizationId(orgId)
                    .userId(userId)
                    .status("active")
                    .build();

            when(conversationRepository.findByIdAndOrganizationIdAndUserId(conversationId, orgId, userId))
                    .thenReturn(Optional.of(conversation));

            // Act
            chatEngineService.deleteConversation(orgId, userId, conversationId);

            // Assert
            assertThat(conversation.getStatus()).isEqualTo("deleted");
            verify(conversationRepository).save(conversation);
        }

        @Test
        @DisplayName("Should toggle star on conversation")
        void shouldToggleStar() {
            // Arrange
            AssistantConversation conversation = AssistantConversation.builder()
                    .id(conversationId)
                    .organizationId(orgId)
                    .userId(userId)
                    .isStarred(false)
                    .build();

            when(conversationRepository.findByIdAndOrganizationIdAndUserId(conversationId, orgId, userId))
                    .thenReturn(Optional.of(conversation));
            when(conversationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(mapper.toConversationResponseBasic(any())).thenReturn(
                    ConversationResponse.builder().isStarred(true).build());

            // Act
            ConversationResponse result = chatEngineService.toggleStar(orgId, userId, conversationId);

            // Assert
            assertThat(conversation.getIsStarred()).isTrue();
            verify(conversationRepository).save(conversation);
        }

        @Test
        @DisplayName("Should archive conversation")
        void shouldArchiveConversation() {
            // Arrange
            AssistantConversation conversation = AssistantConversation.builder()
                    .id(conversationId)
                    .organizationId(orgId)
                    .userId(userId)
                    .status("active")
                    .build();

            when(conversationRepository.findByIdAndOrganizationIdAndUserId(conversationId, orgId, userId))
                    .thenReturn(Optional.of(conversation));
            when(conversationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(mapper.toConversationResponseBasic(any())).thenReturn(
                    ConversationResponse.builder().status("archived").build());

            // Act
            ConversationResponse result = chatEngineService.archiveConversation(orgId, userId, conversationId);

            // Assert
            assertThat(conversation.getStatus()).isEqualTo("archived");
            verify(conversationRepository).save(conversation);
        }
    }
}
