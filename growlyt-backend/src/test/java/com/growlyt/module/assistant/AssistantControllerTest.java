package com.growlyt.module.assistant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.growlyt.module.assistant.dto.*;
import com.growlyt.module.assistant.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests for AssistantController.
 */
@WebMvcTest(AssistantController.class)
class AssistantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AIChatEngineService chatEngineService;

    @MockBean
    private AIFunctionCallingService functionCallingService;

    @MockBean
    private AIContextMemoryService contextMemoryService;

    @MockBean
    private ProactiveSuggestionsService suggestionsService;

    @MockBean
    private AIFeedbackService feedbackService;

    @MockBean
    private AssistantPreferencesService preferencesService;

    private UUID orgId;
    private UUID conversationId;
    private UUID actionId;
    private UUID suggestionId;

    @BeforeEach
    void setUp() {
        orgId = UUID.randomUUID();
        conversationId = UUID.randomUUID();
        actionId = UUID.randomUUID();
        suggestionId = UUID.randomUUID();
    }

    @Nested
    @DisplayName("Chat Endpoint Tests")
    class ChatEndpointTests {

        @Test
        @DisplayName("Should send chat message")
        @WithMockUser
        void shouldSendChatMessage() throws Exception {
            // Arrange
            ChatRequest request = ChatRequest.builder()
                    .message("What is my SEO performance?")
                    .stream(false)
                    .build();

            ChatResponse response = ChatResponse.builder()
                    .conversationId(conversationId)
                    .messageId(UUID.randomUUID())
                    .content("Your SEO performance shows...")
                    .role("assistant")
                    .build();

            when(chatEngineService.processMessage(any(), any(), any())).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post("/api/v1/organizations/{orgId}/assistant/chat", orgId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.conversationId").exists())
                    .andExpect(jsonPath("$.data.content").value("Your SEO performance shows..."));
        }

        @Test
        @DisplayName("Should initiate streaming chat")
        @WithMockUser
        void shouldInitiateStreamingChat() throws Exception {
            // Arrange
            ChatRequest request = ChatRequest.builder()
                    .message("Analyze my traffic")
                    .stream(true)
                    .build();

            SseEmitter emitter = new SseEmitter();
            when(chatEngineService.processMessageStreaming(any(), any(), any())).thenReturn(emitter);

            // Act & Assert
            mockMvc.perform(post("/api/v1/organizations/{orgId}/assistant/chat/stream", orgId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Conversation Endpoint Tests")
    class ConversationEndpointTests {

        @Test
        @DisplayName("Should get conversations")
        @WithMockUser
        void shouldGetConversations() throws Exception {
            // Arrange
            List<ConversationResponse> conversations = List.of(
                    ConversationResponse.builder()
                            .id(conversationId)
                            .title("SEO Discussion")
                            .messageCount(5)
                            .build()
            );
            Page<ConversationResponse> page = new PageImpl<>(conversations);

            when(chatEngineService.getConversations(any(), any(), any())).thenReturn(page);

            // Act & Assert
            mockMvc.perform(get("/api/v1/organizations/{orgId}/assistant/conversations", orgId)
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.content[0].title").value("SEO Discussion"));
        }

        @Test
        @DisplayName("Should get single conversation with messages")
        @WithMockUser
        void shouldGetConversationWithMessages() throws Exception {
            // Arrange
            ConversationResponse conversation = ConversationResponse.builder()
                    .id(conversationId)
                    .title("SEO Discussion")
                    .messages(List.of(
                            MessageResponse.builder()
                                    .role("user")
                                    .content("Hello")
                                    .build()
                    ))
                    .build();

            when(chatEngineService.getConversation(any(), any(), any())).thenReturn(conversation);

            // Act & Assert
            mockMvc.perform(get("/api/v1/organizations/{orgId}/assistant/conversations/{convId}",
                            orgId, conversationId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.messages").isArray());
        }

        @Test
        @DisplayName("Should delete conversation")
        @WithMockUser
        void shouldDeleteConversation() throws Exception {
            // Arrange
            doNothing().when(chatEngineService).deleteConversation(any(), any(), any());

            // Act & Assert
            mockMvc.perform(delete("/api/v1/organizations/{orgId}/assistant/conversations/{convId}",
                            orgId, conversationId)
                            .with(csrf()))
                    .andExpect(status().isOk());

            verify(chatEngineService).deleteConversation(eq(orgId), any(), eq(conversationId));
        }

        @Test
        @DisplayName("Should toggle conversation star")
        @WithMockUser
        void shouldToggleStar() throws Exception {
            // Arrange
            ConversationResponse response = ConversationResponse.builder()
                    .id(conversationId)
                    .isStarred(true)
                    .build();

            when(chatEngineService.toggleStar(any(), any(), any())).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post("/api/v1/organizations/{orgId}/assistant/conversations/{convId}/star",
                            orgId, conversationId)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.isStarred").value(true));
        }

        @Test
        @DisplayName("Should archive conversation")
        @WithMockUser
        void shouldArchiveConversation() throws Exception {
            // Arrange
            ConversationResponse response = ConversationResponse.builder()
                    .id(conversationId)
                    .status("archived")
                    .build();

            when(chatEngineService.archiveConversation(any(), any(), any())).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post("/api/v1/organizations/{orgId}/assistant/conversations/{convId}/archive",
                            orgId, conversationId)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.status").value("archived"));
        }
    }

    @Nested
    @DisplayName("Action Endpoint Tests")
    class ActionEndpointTests {

        @Test
        @DisplayName("Should get pending actions")
        @WithMockUser
        void shouldGetPendingActions() throws Exception {
            // Arrange
            List<ActionResponse> actions = List.of(
                    ActionResponse.builder()
                            .id(actionId)
                            .actionType("publish_content")
                            .status("pending")
                            .riskLevel("high")
                            .build()
            );
            Page<ActionResponse> page = new PageImpl<>(actions);

            when(functionCallingService.getPendingActionsForOrg(any(), any())).thenReturn(page);

            // Act & Assert
            mockMvc.perform(get("/api/v1/organizations/{orgId}/assistant/actions/pending", orgId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.content[0].actionType").value("publish_content"));
        }

        @Test
        @DisplayName("Should confirm action")
        @WithMockUser
        void shouldConfirmAction() throws Exception {
            // Arrange
            ActionConfirmRequest request = ActionConfirmRequest.builder()
                    .confirmed(true)
                    .build();

            ActionResponse response = ActionResponse.builder()
                    .id(actionId)
                    .status("confirmed")
                    .build();

            when(functionCallingService.confirmAction(any(), any(), any())).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post("/api/v1/organizations/{orgId}/assistant/actions/{actionId}/confirm",
                            orgId, actionId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.status").value("confirmed"));
        }

        @Test
        @DisplayName("Should cancel action")
        @WithMockUser
        void shouldCancelAction() throws Exception {
            // Arrange
            ActionResponse response = ActionResponse.builder()
                    .id(actionId)
                    .status("cancelled")
                    .build();

            when(functionCallingService.cancelAction(any(), any(), any())).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post("/api/v1/organizations/{orgId}/assistant/actions/{actionId}/cancel",
                            orgId, actionId)
                            .with(csrf())
                            .param("reason", "Changed my mind"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.status").value("cancelled"));
        }
    }

    @Nested
    @DisplayName("Suggestions Endpoint Tests")
    class SuggestionsEndpointTests {

        @Test
        @DisplayName("Should get suggestions")
        @WithMockUser
        void shouldGetSuggestions() throws Exception {
            // Arrange
            List<SuggestionResponse> suggestions = List.of(
                    SuggestionResponse.builder()
                            .id(suggestionId)
                            .type("recommendation")
                            .category("seo")
                            .title("Optimize meta descriptions")
                            .priority(75)
                            .build()
            );

            when(suggestionsService.getSuggestions(any(), any(), anyInt())).thenReturn(suggestions);

            // Act & Assert
            mockMvc.perform(get("/api/v1/organizations/{orgId}/assistant/suggestions", orgId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].category").value("seo"));
        }

        @Test
        @DisplayName("Should get alerts")
        @WithMockUser
        void shouldGetAlerts() throws Exception {
            // Arrange
            List<SuggestionResponse> alerts = List.of(
                    SuggestionResponse.builder()
                            .id(suggestionId)
                            .type("alert")
                            .category("traffic")
                            .title("Traffic drop detected")
                            .priority(90)
                            .build()
            );

            when(suggestionsService.getAlerts(any(), any(), anyInt())).thenReturn(alerts);

            // Act & Assert
            mockMvc.perform(get("/api/v1/organizations/{orgId}/assistant/alerts", orgId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].type").value("alert"));
        }

        @Test
        @DisplayName("Should act on suggestion")
        @WithMockUser
        void shouldActOnSuggestion() throws Exception {
            // Arrange
            SuggestionResponse response = SuggestionResponse.builder()
                    .id(suggestionId)
                    .status("acted")
                    .build();

            when(suggestionsService.actOnSuggestion(any(), any(), any())).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post("/api/v1/organizations/{orgId}/assistant/suggestions/{suggestionId}/act",
                            orgId, suggestionId)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.status").value("acted"));
        }

        @Test
        @DisplayName("Should dismiss suggestion")
        @WithMockUser
        void shouldDismissSuggestion() throws Exception {
            // Arrange
            doNothing().when(suggestionsService).dismissSuggestion(any(), any(), any());

            // Act & Assert
            mockMvc.perform(post("/api/v1/organizations/{orgId}/assistant/suggestions/{suggestionId}/dismiss",
                            orgId, suggestionId)
                            .with(csrf()))
                    .andExpect(status().isOk());

            verify(suggestionsService).dismissSuggestion(eq(orgId), any(), eq(suggestionId));
        }
    }

    @Nested
    @DisplayName("Context Endpoint Tests")
    class ContextEndpointTests {

        @Test
        @DisplayName("Should get context")
        @WithMockUser
        void shouldGetContext() throws Exception {
            // Arrange
            List<ContextResponse> contexts = List.of(
                    ContextResponse.builder()
                            .id(UUID.randomUUID())
                            .contextType("business_goal")
                            .contextKey("primary_goal")
                            .confidence(0.95)
                            .build()
            );

            when(contextMemoryService.getContext(any())).thenReturn(contexts);

            // Act & Assert
            mockMvc.perform(get("/api/v1/organizations/{orgId}/assistant/context", orgId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].contextType").value("business_goal"));
        }

        @Test
        @DisplayName("Should store context")
        @WithMockUser
        void shouldStoreContext() throws Exception {
            // Arrange
            ContextRequest request = ContextRequest.builder()
                    .contextType("business_goal")
                    .contextKey("primary_goal")
                    .contextValue(java.util.Map.of("goal", "Increase traffic"))
                    .source("user_input")
                    .build();

            ContextResponse response = ContextResponse.builder()
                    .id(UUID.randomUUID())
                    .contextType("business_goal")
                    .confidence(1.0)
                    .build();

            when(contextMemoryService.storeContext(any(), any())).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post("/api/v1/organizations/{orgId}/assistant/context", orgId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.confidence").value(1.0));
        }

        @Test
        @DisplayName("Should delete context")
        @WithMockUser
        void shouldDeleteContext() throws Exception {
            // Arrange
            UUID contextId = UUID.randomUUID();
            doNothing().when(contextMemoryService).deleteContext(any(), any());

            // Act & Assert
            mockMvc.perform(delete("/api/v1/organizations/{orgId}/assistant/context/{contextId}",
                            orgId, contextId)
                            .with(csrf()))
                    .andExpect(status().isOk());

            verify(contextMemoryService).deleteContext(eq(orgId), eq(contextId));
        }
    }

    @Nested
    @DisplayName("Preferences Endpoint Tests")
    class PreferencesEndpointTests {

        @Test
        @DisplayName("Should get preferences")
        @WithMockUser
        void shouldGetPreferences() throws Exception {
            // Arrange
            PreferencesResponse response = PreferencesResponse.builder()
                    .responseStyle("balanced")
                    .tone("professional")
                    .showReasoning(true)
                    .build();

            when(preferencesService.getPreferences(any(), any())).thenReturn(response);

            // Act & Assert
            mockMvc.perform(get("/api/v1/organizations/{orgId}/assistant/preferences", orgId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.responseStyle").value("balanced"));
        }

        @Test
        @DisplayName("Should update preferences")
        @WithMockUser
        void shouldUpdatePreferences() throws Exception {
            // Arrange
            PreferencesRequest request = PreferencesRequest.builder()
                    .responseStyle("concise")
                    .tone("casual")
                    .build();

            PreferencesResponse response = PreferencesResponse.builder()
                    .responseStyle("concise")
                    .tone("casual")
                    .build();

            when(preferencesService.updatePreferences(any(), any(), any())).thenReturn(response);

            // Act & Assert
            mockMvc.perform(put("/api/v1/organizations/{orgId}/assistant/preferences", orgId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.responseStyle").value("concise"));
        }

        @Test
        @DisplayName("Should reset preferences")
        @WithMockUser
        void shouldResetPreferences() throws Exception {
            // Arrange
            PreferencesResponse response = PreferencesResponse.builder()
                    .responseStyle("balanced")
                    .tone("professional")
                    .build();

            when(preferencesService.resetPreferences(any(), any())).thenReturn(response);

            // Act & Assert
            mockMvc.perform(post("/api/v1/organizations/{orgId}/assistant/preferences/reset", orgId)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.responseStyle").value("balanced"));
        }
    }

    @Nested
    @DisplayName("Feedback Endpoint Tests")
    class FeedbackEndpointTests {

        @Test
        @DisplayName("Should submit feedback")
        @WithMockUser
        void shouldSubmitFeedback() throws Exception {
            // Arrange
            FeedbackRequest request = FeedbackRequest.builder()
                    .messageId(UUID.randomUUID())
                    .rating(1)
                    .build();

            doNothing().when(feedbackService).submitFeedback(any(), any(), any());

            // Act & Assert
            mockMvc.perform(post("/api/v1/organizations/{orgId}/assistant/feedback", orgId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            verify(feedbackService).submitFeedback(eq(orgId), any(), any());
        }

        @Test
        @DisplayName("Should get feedback stats")
        @WithMockUser
        void shouldGetFeedbackStats() throws Exception {
            // Arrange
            FeedbackStatsResponse response = FeedbackStatsResponse.builder()
                    .positiveCount(80)
                    .negativeCount(20)
                    .totalCount(100)
                    .positiveRate(0.8)
                    .build();

            when(feedbackService.getFeedbackStats(any())).thenReturn(response);

            // Act & Assert
            mockMvc.perform(get("/api/v1/organizations/{orgId}/assistant/feedback/stats", orgId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.positiveRate").value(0.8));
        }
    }
}
