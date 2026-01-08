import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';
import type {
  AssistantState,
  Message,
  Conversation,
  Suggestion,
  Action,
  AssistantPreferences,
} from '@/types/assistant';

/**
 * Zustand store for AI Assistant state management.
 */
export const useAssistantStore = create<AssistantState>()(
  persist(
    (set, get) => ({
      // Initial state
      currentConversationId: null,
      currentMessages: [],
      isStreaming: false,
      streamingContent: '',
      conversations: [],
      isLoadingConversations: false,
      pendingActions: [],
      suggestions: [],
      alerts: [],
      preferences: null,
      isChatOpen: false,
      isSuggestionsPanelOpen: true,

      // Actions
      setCurrentConversation: (id: string | null) =>
        set({ currentConversationId: id, currentMessages: [], streamingContent: '' }),

      setCurrentMessages: (messages: Message[]) =>
        set({ currentMessages: messages }),

      addMessage: (message: Message) =>
        set((state) => ({
          currentMessages: [...state.currentMessages, message],
        })),

      updateStreamingContent: (content: string) => {
        console.log('[Store] updateStreamingContent called with:', content);
        set((state) => {
          const newContent = state.streamingContent + content;
          console.log('[Store] New streamingContent:', newContent);
          return { streamingContent: newContent };
        });
      },

      setIsStreaming: (streaming: boolean) =>
        set({
          isStreaming: streaming,
          streamingContent: streaming ? '' : get().streamingContent,
        }),

      setConversations: (conversations: Conversation[]) =>
        set({ conversations }),

      setSuggestions: (suggestions: Suggestion[]) =>
        set({ suggestions }),

      setAlerts: (alerts: Suggestion[]) =>
        set({ alerts }),

      setPendingActions: (actions: Action[]) =>
        set({ pendingActions: actions }),

      setPreferences: (preferences: AssistantPreferences) =>
        set({ preferences }),

      toggleChat: () =>
        set((state) => ({ isChatOpen: !state.isChatOpen })),

      toggleSuggestionsPanel: () =>
        set((state) => ({ isSuggestionsPanelOpen: !state.isSuggestionsPanelOpen })),

      clearCurrentConversation: () =>
        set({
          currentConversationId: null,
          currentMessages: [],
          streamingContent: '',
        }),

      removeSuggestion: (id: string) =>
        set((state) => ({
          suggestions: state.suggestions.filter((s) => s.id !== id),
          alerts: state.alerts.filter((a) => a.id !== id),
        })),
    }),
    {
      name: 'growlyt-assistant-storage',
      storage: createJSONStorage(() => localStorage),
      partialize: (state) => ({
        preferences: state.preferences,
        isSuggestionsPanelOpen: state.isSuggestionsPanelOpen,
      }),
    }
  )
);

// Selectors
export const selectCurrentConversation = (state: AssistantState) => state.currentConversationId;
export const selectCurrentMessages = (state: AssistantState) => state.currentMessages;
export const selectIsStreaming = (state: AssistantState) => state.isStreaming;
export const selectStreamingContent = (state: AssistantState) => state.streamingContent;
export const selectConversations = (state: AssistantState) => state.conversations;
export const selectPendingActions = (state: AssistantState) => state.pendingActions;
export const selectSuggestions = (state: AssistantState) => state.suggestions;
export const selectAlerts = (state: AssistantState) => state.alerts;
export const selectPreferences = (state: AssistantState) => state.preferences;
export const selectIsChatOpen = (state: AssistantState) => state.isChatOpen;
export const selectIsSuggestionsPanelOpen = (state: AssistantState) => state.isSuggestionsPanelOpen;
