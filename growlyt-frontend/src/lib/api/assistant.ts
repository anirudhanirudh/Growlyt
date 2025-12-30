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

    fetch(url, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify(request),
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }
        if (!response.body) {
          throw new Error('No response body');
        }

        const reader = response.body.getReader();
        const decoder = new TextDecoder();
        let buffer = '';

        function processChunk(chunk: string) {
          buffer += chunk;
          const lines = buffer.split('\n');
          buffer = lines.pop() || '';

          for (const line of lines) {
            if (line.startsWith('event: ')) {
              const eventType = line.slice(7).trim();
              continue;
            }
            if (line.startsWith('data: ')) {
              try {
                const data = JSON.parse(line.slice(6));

                // Determine event type from data structure
                if (data.conversationId && data.messageId && !data.tokensUsed) {
                  callbacks.onStart?.(data as SSEStartEvent);
                } else if (data.content !== undefined) {
                  callbacks.onChunk?.(data as SSEChunkEvent);
                } else if (data.tokensUsed !== undefined || data.responseTimeMs !== undefined) {
                  callbacks.onComplete?.(data as SSECompleteEvent);
                }
              } catch (e) {
                console.error('Error parsing SSE data:', e);
              }
            }
          }
        }

        function readStream(): Promise<void> {
          return reader.read().then(({ done, value }) => {
            if (done) {
              if (buffer) {
                processChunk(buffer);
              }
              return;
            }
            processChunk(decoder.decode(value, { stream: true }));
            return readStream();
          });
        }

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
