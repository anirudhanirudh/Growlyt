package com.growlyt.module.assistant.controller;

import com.growlyt.common.dto.ApiResponse;
import com.growlyt.common.dto.PagedResponse;
import com.growlyt.module.assistant.dto.*;
import com.growlyt.module.assistant.service.*;
import com.growlyt.module.auth.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for AI Marketing Assistant.
 * Provides chat, actions, suggestions, and preferences management.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/organizations/{orgId}/assistant")
@RequiredArgsConstructor
@Tag(name = "AI Assistant", description = "AI Marketing Assistant APIs")
public class AssistantController {

    private final AIChatEngineService chatService;
    private final AIFunctionCallingService functionService;
    private final AIContextMemoryService contextService;
    private final ProactiveSuggestionsService suggestionService;
    private final AIFeedbackService feedbackService;
    private final AssistantPreferencesService preferencesService;

    // ============================================
    // Chat Endpoints
    // ============================================

    /**
     * Send a chat message with streaming response.
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Send chat message (streaming)", description = "Send a message and receive streaming response via SSE")
    public SseEmitter chatStream(
            @PathVariable UUID orgId,
            @Valid @RequestBody ChatRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        log.info("Streaming chat request from user: {} for org: {}", principal.getUserId(), orgId);
        return chatService.processMessageStreaming(orgId, principal.getUserId(), request);
    }

    /**
     * Send a chat message with complete response.
     */
    @PostMapping("/chat")
    @Operation(summary = "Send chat message", description = "Send a message and receive complete response")
    public ResponseEntity<ApiResponse<ChatResponse>> chat(
            @PathVariable UUID orgId,
            @Valid @RequestBody ChatRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        log.info("Chat request from user: {} for org: {}", principal.getUserId(), orgId);
        ChatResponse response = chatService.processMessage(orgId, principal.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // ============================================
    // Conversation Endpoints
    // ============================================

    /**
     * Get conversations for the current user.
     */
    @GetMapping("/conversations")
    @Operation(summary = "Get conversations", description = "Get list of user's conversations")
    public ResponseEntity<ApiResponse<Page<ConversationResponse>>> getConversations(
            @PathVariable UUID orgId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ConversationResponse> conversations = chatService.getConversations(
                orgId, principal.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(conversations));
    }

    /**
     * Get a specific conversation with messages.
     */
    @GetMapping("/conversations/{conversationId}")
    @Operation(summary = "Get conversation", description = "Get conversation with all messages")
    public ResponseEntity<ApiResponse<ConversationResponse>> getConversation(
            @PathVariable UUID orgId,
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal UserPrincipal principal) {

        ConversationResponse conversation = chatService.getConversation(
                orgId, principal.getUserId(), conversationId);
        return ResponseEntity.ok(ApiResponse.success(conversation));
    }

    /**
     * Delete a conversation.
     */
    @DeleteMapping("/conversations/{conversationId}")
    @Operation(summary = "Delete conversation", description = "Delete a conversation")
    public ResponseEntity<ApiResponse<Void>> deleteConversation(
            @PathVariable UUID orgId,
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal UserPrincipal principal) {

        chatService.deleteConversation(orgId, principal.getUserId(), conversationId);
        return ResponseEntity.ok(ApiResponse.success("Conversation deleted"));
    }

    /**
     * Toggle star on a conversation.
     */
    @PostMapping("/conversations/{conversationId}/star")
    @Operation(summary = "Toggle star", description = "Star or unstar a conversation")
    public ResponseEntity<ApiResponse<ConversationResponse>> toggleStar(
            @PathVariable UUID orgId,
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal UserPrincipal principal) {

        ConversationResponse conversation = chatService.toggleStar(
                orgId, principal.getUserId(), conversationId);
        return ResponseEntity.ok(ApiResponse.success(conversation));
    }

    /**
     * Archive a conversation.
     */
    @PostMapping("/conversations/{conversationId}/archive")
    @Operation(summary = "Archive conversation", description = "Archive a conversation")
    public ResponseEntity<ApiResponse<ConversationResponse>> archiveConversation(
            @PathVariable UUID orgId,
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal UserPrincipal principal) {

        ConversationResponse conversation = chatService.archiveConversation(
                orgId, principal.getUserId(), conversationId);
        return ResponseEntity.ok(ApiResponse.success(conversation));
    }

    /**
     * Search conversations.
     */
    @GetMapping("/conversations/search")
    @Operation(summary = "Search conversations", description = "Search conversations by title")
    public ResponseEntity<ApiResponse<Page<ConversationResponse>>> searchConversations(
            @PathVariable UUID orgId,
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ConversationResponse> results = chatService.searchConversations(
                principal.getUserId(), query, pageable);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    // ============================================
    // Action Endpoints
    // ============================================

    /**
     * Confirm an action.
     */
    @PostMapping("/actions/{actionId}/confirm")
    @Operation(summary = "Confirm action", description = "Confirm a pending action")
    public ResponseEntity<ApiResponse<ActionResponse>> confirmAction(
            @PathVariable UUID orgId,
            @PathVariable UUID actionId,
            @RequestBody(required = false) ActionConfirmRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        ActionResponse action = functionService.confirmAction(
                orgId, actionId, principal.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(action));
    }

    /**
     * Cancel an action.
     */
    @PostMapping("/actions/{actionId}/cancel")
    @Operation(summary = "Cancel action", description = "Cancel a pending action")
    public ResponseEntity<ApiResponse<ActionResponse>> cancelAction(
            @PathVariable UUID orgId,
            @PathVariable UUID actionId) {

        ActionResponse action = functionService.cancelAction(orgId, actionId);
        return ResponseEntity.ok(ApiResponse.success(action));
    }

    /**
     * Get pending actions.
     */
    @GetMapping("/actions/pending")
    @Operation(summary = "Get pending actions", description = "Get all actions awaiting confirmation")
    public ResponseEntity<ApiResponse<List<ActionResponse>>> getPendingActions(
            @PathVariable UUID orgId) {

        List<ActionResponse> actions = functionService.getActionsAwaitingConfirmation(orgId);
        return ResponseEntity.ok(ApiResponse.success(actions));
    }

    // ============================================
    // Suggestion Endpoints
    // ============================================

    /**
     * Get pending suggestions.
     */
    @GetMapping("/suggestions")
    @Operation(summary = "Get suggestions", description = "Get pending AI suggestions")
    public ResponseEntity<ApiResponse<List<SuggestionResponse>>> getSuggestions(
            @PathVariable UUID orgId) {

        List<SuggestionResponse> suggestions = suggestionService.getPendingSuggestions(orgId);
        return ResponseEntity.ok(ApiResponse.success(suggestions));
    }

    /**
     * Get high priority alerts.
     */
    @GetMapping("/suggestions/alerts")
    @Operation(summary = "Get alerts", description = "Get high priority alerts")
    public ResponseEntity<ApiResponse<List<SuggestionResponse>>> getAlerts(
            @PathVariable UUID orgId) {

        List<SuggestionResponse> alerts = suggestionService.getHighPriorityAlerts(orgId);
        return ResponseEntity.ok(ApiResponse.success(alerts));
    }

    /**
     * Mark suggestion as acted upon.
     */
    @PostMapping("/suggestions/{suggestionId}/act")
    @Operation(summary = "Act on suggestion", description = "Mark a suggestion as acted upon")
    public ResponseEntity<ApiResponse<SuggestionResponse>> actOnSuggestion(
            @PathVariable UUID orgId,
            @PathVariable UUID suggestionId) {

        SuggestionResponse suggestion = suggestionService.markAsActed(orgId, suggestionId);
        return ResponseEntity.ok(ApiResponse.success(suggestion));
    }

    /**
     * Dismiss a suggestion.
     */
    @PostMapping("/suggestions/{suggestionId}/dismiss")
    @Operation(summary = "Dismiss suggestion", description = "Dismiss a suggestion")
    public ResponseEntity<ApiResponse<SuggestionResponse>> dismissSuggestion(
            @PathVariable UUID orgId,
            @PathVariable UUID suggestionId,
            @AuthenticationPrincipal UserPrincipal principal) {

        SuggestionResponse suggestion = suggestionService.dismissSuggestion(
                orgId, suggestionId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(suggestion));
    }

    // ============================================
    // Context Endpoints
    // ============================================

    /**
     * Get active context.
     */
    @GetMapping("/context")
    @Operation(summary = "Get context", description = "Get all active business context")
    public ResponseEntity<ApiResponse<List<ContextResponse>>> getContext(
            @PathVariable UUID orgId) {

        List<ContextResponse> context = contextService.getActiveContext(orgId);
        return ResponseEntity.ok(ApiResponse.success(context));
    }

    /**
     * Add context.
     */
    @PostMapping("/context")
    @Operation(summary = "Add context", description = "Add or update business context")
    public ResponseEntity<ApiResponse<ContextResponse>> addContext(
            @PathVariable UUID orgId,
            @Valid @RequestBody ContextRequest request) {

        ContextResponse context = contextService.addContext(orgId, request);
        return ResponseEntity.ok(ApiResponse.success(context));
    }

    /**
     * Delete context.
     */
    @DeleteMapping("/context/{contextId}")
    @Operation(summary = "Delete context", description = "Delete a context entry")
    public ResponseEntity<ApiResponse<Void>> deleteContext(
            @PathVariable UUID orgId,
            @PathVariable UUID contextId) {

        contextService.deleteContext(orgId, contextId);
        return ResponseEntity.ok(ApiResponse.success("Context deleted"));
    }

    // ============================================
    // Feedback Endpoints
    // ============================================

    /**
     * Submit feedback.
     */
    @PostMapping("/feedback")
    @Operation(summary = "Submit feedback", description = "Submit feedback for a message")
    public ResponseEntity<ApiResponse<Void>> submitFeedback(
            @PathVariable UUID orgId,
            @Valid @RequestBody FeedbackRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        feedbackService.submitFeedback(orgId, principal.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success("Feedback submitted"));
    }

    /**
     * Get feedback statistics.
     */
    @GetMapping("/feedback/stats")
    @Operation(summary = "Get feedback stats", description = "Get feedback statistics")
    public ResponseEntity<ApiResponse<FeedbackStatsResponse>> getFeedbackStats(
            @PathVariable UUID orgId) {

        FeedbackStatsResponse stats = feedbackService.getFeedbackStats(orgId);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    // ============================================
    // Preferences Endpoints
    // ============================================

    /**
     * Get user preferences.
     */
    @GetMapping("/preferences")
    @Operation(summary = "Get preferences", description = "Get AI assistant preferences")
    public ResponseEntity<ApiResponse<PreferencesResponse>> getPreferences(
            @PathVariable UUID orgId,
            @AuthenticationPrincipal UserPrincipal principal) {

        PreferencesResponse preferences = preferencesService.getPreferences(
                principal.getUserId(), orgId);
        return ResponseEntity.ok(ApiResponse.success(preferences));
    }

    /**
     * Update user preferences.
     */
    @PutMapping("/preferences")
    @Operation(summary = "Update preferences", description = "Update AI assistant preferences")
    public ResponseEntity<ApiResponse<PreferencesResponse>> updatePreferences(
            @PathVariable UUID orgId,
            @Valid @RequestBody PreferencesRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        PreferencesResponse preferences = preferencesService.updatePreferences(
                principal.getUserId(), orgId, request);
        return ResponseEntity.ok(ApiResponse.success(preferences));
    }

    /**
     * Reset preferences to defaults.
     */
    @PostMapping("/preferences/reset")
    @Operation(summary = "Reset preferences", description = "Reset preferences to defaults")
    public ResponseEntity<ApiResponse<PreferencesResponse>> resetPreferences(
            @PathVariable UUID orgId,
            @AuthenticationPrincipal UserPrincipal principal) {

        PreferencesResponse preferences = preferencesService.resetPreferences(
                principal.getUserId(), orgId);
        return ResponseEntity.ok(ApiResponse.success(preferences));
    }
}
