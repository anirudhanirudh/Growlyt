import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useCallback, useRef } from 'react';
import { assistantApi } from '@/lib/api/assistant';
import { useAssistantStore } from '@/stores/assistantStore';
import { useAuthStore } from '@/stores/authStore';
import type {
  ChatRequest,
  ChatResponse,
  Conversation,
  Action,
  ActionConfirmRequest,
  Suggestion,
  ContextRequest,
  PreferencesRequest,
  FeedbackRequest,
  Message,
  SSEStartEvent,
  SSEChunkEvent,
  SSECompleteEvent,
  SSEErrorEvent,
} from '@/types/assistant';
import { toast } from 'sonner';

// Query keys
export const assistantKeys = {
  all: ['assistant'] as const,
  conversations: (orgId: string) => [...assistantKeys.all, 'conversations', orgId] as const,
  conversation: (orgId: string, id: string) =>
    [...assistantKeys.conversations(orgId), id] as const,
  suggestions: (orgId: string) => [...assistantKeys.all, 'suggestions', orgId] as const,
  alerts: (orgId: string) => [...assistantKeys.all, 'alerts', orgId] as const,
  pendingActions: (orgId: string) => [...assistantKeys.all, 'pendingActions', orgId] as const,
  context: (orgId: string) => [...assistantKeys.all, 'context', orgId] as const,
  preferences: (orgId: string) => [...assistantKeys.all, 'preferences', orgId] as const,
  feedbackStats: (orgId: string) => [...assistantKeys.all, 'feedbackStats', orgId] as const,
};

/**
 * Hook for chat functionality with SSE streaming.
 */
export function useChat() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((state) => state.organization);
  const orgId = organization?.id;

  const {
    addMessage,
    updateStreamingContent,
    setIsStreaming,
    setCurrentConversation,
    currentConversationId,
    currentMessages,
    streamingContent,
    isStreaming,
  } = useAssistantStore();

  const abortControllerRef = useRef<AbortController | null>(null);

  /**
   * Send a message with streaming response.
   */
  const sendMessage = useCallback(
    async (message: string, conversationId?: string) => {
      if (!orgId) {
        toast.error('No organization selected');
        return;
      }

      // Add user message immediately - use getState() to avoid stale closures
      const userMessage: Message = {
        id: `temp-${Date.now()}`,
        role: 'user',
        content: message,
        contentType: 'text',
        createdAt: new Date().toISOString(),
      };
      useAssistantStore.getState().addMessage(userMessage);
      useAssistantStore.getState().setIsStreaming(true);

      const request: ChatRequest = {
        conversationId: conversationId || currentConversationId || undefined,
        message,
        stream: true,
      };

      // Use SSE streaming - access store directly in callbacks to avoid stale closures
      assistantApi.chatStream(orgId, request, {
        onStart: (event: SSEStartEvent) => {
          console.log('[useChat] onStart received:', event);
          useAssistantStore.getState().setCurrentConversation(event.conversationId);
        },
        onChunk: (event: SSEChunkEvent) => {
          console.log('[useChat] onChunk received:', event);
          console.log('[useChat] event.content:', event.content);
          useAssistantStore.getState().updateStreamingContent(event.content);
        },
        onComplete: (event: SSECompleteEvent) => {
          console.log('[useChat] onComplete received:', event);
          const store = useAssistantStore.getState();
          store.setIsStreaming(false);

          // Add assistant message
          const assistantMessage: Message = {
            id: event.messageId,
            role: 'assistant',
            content: store.streamingContent,
            contentType: 'text',
            tokensUsed: event.tokensUsed,
            responseTimeMs: event.responseTimeMs,
            createdAt: new Date().toISOString(),
          };
          store.addMessage(assistantMessage);

          // Invalidate queries
          queryClient.invalidateQueries({ queryKey: assistantKeys.conversations(orgId) });

          // Handle pending action
          if (event.pendingAction) {
            queryClient.invalidateQueries({ queryKey: assistantKeys.pendingActions(orgId) });
          }
        },
        onError: (event: SSEErrorEvent) => {
          console.log('[useChat] onError received:', event);
          useAssistantStore.getState().setIsStreaming(false);
          toast.error(event.message || 'Failed to send message');
        },
      });
    },
    [orgId, currentConversationId, queryClient]
  );

  /**
   * Cancel streaming.
   */
  const cancelStreaming = useCallback(() => {
    if (abortControllerRef.current) {
      abortControllerRef.current.abort();
      abortControllerRef.current = null;
    }
    setIsStreaming(false);
  }, [setIsStreaming]);

  /**
   * Non-streaming chat mutation.
   */
  const chatMutation = useMutation({
    mutationFn: ({ message, conversationId }: { message: string; conversationId?: string }) => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.chat(orgId, {
        message,
        conversationId,
        stream: false,
      });
    },
    onSuccess: (data) => {
      setCurrentConversation(data.conversationId);
      addMessage({
        id: data.messageId,
        role: 'assistant',
        content: data.response.content,
        contentType: data.response.contentType,
        tokensUsed: data.tokensUsed,
        responseTimeMs: data.responseTimeMs,
        modelUsed: data.modelUsed,
        createdAt: data.createdAt,
      });
      if (orgId) {
        queryClient.invalidateQueries({ queryKey: assistantKeys.conversations(orgId) });
      }
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to send message');
    },
  });

  return {
    sendMessage,
    cancelStreaming,
    chatMutation,
    currentConversationId,
    currentMessages,
    streamingContent,
    isStreaming,
  };
}

/**
 * Hook for conversations.
 */
export function useConversations(page = 0, size = 20) {
  const organization = useAuthStore((state) => state.organization);
  const orgId = organization?.id;

  return useQuery({
    queryKey: assistantKeys.conversations(orgId || ''),
    queryFn: () => assistantApi.getConversations(orgId!, page, size),
    enabled: !!orgId,
    staleTime: 1000 * 60, // 1 minute
  });
}

/**
 * Hook for a single conversation.
 */
export function useConversation(conversationId: string | null) {
  const organization = useAuthStore((state) => state.organization);
  const orgId = organization?.id;

  return useQuery({
    queryKey: assistantKeys.conversation(orgId || '', conversationId || ''),
    queryFn: async () => {
      const conversation = await assistantApi.getConversation(orgId!, conversationId!);
      // Load messages into store
      if (conversation.messages) {
        useAssistantStore.getState().setCurrentMessages(conversation.messages);
      }
      return conversation;
    },
    enabled: !!orgId && !!conversationId,
  });
}

/**
 * Hook for conversation actions.
 */
export function useConversationActions() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((state) => state.organization);
  const orgId = organization?.id;

  const deleteMutation = useMutation({
    mutationFn: (conversationId: string) => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.deleteConversation(orgId, conversationId);
    },
    onSuccess: () => {
      if (orgId) {
        queryClient.invalidateQueries({ queryKey: assistantKeys.conversations(orgId) });
      }
      toast.success('Conversation deleted');
    },
  });

  const toggleStarMutation = useMutation({
    mutationFn: (conversationId: string) => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.toggleStar(orgId, conversationId);
    },
    onSuccess: () => {
      if (orgId) {
        queryClient.invalidateQueries({ queryKey: assistantKeys.conversations(orgId) });
      }
    },
  });

  const archiveMutation = useMutation({
    mutationFn: (conversationId: string) => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.archiveConversation(orgId, conversationId);
    },
    onSuccess: () => {
      if (orgId) {
        queryClient.invalidateQueries({ queryKey: assistantKeys.conversations(orgId) });
      }
      toast.success('Conversation archived');
    },
  });

  return {
    deleteConversation: deleteMutation.mutate,
    toggleStar: toggleStarMutation.mutate,
    archiveConversation: archiveMutation.mutate,
    isDeleting: deleteMutation.isPending,
    isTogglingstar: toggleStarMutation.isPending,
    isArchiving: archiveMutation.isPending,
  };
}

/**
 * Hook for pending actions.
 */
export function usePendingActions() {
  const organization = useAuthStore((state) => state.organization);
  const orgId = organization?.id;

  return useQuery({
    queryKey: assistantKeys.pendingActions(orgId || ''),
    queryFn: () => assistantApi.getPendingActions(orgId!),
    enabled: !!orgId,
    refetchInterval: 30000, // Refresh every 30 seconds
  });
}

/**
 * Hook for action confirmations.
 */
export function useActionConfirmation() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((state) => state.organization);
  const orgId = organization?.id;

  const confirmMutation = useMutation({
    mutationFn: ({ actionId, request }: { actionId: string; request?: ActionConfirmRequest }) => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.confirmAction(orgId, actionId, request);
    },
    onSuccess: () => {
      if (orgId) {
        queryClient.invalidateQueries({ queryKey: assistantKeys.pendingActions(orgId) });
      }
      toast.success('Action confirmed and executed');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to confirm action');
    },
  });

  const cancelMutation = useMutation({
    mutationFn: (actionId: string) => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.cancelAction(orgId, actionId);
    },
    onSuccess: () => {
      if (orgId) {
        queryClient.invalidateQueries({ queryKey: assistantKeys.pendingActions(orgId) });
      }
      toast.success('Action cancelled');
    },
  });

  return {
    confirmAction: confirmMutation.mutate,
    cancelAction: cancelMutation.mutate,
    isConfirming: confirmMutation.isPending,
    isCancelling: cancelMutation.isPending,
  };
}

/**
 * Hook for suggestions.
 */
export function useSuggestions() {
  const organization = useAuthStore((state) => state.organization);
  const orgId = organization?.id;

  return useQuery({
    queryKey: assistantKeys.suggestions(orgId || ''),
    queryFn: () => assistantApi.getSuggestions(orgId!),
    enabled: !!orgId,
    refetchInterval: 60000, // Refresh every minute
  });
}

/**
 * Hook for alerts.
 */
export function useAlerts() {
  const organization = useAuthStore((state) => state.organization);
  const orgId = organization?.id;

  return useQuery({
    queryKey: assistantKeys.alerts(orgId || ''),
    queryFn: () => assistantApi.getAlerts(orgId!),
    enabled: !!orgId,
    refetchInterval: 30000, // Refresh every 30 seconds
  });
}

/**
 * Hook for suggestion actions.
 */
export function useSuggestionActions() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((state) => state.organization);
  const orgId = organization?.id;
  const removeSuggestion = useAssistantStore((state) => state.removeSuggestion);

  const actMutation = useMutation({
    mutationFn: (suggestionId: string) => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.actOnSuggestion(orgId, suggestionId);
    },
    onSuccess: (_, suggestionId) => {
      if (orgId) {
        queryClient.invalidateQueries({ queryKey: assistantKeys.suggestions(orgId) });
        queryClient.invalidateQueries({ queryKey: assistantKeys.alerts(orgId) });
      }
      removeSuggestion(suggestionId);
    },
  });

  const dismissMutation = useMutation({
    mutationFn: (suggestionId: string) => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.dismissSuggestion(orgId, suggestionId);
    },
    onSuccess: (_, suggestionId) => {
      if (orgId) {
        queryClient.invalidateQueries({ queryKey: assistantKeys.suggestions(orgId) });
        queryClient.invalidateQueries({ queryKey: assistantKeys.alerts(orgId) });
      }
      removeSuggestion(suggestionId);
    },
  });

  return {
    actOnSuggestion: actMutation.mutate,
    dismissSuggestion: dismissMutation.mutate,
    isActing: actMutation.isPending,
    isDismissing: dismissMutation.isPending,
  };
}

/**
 * Hook for preferences.
 */
export function usePreferences() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((state) => state.organization);
  const orgId = organization?.id;
  const setPreferences = useAssistantStore((state) => state.setPreferences);

  const query = useQuery({
    queryKey: assistantKeys.preferences(orgId || ''),
    queryFn: async () => {
      const prefs = await assistantApi.getPreferences(orgId!);
      setPreferences(prefs);
      return prefs;
    },
    enabled: !!orgId,
  });

  const updateMutation = useMutation({
    mutationFn: (request: PreferencesRequest) => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.updatePreferences(orgId, request);
    },
    onSuccess: (data) => {
      setPreferences(data);
      if (orgId) {
        queryClient.invalidateQueries({ queryKey: assistantKeys.preferences(orgId) });
      }
      toast.success('Preferences updated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update preferences');
    },
  });

  const resetMutation = useMutation({
    mutationFn: () => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.resetPreferences(orgId);
    },
    onSuccess: (data) => {
      setPreferences(data);
      if (orgId) {
        queryClient.invalidateQueries({ queryKey: assistantKeys.preferences(orgId) });
      }
      toast.success('Preferences reset to defaults');
    },
  });

  return {
    preferences: query.data,
    isLoading: query.isLoading,
    updatePreferences: updateMutation.mutate,
    resetPreferences: resetMutation.mutate,
    isUpdating: updateMutation.isPending,
    isResetting: resetMutation.isPending,
  };
}

/**
 * Hook for feedback.
 */
export function useFeedback() {
  const organization = useAuthStore((state) => state.organization);
  const orgId = organization?.id;

  const submitMutation = useMutation({
    mutationFn: (request: FeedbackRequest) => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.submitFeedback(orgId, request);
    },
    onSuccess: () => {
      toast.success('Thank you for your feedback!');
    },
  });

  const statsQuery = useQuery({
    queryKey: assistantKeys.feedbackStats(orgId || ''),
    queryFn: () => assistantApi.getFeedbackStats(orgId!),
    enabled: !!orgId,
  });

  return {
    submitFeedback: submitMutation.mutate,
    isSubmitting: submitMutation.isPending,
    stats: statsQuery.data,
    isLoadingStats: statsQuery.isLoading,
  };
}

/**
 * Hook for context management.
 */
export function useContext() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((state) => state.organization);
  const orgId = organization?.id;

  const query = useQuery({
    queryKey: assistantKeys.context(orgId || ''),
    queryFn: () => assistantApi.getContext(orgId!),
    enabled: !!orgId,
  });

  const addMutation = useMutation({
    mutationFn: (request: ContextRequest) => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.addContext(orgId, request);
    },
    onSuccess: () => {
      if (orgId) {
        queryClient.invalidateQueries({ queryKey: assistantKeys.context(orgId) });
      }
      toast.success('Context added');
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (contextId: string) => {
      if (!orgId) throw new Error('No organization');
      return assistantApi.deleteContext(orgId, contextId);
    },
    onSuccess: () => {
      if (orgId) {
        queryClient.invalidateQueries({ queryKey: assistantKeys.context(orgId) });
      }
      toast.success('Context deleted');
    },
  });

  return {
    context: query.data,
    isLoading: query.isLoading,
    addContext: addMutation.mutate,
    deleteContext: deleteMutation.mutate,
    isAdding: addMutation.isPending,
    isDeleting: deleteMutation.isPending,
  };
}
