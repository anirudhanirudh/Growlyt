'use client';

import { useState, useRef, useEffect, useCallback, useMemo } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Send,
  Plus,
  MessageSquare,
  Star,
  Archive,
  Trash2,
  MoreVertical,
  Loader2,
  ThumbsUp,
  ThumbsDown,
  Sparkles,
  Settings,
  History,
  ChevronLeft,
  ChevronRight,
  Search,
  X,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Skeleton } from '@/components/ui/skeleton';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { cn } from '@/lib/utils';
import { useChat, useConversations, useConversation, useConversationActions, useFeedback } from '@/hooks/assistant';
import { useAssistantStore } from '@/stores/assistantStore';
import { ActionConfirmationModal } from '@/components/assistant/ActionConfirmationModal';
import { SuggestionsPanel } from '@/components/assistant/SuggestionsPanel';
import Link from 'next/link';
import type { Message, Conversation, FeedbackRequest } from '@/types/assistant';
import ReactMarkdown from 'react-markdown';

/**
 * AI Marketing Assistant Chat Interface
 */
export default function AssistantPage() {
  const [mounted, setMounted] = useState(false);
  const [inputValue, setInputValue] = useState('');
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const inputRef = useRef<HTMLInputElement>(null);

  // Prevent hydration mismatch
  useEffect(() => {
    setMounted(true);
  }, []);

  const {
    sendMessage,
    currentConversationId,
    currentMessages,
    streamingContent,
    isStreaming,
  } = useChat();

  const { data: conversationsData, isLoading: isLoadingConversations } = useConversations();
  const { isLoading: isLoadingConversation } = useConversation(currentConversationId);
  const { deleteConversation, toggleStar, archiveConversation } = useConversationActions();
  const { submitFeedback } = useFeedback();
  const clearCurrentConversation = useAssistantStore((state) => state.clearCurrentConversation);

  // Debug logging for streaming content
  useEffect(() => {
    console.log('[AssistantPage] isStreaming:', isStreaming, 'streamingContent:', streamingContent);
  }, [isStreaming, streamingContent]);

  // Scroll to bottom on new messages
  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [currentMessages, streamingContent]);

  // Handle send message
  const handleSend = useCallback(() => {
    if (!inputValue.trim() || isStreaming) return;
    sendMessage(inputValue.trim());
    setInputValue('');
  }, [inputValue, isStreaming, sendMessage]);

  // Handle keyboard shortcuts
  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  };

  // Handle feedback
  const handleFeedback = (messageId: string, type: 'helpful' | 'not_helpful') => {
    const request: FeedbackRequest = {
      messageId,
      conversationId: currentConversationId || undefined,
      feedbackType: type,
    };
    submitFeedback(request);
  };

  // Start new conversation
  const handleNewConversation = () => {
    clearCurrentConversation();
    inputRef.current?.focus();
  };

  // Filter conversations
  const conversations = conversationsData?.content || [];
  const filteredConversations = searchQuery
    ? conversations.filter((c) =>
        c.title?.toLowerCase().includes(searchQuery.toLowerCase())
      )
    : conversations;

  // Show loading skeleton until mounted to prevent hydration mismatch
  if (!mounted) {
    return (
      <div className="flex h-[calc(100vh-64px)] bg-background">
        <div className="w-[280px] border-r bg-muted/30" />
        <div className="flex-1 flex items-center justify-center">
          <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
        </div>
      </div>
    );
  }

  return (
    <div className="flex h-[calc(100vh-64px)] bg-background">
      {/* Sidebar */}
      <AnimatePresence>
        {sidebarOpen && (
          <motion.aside
            initial={{ width: 0, opacity: 0 }}
            animate={{ width: 280, opacity: 1 }}
            exit={{ width: 0, opacity: 0 }}
            transition={{ duration: 0.2 }}
            className="border-r bg-muted/30 flex flex-col overflow-hidden"
          >
            <div className="p-4 space-y-4">
              <Button
                onClick={handleNewConversation}
                className="w-full gap-2"
                variant="default"
              >
                <Plus className="h-4 w-4" />
                New Conversation
              </Button>

              <div className="relative">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                <Input
                  placeholder="Search conversations..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  className="pl-9"
                />
                {searchQuery && (
                  <button
                    onClick={() => setSearchQuery('')}
                    className="absolute right-3 top-1/2 -translate-y-1/2"
                  >
                    <X className="h-4 w-4 text-muted-foreground hover:text-foreground" />
                  </button>
                )}
              </div>
            </div>

            <div className="flex-1 overflow-auto px-2 pb-4">
              {isLoadingConversations ? (
                <div className="space-y-2 p-2">
                  {[...Array(5)].map((_, i) => (
                    <Skeleton key={i} className="h-14 w-full" />
                  ))}
                </div>
              ) : filteredConversations.length === 0 ? (
                <div className="p-4 text-center text-muted-foreground text-sm">
                  {searchQuery ? 'No conversations found' : 'No conversations yet'}
                </div>
              ) : (
                <div className="space-y-1">
                  {filteredConversations.map((conversation) => (
                    <ConversationItem
                      key={conversation.id}
                      conversation={conversation}
                      isActive={conversation.id === currentConversationId}
                      onDelete={() => deleteConversation(conversation.id)}
                      onToggleStar={() => toggleStar(conversation.id)}
                      onArchive={() => archiveConversation(conversation.id)}
                    />
                  ))}
                </div>
              )}
            </div>

            <div className="border-t p-2 space-y-1">
              <Link href="/assistant/history">
                <Button variant="ghost" className="w-full justify-start gap-2">
                  <History className="h-4 w-4" />
                  View History
                </Button>
              </Link>
              <Link href="/assistant/settings">
                <Button variant="ghost" className="w-full justify-start gap-2">
                  <Settings className="h-4 w-4" />
                  Preferences
                </Button>
              </Link>
            </div>
          </motion.aside>
        )}
      </AnimatePresence>

      {/* Toggle sidebar button */}
      <button
        onClick={() => setSidebarOpen(!sidebarOpen)}
        className="absolute left-0 top-1/2 -translate-y-1/2 z-10 bg-muted border rounded-r-lg p-1 hover:bg-muted/80 transition-colors"
        style={{ left: sidebarOpen ? 274 : 0 }}
      >
        {sidebarOpen ? (
          <ChevronLeft className="h-4 w-4" />
        ) : (
          <ChevronRight className="h-4 w-4" />
        )}
      </button>

      {/* Main Chat Area */}
      <div className="flex-1 flex flex-col min-w-0">
        {/* Messages */}
        <div className="flex-1 overflow-auto p-4">
          {isLoadingConversation ? (
            <div className="flex items-center justify-center h-full">
              <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
            </div>
          ) : currentMessages.length === 0 && !streamingContent && !currentConversationId ? (
            <WelcomeScreen onSuggestionClick={(text) => {
              setInputValue(text);
              inputRef.current?.focus();
            }} />
          ) : (
            <div className="max-w-3xl mx-auto space-y-4">
              {currentMessages.map((message) => (
                <MessageBubble
                  key={message.id}
                  message={message}
                  onFeedback={handleFeedback}
                />
              ))}

              {/* Streaming message */}
              {isStreaming && streamingContent && (
                <motion.div
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  className="flex gap-3"
                >
                  <div className="flex-shrink-0 w-8 h-8 rounded-full bg-primary/10 flex items-center justify-center">
                    <Sparkles className="h-4 w-4 text-primary" />
                  </div>
                  <div className="flex-1 bg-muted rounded-lg p-4">
                    <div className="prose prose-sm dark:prose-invert max-w-none">
                      <ReactMarkdown>{streamingContent}</ReactMarkdown>
                    </div>
                    <motion.span
                      animate={{ opacity: [1, 0] }}
                      transition={{ repeat: Infinity, duration: 0.8 }}
                      className="inline-block w-2 h-4 bg-primary ml-1"
                    />
                  </div>
                </motion.div>
              )}

              {/* Loading indicator */}
              {isStreaming && !streamingContent && (
                <motion.div
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  className="flex gap-3"
                >
                  <div className="flex-shrink-0 w-8 h-8 rounded-full bg-primary/10 flex items-center justify-center">
                    <Loader2 className="h-4 w-4 text-primary animate-spin" />
                  </div>
                  <div className="bg-muted rounded-lg p-4">
                    <div className="flex items-center gap-2 text-muted-foreground text-sm">
                      <span>Thinking</span>
                      <motion.span
                        animate={{ opacity: [0, 1, 0] }}
                        transition={{ repeat: Infinity, duration: 1.5 }}
                      >
                        ...
                      </motion.span>
                    </div>
                  </div>
                </motion.div>
              )}

              <div ref={messagesEndRef} />
            </div>
          )}
        </div>

        {/* Input Area */}
        <div className="border-t p-4">
          <div className="max-w-3xl mx-auto">
            <div className="flex gap-2">
              <Input
                ref={inputRef}
                value={inputValue}
                onChange={(e) => setInputValue(e.target.value)}
                onKeyDown={handleKeyDown}
                placeholder="Ask me anything about your marketing..."
                disabled={isStreaming}
                className="flex-1"
              />
              <Button
                onClick={handleSend}
                disabled={!inputValue.trim() || isStreaming}
                size="icon"
              >
                {isStreaming ? (
                  <Loader2 className="h-4 w-4 animate-spin" />
                ) : (
                  <Send className="h-4 w-4" />
                )}
              </Button>
            </div>
            <p className="text-xs text-muted-foreground mt-2 text-center">
              AI responses may be inaccurate. Verify important information.
            </p>
          </div>
        </div>
      </div>

      {/* Suggestions Panel */}
      <SuggestionsPanel />

      {/* Action Confirmation Modal */}
      <ActionConfirmationModal />
    </div>
  );
}

/**
 * Conversation item in sidebar
 */
function ConversationItem({
  conversation,
  isActive,
  onDelete,
  onToggleStar,
  onArchive,
}: {
  conversation: Conversation;
  isActive: boolean;
  onDelete: () => void;
  onToggleStar: () => void;
  onArchive: () => void;
}) {
  const setCurrentConversation = useAssistantStore((state) => state.setCurrentConversation);

  return (
    <div
      className={cn(
        'group flex items-center gap-2 p-2 rounded-lg cursor-pointer transition-colors',
        isActive ? 'bg-primary/10' : 'hover:bg-muted'
      )}
      onClick={() => setCurrentConversation(conversation.id)}
    >
      <MessageSquare className="h-4 w-4 flex-shrink-0 text-muted-foreground" />
      <div className="flex-1 min-w-0">
        <p className="text-sm font-medium truncate">
          {conversation.title || 'New conversation'}
        </p>
        <p className="text-xs text-muted-foreground truncate">
          {conversation.messageCount} messages
        </p>
      </div>
      {conversation.isStarred && (
        <Star className="h-3 w-3 text-yellow-500 fill-yellow-500" />
      )}
      <DropdownMenu>
        <DropdownMenuTrigger asChild>
          <Button
            variant="ghost"
            size="icon"
            className="h-6 w-6 opacity-0 group-hover:opacity-100"
            onClick={(e) => e.stopPropagation()}
          >
            <MoreVertical className="h-4 w-4" />
          </Button>
        </DropdownMenuTrigger>
        <DropdownMenuContent align="end">
          <DropdownMenuItem onClick={onToggleStar}>
            <Star className="h-4 w-4 mr-2" />
            {conversation.isStarred ? 'Unstar' : 'Star'}
          </DropdownMenuItem>
          <DropdownMenuItem onClick={onArchive}>
            <Archive className="h-4 w-4 mr-2" />
            Archive
          </DropdownMenuItem>
          <DropdownMenuItem onClick={onDelete} className="text-destructive">
            <Trash2 className="h-4 w-4 mr-2" />
            Delete
          </DropdownMenuItem>
        </DropdownMenuContent>
      </DropdownMenu>
    </div>
  );
}

/**
 * Message bubble component
 */
function MessageBubble({
  message,
  onFeedback,
}: {
  message: Message;
  onFeedback: (messageId: string, type: 'helpful' | 'not_helpful') => void;
}) {
  const isUser = message.role === 'user';

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      className={cn('flex gap-3', isUser && 'flex-row-reverse')}
    >
      <div
        className={cn(
          'flex-shrink-0 w-8 h-8 rounded-full flex items-center justify-center',
          isUser ? 'bg-primary text-primary-foreground' : 'bg-primary/10'
        )}
      >
        {isUser ? (
          <span className="text-xs font-medium">You</span>
        ) : (
          <Sparkles className="h-4 w-4 text-primary" />
        )}
      </div>
      <div className={cn('flex-1', isUser && 'flex justify-end')}>
        <div
          className={cn(
            'rounded-lg p-4 max-w-[80%]',
            isUser ? 'bg-primary text-primary-foreground' : 'bg-muted'
          )}
        >
          {isUser ? (
            <p className="text-sm whitespace-pre-wrap">{message.content}</p>
          ) : (
            <div className="prose prose-sm dark:prose-invert max-w-none">
              <ReactMarkdown>{message.content}</ReactMarkdown>
            </div>
          )}
        </div>

        {/* Feedback buttons for assistant messages */}
        {!isUser && (
          <div className="flex items-center gap-2 mt-2 ml-1">
            <button
              onClick={() => onFeedback(message.id, 'helpful')}
              className={cn(
                'p-1 rounded hover:bg-muted transition-colors',
                message.feedbackType === 'helpful' && 'text-green-500'
              )}
            >
              <ThumbsUp className="h-4 w-4" />
            </button>
            <button
              onClick={() => onFeedback(message.id, 'not_helpful')}
              className={cn(
                'p-1 rounded hover:bg-muted transition-colors',
                message.feedbackType === 'not_helpful' && 'text-red-500'
              )}
            >
              <ThumbsDown className="h-4 w-4" />
            </button>
            {message.tokensUsed && (
              <span className="text-xs text-muted-foreground">
                {message.tokensUsed} tokens
              </span>
            )}
          </div>
        )}
      </div>
    </motion.div>
  );
}

/**
 * Welcome screen with suggestions
 */
function WelcomeScreen({ onSuggestionClick }: { onSuggestionClick: (text: string) => void }) {
  const suggestions = [
    { icon: '📊', text: "How is my SEO performing this month?" },
    { icon: '📝', text: "Create a content brief for a new blog post" },
    { icon: '📈', text: "Show me my top performing content" },
    { icon: '🎯', text: "What keywords should I target next?" },
    { icon: '💡', text: "Give me ideas to improve my conversion rate" },
    { icon: '🔍', text: "Analyze my competitor's strategy" },
  ];

  return (
    <div className="flex flex-col items-center justify-center h-full max-w-2xl mx-auto">
      <motion.div
        initial={{ scale: 0.9, opacity: 0 }}
        animate={{ scale: 1, opacity: 1 }}
        className="text-center mb-8"
      >
        <div className="w-16 h-16 rounded-full bg-primary/10 flex items-center justify-center mx-auto mb-4">
          <Sparkles className="h-8 w-8 text-primary" />
        </div>
        <h1 className="text-2xl font-bold mb-2">AI Marketing Assistant</h1>
        <p className="text-muted-foreground">
          Your intelligent partner for marketing insights and actions
        </p>
      </motion.div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-3 w-full">
        {suggestions.map((suggestion, index) => (
          <motion.button
            key={index}
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: index * 0.1 }}
            onClick={() => onSuggestionClick(suggestion.text)}
            className="flex items-center gap-3 p-4 rounded-lg border hover:border-primary hover:bg-muted/50 transition-all text-left group"
          >
            <span className="text-2xl">{suggestion.icon}</span>
            <span className="text-sm group-hover:text-primary transition-colors">
              {suggestion.text}
            </span>
          </motion.button>
        ))}
      </div>
    </div>
  );
}
