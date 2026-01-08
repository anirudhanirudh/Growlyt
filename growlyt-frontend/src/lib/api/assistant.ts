import { api, apiClient } from './client';
import type {
  ChatRequest,
  ChatResponse,
  Conversation,
  Action,
  ActionConfirmRequest,
  Suggestion,
  ContextEntry,
  ContextRequest,
  AssistantPreferences,
  PreferencesRequest,
  FeedbackRequest,
  FeedbackStats,
  SSEStartEvent,
  SSEChunkEvent,
  SSECompleteEvent,
  SSEErrorEvent,
} from '@/types/assistant';
import type { PagedResponse } from '@/types/api';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

/**
 * Get auth token from localStorage.
 */
function getAuthToken(): string | null {
  if (typeof window === 'undefined') return null;
  const authStorage = localStorage.getItem('growlyt-auth-storage');
  if (authStorage) {
    try {
      const { state } = JSON.parse(authStorage);
      return state?.accessToken || null;
    } catch {
      return null;
    }
  }
  return null;
}

/**
 * AI Assistant API service.
 */
export const assistantApi = {
  // ============================================
  // Chat Endpoints
  // ============================================

  /**
   * Send a chat message (non-streaming).
   */
  chat: async (orgId: string, request: ChatRequest): Promise<ChatResponse> => {
    return api.post<ChatResponse>(`/organizations/${orgId}/assistant/chat`, request);
  },

  /**
   * Send a chat message with SSE streaming.
   */
  chatStream: (
    orgId: string,
    request: ChatRequest,
    callbacks: {
      onStart?: (event: SSEStartEvent) => void;
      onChunk?: (event: SSEChunkEvent) => void;
      onComplete?: (event: SSECompleteEvent) => void;
      onError?: (event: SSEErrorEvent) => void;
    }
  ): EventSource | null => {
    const token = getAuthToken();
    if (!token) {
      callbacks.onError?.({ code: 'AUTH_ERROR', message: 'Not authenticated' });
      return null;
    }

    // Create EventSource for SSE
    // Note: EventSource doesn't support POST directly, so we use fetch with ReadableStream
    const url = `${API_BASE_URL}/api/v1/organizations/${orgId}/assistant/chat/stream`;

    console.log('[SSE] Starting fetch to:', url);
    fetch(url, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify(request),
    })
      .then((response) => {
        console.log('[SSE] Response received, status:', response.status);
        console.log('[SSE] Response headers:', response.headers.get('content-type'));
        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }
        if (!response.body) {
          throw new Error('No response body');
        }

        const reader = response.body.getReader();
        const decoder = new TextDecoder();
        let buffer = '';
        let currentEventType = '';

        function processChunk(chunk: string) {
          console.log('[SSE] Raw chunk received:', JSON.stringify(chunk));
          buffer += chunk;
          const lines = buffer.split('\n');
          buffer = lines.pop() || '';
          console.log('[SSE] Lines to process:', lines.length, 'Buffer remaining:', buffer.length);

          for (const line of lines) {
            console.log('[SSE] Processing line:', JSON.stringify(line));
            // Handle both "event:" and "event: " (with or without space)
            if (line.startsWith('event:')) {
              currentEventType = line.slice(6).trim();
              console.log('[SSE] Set event type to:', currentEventType);
              continue;
            }
            // Handle both "data:" and "data: " (with or without space)
            if (line.startsWith('data:')) {
              try {
                const jsonStr = line.slice(5).trim();
                console.log('[SSE] Parsing JSON:', jsonStr);
                const data = JSON.parse(jsonStr);

                // Use the event type from the event: line
                console.log('[SSE] Event type:', currentEventType, 'Data:', data);
                switch (currentEventType) {
                  case 'start':
                    console.log('[SSE] Calling onStart');
                    callbacks.onStart?.(data as SSEStartEvent);
                    break;
                  case 'chunk':
                    console.log('[SSE] Calling onChunk with content:', data.content);
                    callbacks.onChunk?.(data as SSEChunkEvent);
                    break;
                  case 'complete':
                    console.log('[SSE] Calling onComplete');
                    callbacks.onComplete?.(data as SSECompleteEvent);
                    break;
                  case 'error':
                    console.log('[SSE] Calling onError');
                    callbacks.onError?.(data as SSEErrorEvent);
                    break;
                  default:
                    console.log('[SSE] Unknown event type, using fallback logic');
                    // Fallback: determine event type from data structure
                    if (data.conversationId && data.messageId && !data.tokensUsed && !data.content) {
                      callbacks.onStart?.(data as SSEStartEvent);
                    } else if (data.content !== undefined && !data.tokensUsed) {
                      callbacks.onChunk?.(data as SSEChunkEvent);
                    } else if (data.tokensUsed !== undefined || data.responseTimeMs !== undefined) {
                      callbacks.onComplete?.(data as SSECompleteEvent);
                    }
                }
                // Reset event type after processing
                currentEventType = '';
              } catch (e) {
                console.error('[SSE] Error parsing SSE data:', e, 'Line was:', line);
              }
            }
          }
        }

        function readStream(): Promise<void> {
          return reader.read().then(({ done, value }) => {
            console.log('[SSE] readStream called, done:', done, 'value length:', value?.length);
            if (done) {
              console.log('[SSE] Stream done, processing remaining buffer:', buffer);
              if (buffer) {
                processChunk(buffer);
              }
              return;
            }
            const decoded = decoder.decode(value, { stream: true });
            console.log('[SSE] Decoded value:', decoded);
            processChunk(decoded);
            return readStream();
          });
        }

        console.log('[SSE] Starting to read stream');
        return readStream();
      })
      .catch((error) => {
        callbacks.onError?.({
          code: 'STREAM_ERROR',
          message: error.message || 'Stream connection failed',
        });
      });

    // Return null since we're using fetch instead of EventSource
    return null;
  },

  // ============================================
  // Conversation Endpoints
  // ============================================

  /**
   * Get conversations list.
   */
  getConversations: async (
    orgId: string,
    page = 0,
    size = 20
  ): Promise<PagedResponse<Conversation>> => {
    return api.get<PagedResponse<Conversation>>(
      `/organizations/${orgId}/assistant/conversations?page=${page}&size=${size}`
    );
  },

  /**
   * Get a conversation with messages.
   */
  getConversation: async (orgId: string, conversationId: string): Promise<Conversation> => {
    return api.get<Conversation>(`/organizations/${orgId}/assistant/conversations/${conversationId}`);
  },

  /**
   * Delete a conversation.
   */
  deleteConversation: async (orgId: string, conversationId: string): Promise<void> => {
    await api.delete(`/organizations/${orgId}/assistant/conversations/${conversationId}`);
  },

  /**
   * Toggle star on a conversation.
   */
  toggleStar: async (orgId: string, conversationId: string): Promise<Conversation> => {
    return api.post<Conversation>(
      `/organizations/${orgId}/assistant/conversations/${conversationId}/star`
    );
  },

  /**
   * Archive a conversation.
   */
  archiveConversation: async (orgId: string, conversationId: string): Promise<Conversation> => {
    return api.post<Conversation>(
      `/organizations/${orgId}/assistant/conversations/${conversationId}/archive`
    );
  },

  /**
   * Search conversations.
   */
  searchConversations: async (
    orgId: string,
    query: string,
    page = 0,
    size = 20
  ): Promise<PagedResponse<Conversation>> => {
    return api.get<PagedResponse<Conversation>>(
      `/organizations/${orgId}/assistant/conversations/search?query=${encodeURIComponent(query)}&page=${page}&size=${size}`
    );
  },

  // ============================================
  // Action Endpoints
  // ============================================

  /**
   * Get pending actions.
   */
  getPendingActions: async (orgId: string): Promise<Action[]> => {
    return api.get<Action[]>(`/organizations/${orgId}/assistant/actions/pending`);
  },

  /**
   * Confirm an action.
   */
  confirmAction: async (
    orgId: string,
    actionId: string,
    request?: ActionConfirmRequest
  ): Promise<Action> => {
    return api.post<Action>(`/organizations/${orgId}/assistant/actions/${actionId}/confirm`, request);
  },

  /**
   * Cancel an action.
   */
  cancelAction: async (orgId: string, actionId: string): Promise<Action> => {
    return api.post<Action>(`/organizations/${orgId}/assistant/actions/${actionId}/cancel`);
  },

  // ============================================
  // Suggestion Endpoints
  // ============================================

  /**
   * Get pending suggestions.
   */
  getSuggestions: async (orgId: string): Promise<Suggestion[]> => {
    return api.get<Suggestion[]>(`/organizations/${orgId}/assistant/suggestions`);
  },

  /**
   * Get high priority alerts.
   */
  getAlerts: async (orgId: string): Promise<Suggestion[]> => {
    return api.get<Suggestion[]>(`/organizations/${orgId}/assistant/suggestions/alerts`);
  },

  /**
   * Act on a suggestion.
   */
  actOnSuggestion: async (orgId: string, suggestionId: string): Promise<Suggestion> => {
    return api.post<Suggestion>(`/organizations/${orgId}/assistant/suggestions/${suggestionId}/act`);
  },

  /**
   * Dismiss a suggestion.
   */
  dismissSuggestion: async (orgId: string, suggestionId: string): Promise<Suggestion> => {
    return api.post<Suggestion>(`/organizations/${orgId}/assistant/suggestions/${suggestionId}/dismiss`);
  },

  // ============================================
  // Context Endpoints
  // ============================================

  /**
   * Get active context.
   */
  getContext: async (orgId: string): Promise<ContextEntry[]> => {
    return api.get<ContextEntry[]>(`/organizations/${orgId}/assistant/context`);
  },

  /**
   * Add context.
   */
  addContext: async (orgId: string, request: ContextRequest): Promise<ContextEntry> => {
    return api.post<ContextEntry>(`/organizations/${orgId}/assistant/context`, request);
  },

  /**
   * Delete context.
   */
  deleteContext: async (orgId: string, contextId: string): Promise<void> => {
    await api.delete(`/organizations/${orgId}/assistant/context/${contextId}`);
  },

  // ============================================
  // Feedback Endpoints
  // ============================================

  /**
   * Submit feedback.
   */
  submitFeedback: async (orgId: string, request: FeedbackRequest): Promise<void> => {
    await api.post(`/organizations/${orgId}/assistant/feedback`, request);
  },

  /**
   * Get feedback stats.
   */
  getFeedbackStats: async (orgId: string): Promise<FeedbackStats> => {
    return api.get<FeedbackStats>(`/organizations/${orgId}/assistant/feedback/stats`);
  },

  // ============================================
  // Preferences Endpoints
  // ============================================

  /**
   * Get preferences.
   */
  getPreferences: async (orgId: string): Promise<AssistantPreferences> => {
    return api.get<AssistantPreferences>(`/organizations/${orgId}/assistant/preferences`);
  },

  /**
   * Update preferences.
   */
  updatePreferences: async (
    orgId: string,
    request: PreferencesRequest
  ): Promise<AssistantPreferences> => {
    return api.put<AssistantPreferences>(`/organizations/${orgId}/assistant/preferences`, request);
  },

  /**
   * Reset preferences.
   */
  resetPreferences: async (orgId: string): Promise<AssistantPreferences> => {
    return api.post<AssistantPreferences>(`/organizations/${orgId}/assistant/preferences/reset`);
  },
};

export default assistantApi;
