import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import AssistantPage from '../page';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { useChat, useConversations, usePendingActions } from '@/hooks/assistant';
import { useAssistantStore } from '@/stores/assistantStore';

// Mock hooks
jest.mock('@/hooks/assistant', () => ({
  useChat: jest.fn(),
  useConversations: jest.fn(),
  usePendingActions: jest.fn(),
  useSuggestions: jest.fn(() => ({ data: [], isLoading: false })),
  useAlerts: jest.fn(() => ({ data: [], isLoading: false })),
  useSuggestionActions: jest.fn(() => ({
    actOnSuggestion: jest.fn(),
    dismissSuggestion: jest.fn(),
    isActing: false,
    isDismissing: false,
  })),
}));

jest.mock('@/stores/assistantStore', () => ({
  useAssistantStore: jest.fn(),
}));

jest.mock('next/navigation', () => ({
  useRouter: () => ({
    push: jest.fn(),
  }),
}));

// Mock framer-motion
jest.mock('framer-motion', () => ({
  motion: {
    div: ({ children, ...props }: any) => <div {...props}>{children}</div>,
    aside: ({ children, ...props }: any) => <aside {...props}>{children}</aside>,
    button: ({ children, ...props }: any) => <button {...props}>{children}</button>,
    span: ({ children, ...props }: any) => <span {...props}>{children}</span>,
  },
  AnimatePresence: ({ children }: any) => <>{children}</>,
}));

const queryClient = new QueryClient({
  defaultOptions: {
    queries: { retry: false },
  },
});

const renderWithProviders = (ui: React.ReactElement) => {
  return render(
    <QueryClientProvider client={queryClient}>
      {ui}
    </QueryClientProvider>
  );
};

describe('AssistantPage', () => {
  const mockSendMessage = jest.fn();
  const mockSetCurrentConversation = jest.fn();
  const mockClearMessages = jest.fn();

  beforeEach(() => {
    jest.clearAllMocks();

    (useChat as jest.Mock).mockReturnValue({
      sendMessage: mockSendMessage,
      isLoading: false,
    });

    (useConversations as jest.Mock).mockReturnValue({
      data: {
        content: [
          {
            id: 'conv-1',
            title: 'SEO Discussion',
            status: 'active',
            messageCount: 5,
            lastMessageAt: '2024-01-10T12:00:00Z',
          },
        ],
        totalPages: 1,
      },
      isLoading: false,
    });

    (usePendingActions as jest.Mock).mockReturnValue({
      data: { content: [] },
      isLoading: false,
    });

    (useAssistantStore as unknown as jest.Mock).mockImplementation((selector) => {
      const state = {
        currentConversationId: null,
        currentMessages: [],
        isStreaming: false,
        streamingContent: '',
        isSuggestionsPanelOpen: false,
        setCurrentConversation: mockSetCurrentConversation,
        clearMessages: mockClearMessages,
        addMessage: jest.fn(),
        updateStreamingContent: jest.fn(),
        setIsStreaming: jest.fn(),
        toggleSuggestionsPanel: jest.fn(),
      };
      return selector ? selector(state) : state;
    });
  });

  describe('Welcome Screen', () => {
    it('should show welcome screen when no conversation is active', () => {
      renderWithProviders(<AssistantPage />);

      expect(screen.getByText(/Hi, I'm your AI Marketing Assistant/)).toBeInTheDocument();
    });

    it('should display suggestion chips', () => {
      renderWithProviders(<AssistantPage />);

      expect(screen.getByText(/How is my SEO performing/)).toBeInTheDocument();
      expect(screen.getByText(/Analyze my traffic trends/)).toBeInTheDocument();
    });

    it('should start conversation when suggestion chip clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantPage />);

      const suggestionChip = screen.getByText(/How is my SEO performing/);
      await user.click(suggestionChip);

      expect(mockSendMessage).toHaveBeenCalled();
    });
  });

  describe('Sidebar', () => {
    it('should display conversation list in sidebar', () => {
      renderWithProviders(<AssistantPage />);

      expect(screen.getByText('SEO Discussion')).toBeInTheDocument();
    });

    it('should show new chat button', () => {
      renderWithProviders(<AssistantPage />);

      expect(screen.getByRole('button', { name: /new chat/i })).toBeInTheDocument();
    });

    it('should create new conversation when new chat clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantPage />);

      const newChatButton = screen.getByRole('button', { name: /new chat/i });
      await user.click(newChatButton);

      expect(mockSetCurrentConversation).toHaveBeenCalledWith(null);
      expect(mockClearMessages).toHaveBeenCalled();
    });

    it('should select conversation when clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantPage />);

      const conversationItem = screen.getByText('SEO Discussion');
      await user.click(conversationItem);

      expect(mockSetCurrentConversation).toHaveBeenCalledWith('conv-1');
    });
  });

  describe('Chat Interface', () => {
    it('should render message input', () => {
      renderWithProviders(<AssistantPage />);

      expect(screen.getByPlaceholderText(/ask me anything/i)).toBeInTheDocument();
    });

    it('should render send button', () => {
      renderWithProviders(<AssistantPage />);

      expect(screen.getByRole('button', { name: /send/i })).toBeInTheDocument();
    });

    it('should send message when form submitted', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantPage />);

      const input = screen.getByPlaceholderText(/ask me anything/i);
      await user.type(input, 'What are my top keywords?');

      const sendButton = screen.getByRole('button', { name: /send/i });
      await user.click(sendButton);

      expect(mockSendMessage).toHaveBeenCalledWith('What are my top keywords?');
    });

    it('should clear input after sending', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantPage />);

      const input = screen.getByPlaceholderText(/ask me anything/i) as HTMLInputElement;
      await user.type(input, 'Test message');

      const sendButton = screen.getByRole('button', { name: /send/i });
      await user.click(sendButton);

      await waitFor(() => {
        expect(input.value).toBe('');
      });
    });

    it('should disable send button when loading', () => {
      (useChat as jest.Mock).mockReturnValue({
        sendMessage: mockSendMessage,
        isLoading: true,
      });

      renderWithProviders(<AssistantPage />);

      const sendButton = screen.getByRole('button', { name: /send/i });
      expect(sendButton).toBeDisabled();
    });
  });

  describe('Messages Display', () => {
    it('should display messages in conversation', () => {
      (useAssistantStore as unknown as jest.Mock).mockImplementation((selector) => {
        const state = {
          currentConversationId: 'conv-1',
          currentMessages: [
            {
              id: 'msg-1',
              role: 'user',
              content: 'What is my SEO performance?',
              createdAt: '2024-01-10T12:00:00Z',
            },
            {
              id: 'msg-2',
              role: 'assistant',
              content: 'Your SEO is performing well with...',
              createdAt: '2024-01-10T12:01:00Z',
            },
          ],
          isStreaming: false,
          streamingContent: '',
          isSuggestionsPanelOpen: false,
          setCurrentConversation: mockSetCurrentConversation,
          clearMessages: mockClearMessages,
          addMessage: jest.fn(),
          updateStreamingContent: jest.fn(),
          setIsStreaming: jest.fn(),
          toggleSuggestionsPanel: jest.fn(),
        };
        return selector ? selector(state) : state;
      });

      renderWithProviders(<AssistantPage />);

      expect(screen.getByText('What is my SEO performance?')).toBeInTheDocument();
      expect(screen.getByText(/Your SEO is performing well/)).toBeInTheDocument();
    });

    it('should show streaming content indicator', () => {
      (useAssistantStore as unknown as jest.Mock).mockImplementation((selector) => {
        const state = {
          currentConversationId: 'conv-1',
          currentMessages: [
            { id: 'msg-1', role: 'user', content: 'Test', createdAt: new Date().toISOString() },
          ],
          isStreaming: true,
          streamingContent: 'Analyzing your data...',
          isSuggestionsPanelOpen: false,
          setCurrentConversation: mockSetCurrentConversation,
          clearMessages: mockClearMessages,
          addMessage: jest.fn(),
          updateStreamingContent: jest.fn(),
          setIsStreaming: jest.fn(),
          toggleSuggestionsPanel: jest.fn(),
        };
        return selector ? selector(state) : state;
      });

      renderWithProviders(<AssistantPage />);

      expect(screen.getByText(/Analyzing your data/)).toBeInTheDocument();
    });
  });

  describe('Keyboard Shortcuts', () => {
    it('should submit on Enter key', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantPage />);

      const input = screen.getByPlaceholderText(/ask me anything/i);
      await user.type(input, 'Test message{enter}');

      expect(mockSendMessage).toHaveBeenCalled();
    });

    it('should not submit on Shift+Enter', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantPage />);

      const input = screen.getByPlaceholderText(/ask me anything/i);
      await user.type(input, 'Test message');
      await user.keyboard('{Shift>}{Enter}{/Shift}');

      expect(mockSendMessage).not.toHaveBeenCalled();
    });
  });

  describe('Navigation Links', () => {
    it('should have link to history page', () => {
      renderWithProviders(<AssistantPage />);

      expect(screen.getByRole('link', { name: /history/i })).toHaveAttribute(
        'href',
        '/assistant/history'
      );
    });

    it('should have link to settings page', () => {
      renderWithProviders(<AssistantPage />);

      expect(screen.getByRole('link', { name: /settings/i })).toHaveAttribute(
        'href',
        '/assistant/settings'
      );
    });
  });
});
