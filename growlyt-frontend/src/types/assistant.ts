/**
 * AI Assistant Types
 */

// ============================================
// Chat Types
// ============================================

export interface ChatRequest {
  conversationId?: string;
  message: string;
  attachments?: string[];
  stream?: boolean;
  contextOverride?: string;
}

export interface ChatResponse {
  conversationId: string;
  messageId: string;
  response: ResponseContent;
  pendingAction?: PendingAction;
  tokensUsed?: number;
  responseTimeMs?: number;
  modelUsed?: string;
  createdAt: string;
}

export interface ResponseContent {
  content: string;
  contentType: 'text' | 'chart' | 'table' | 'action_request' | 'action_result';
  charts?: ChartData[];
  table?: TableData;
  suggestedActions?: SuggestedAction[];
  metadata?: Record<string, unknown>;
}

export interface ChartData {
  type: 'line' | 'bar' | 'pie' | 'area';
  title: string;
  data: Record<string, unknown>;
}

export interface TableData {
  headers: string[];
  rows: string[][];
}

export interface SuggestedAction {
  label: string;
  action: string;
  params?: Record<string, unknown>;
}

// ============================================
// Conversation Types
// ============================================

export interface Conversation {
  id: string;
  title?: string;
  summary?: string;
  messageCount: number;
  lastMessageAt?: string;
  isPinned: boolean;
  isStarred: boolean;
  status: 'active' | 'archived' | 'deleted';
  messages?: Message[];
  pendingActions?: Action[];
  createdAt: string;
  updatedAt: string;
}

export interface Message {
  id: string;
  role: 'user' | 'assistant' | 'system';
  content: string;
  contentType: 'text' | 'chart' | 'table' | 'action_request' | 'action_result';
  metadata?: Record<string, unknown>;
  tokensUsed?: number;
  modelUsed?: string;
  responseTimeMs?: number;
  feedbackRating?: number;
  feedbackType?: string;
  createdAt: string;
}

// ============================================
// Action Types
// ============================================

export interface Action {
  id: string;
  actionType: string;
  actionName: string;
  actionDescription: string;
  parameters: Record<string, unknown>;
  riskLevel: 'low' | 'medium' | 'high';
  requiresConfirmation: boolean;
  status: 'pending' | 'confirmed' | 'executing' | 'completed' | 'failed' | 'cancelled';
  result?: Record<string, unknown>;
  errorMessage?: string;
  confirmedAt?: string;
  executedAt?: string;
  completedAt?: string;
  executionTimeMs?: number;
  createdAt: string;
}

export interface PendingAction {
  id: string;
  type: string;
  name: string;
  description: string;
  parameters: Record<string, unknown>;
  riskLevel: 'low' | 'medium' | 'high';
  requiresConfirmation: boolean;
}

export interface ActionConfirmRequest {
  modifications?: Record<string, unknown>;
  reason?: string;
}

// ============================================
// Suggestion Types
// ============================================

export interface Suggestion {
  id: string;
  type: 'insight' | 'recommendation' | 'alert' | 'reminder';
  category: 'seo' | 'content' | 'leads' | 'traffic' | 'competitor';
  title: string;
  content: string;
  priority: number;
  triggerType?: string;
  suggestedActions: SuggestedAction[];
  status: 'pending' | 'shown' | 'acted' | 'dismissed';
  relatedEntityType?: string;
  relatedEntityId?: string;
  createdAt: string;
}

// ============================================
// Context Types
// ============================================

export interface ContextEntry {
  id: string;
  contextType: 'business_info' | 'preference' | 'decision' | 'outcome';
  contextKey: string;
  contextValue: string;
  confidence: number;
  source: 'user_stated' | 'inferred' | 'feedback';
  isActive: boolean;
  expiresAt?: string;
  createdAt: string;
  updatedAt: string;
}

export interface ContextRequest {
  contextType: 'business_info' | 'preference' | 'decision' | 'outcome';
  contextKey: string;
  contextValue: string;
  expiresAt?: string;
}

// ============================================
// Preferences Types
// ============================================

export interface AssistantPreferences {
  id: string;
  responseStyle: 'concise' | 'balanced' | 'detailed';
  tone: 'casual' | 'professional' | 'formal';
  autoConfirmLowRisk: boolean;
  showReasoning: boolean;
  showTokenUsage: boolean;
  preferredMetrics: string[];
  notificationTriggers: string[];
  defaultDateRange: string;
  language: string;
  updatedAt: string;
}

export interface PreferencesRequest {
  responseStyle?: 'concise' | 'balanced' | 'detailed';
  tone?: 'casual' | 'professional' | 'formal';
  autoConfirmLowRisk?: boolean;
  showReasoning?: boolean;
  showTokenUsage?: boolean;
  preferredMetrics?: string[];
  notificationTriggers?: string[];
  defaultDateRange?: string;
  language?: string;
}

// ============================================
// Feedback Types
// ============================================

export interface FeedbackRequest {
  conversationId?: string;
  messageId?: string;
  feedbackType: 'helpful' | 'not_helpful' | 'incorrect' | 'suggestion';
  rating?: number;
  comment?: string;
  correction?: string;
}

export interface FeedbackStats {
  totalFeedback: number;
  helpfulCount: number;
  notHelpfulCount: number;
  incorrectCount: number;
  suggestionCount: number;
  averageRating?: number;
  positivePercentage: number;
}

// ============================================
// SSE Event Types
// ============================================

export interface SSEStartEvent {
  conversationId: string;
  messageId: string;
}

export interface SSEChunkEvent {
  content: string;
}

export interface SSECompleteEvent {
  conversationId: string;
  messageId: string;
  tokensUsed?: number;
  responseTimeMs?: number;
  pendingAction?: PendingAction;
}

export interface SSEErrorEvent {
  code: string;
  message: string;
}

// ============================================
// Store State Types
// ============================================

export interface AssistantState {
  // Current conversation
  currentConversationId: string | null;
  currentMessages: Message[];
  isStreaming: boolean;
  streamingContent: string;

  // Conversations list
  conversations: Conversation[];
  isLoadingConversations: boolean;

  // Pending actions
  pendingActions: Action[];

  // Suggestions
  suggestions: Suggestion[];
  alerts: Suggestion[];

  // Preferences
  preferences: AssistantPreferences | null;

  // UI state
  isChatOpen: boolean;
  isSuggestionsPanelOpen: boolean;

  // Actions
  setCurrentConversation: (id: string | null) => void;
  setCurrentMessages: (messages: Message[]) => void;
  addMessage: (message: Message) => void;
  updateStreamingContent: (content: string) => void;
  setIsStreaming: (streaming: boolean) => void;
  setConversations: (conversations: Conversation[]) => void;
  setSuggestions: (suggestions: Suggestion[]) => void;
  setAlerts: (alerts: Suggestion[]) => void;
  setPendingActions: (actions: Action[]) => void;
  setPreferences: (preferences: AssistantPreferences) => void;
  toggleChat: () => void;
  toggleSuggestionsPanel: () => void;
  clearCurrentConversation: () => void;
  removeSuggestion: (id: string) => void;
}
