import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import ConversationHistoryPage from '../history/page';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { useConversations, useConversationActions } from '@/hooks/assistant';
import { useAssistantStore } from '@/stores/assistantStore';

// Mock hooks
jest.mock('@/hooks/assistant', () => ({
  useConversations: jest.fn(),
  useConversationActions: jest.fn(),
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
  },
  AnimatePresence: ({ children }: any) => <>{children}</>,
}));

const mockConversations = [
  {
    id: 'conv-1',
    title: 'SEO Strategy Discussion',
    status: 'active',
    isStarred: true,
    messageCount: 15,
    lastMessageAt: new Date().toISOString(),
    createdAt: new Date().toISOString(),
  },
  {
    id: 'conv-2',
    title: 'Content Planning',
    status: 'active',
    isStarred: false,
    messageCount: 8,
    lastMessageAt: new Date(Date.now() - 86400000).toISOString(), // Yesterday
    createdAt: new Date(Date.now() - 86400000).toISOString(),
  },
  {
    id: 'conv-3',
    title: 'Archived Discussion',
    status: 'archived',
    isStarred: false,
    messageCount: 3,
    lastMessageAt: new Date(Date.now() - 172800000).toISOString(), // 2 days ago
    createdAt: new Date(Date.now() - 172800000).toISOString(),
  },
];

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

describe('ConversationHistoryPage', () => {
  const mockDeleteConversation = jest.fn();
  const mockToggleStar = jest.fn();
  const mockArchiveConversation = jest.fn();
  const mockSetCurrentConversation = jest.fn();

  beforeEach(() => {
    jest.clearAllMocks();

    (useConversations as jest.Mock).mockReturnValue({
      data: {
        content: mockConversations,
        totalPages: 1,
      },
      isLoading: false,
    });

    (useConversationActions as jest.Mock).mockReturnValue({
      deleteConversation: mockDeleteConversation,
      toggleStar: mockToggleStar,
      archiveConversation: mockArchiveConversation,
      isDeleting: false,
    });

    (useAssistantStore as unknown as jest.Mock).mockReturnValue(mockSetCurrentConversation);
  });

  describe('Rendering', () => {
    it('should render page title', () => {
      renderWithProviders(<ConversationHistoryPage />);

      expect(screen.getByText('Conversation History')).toBeInTheDocument();
    });

    it('should display conversations', () => {
      renderWithProviders(<ConversationHistoryPage />);

      expect(screen.getByText('SEO Strategy Discussion')).toBeInTheDocument();
      expect(screen.getByText('Content Planning')).toBeInTheDocument();
    });

    it('should not display archived conversations by default', () => {
      renderWithProviders(<ConversationHistoryPage />);

      expect(screen.queryByText('Archived Discussion')).not.toBeInTheDocument();
    });

    it('should show starred indicator on starred conversations', () => {
      renderWithProviders(<ConversationHistoryPage />);

      const starredConv = screen.getByText('SEO Strategy Discussion').closest('.group');
      expect(starredConv?.querySelector('.fill-yellow-500')).toBeInTheDocument();
    });

    it('should display message count', () => {
      renderWithProviders(<ConversationHistoryPage />);

      expect(screen.getByText('15 messages')).toBeInTheDocument();
      expect(screen.getByText('8 messages')).toBeInTheDocument();
    });

    it('should show loading skeleton when loading', () => {
      (useConversations as jest.Mock).mockReturnValue({
        data: null,
        isLoading: true,
      });

      renderWithProviders(<ConversationHistoryPage />);

      expect(screen.queryByText('SEO Strategy Discussion')).not.toBeInTheDocument();
    });
  });

  describe('Empty States', () => {
    it('should show empty state when no conversations', () => {
      (useConversations as jest.Mock).mockReturnValue({
        data: { content: [], totalPages: 0 },
        isLoading: false,
      });

      renderWithProviders(<ConversationHistoryPage />);

      expect(screen.getByText('No conversations found')).toBeInTheDocument();
    });

    it('should show empty state for starred filter with no starred items', async () => {
      const user = userEvent.setup();

      (useConversations as jest.Mock).mockReturnValue({
        data: {
          content: [{ ...mockConversations[1], isStarred: false }],
          totalPages: 1,
        },
        isLoading: false,
      });

      renderWithProviders(<ConversationHistoryPage />);

      // Select starred filter
      const filterSelect = screen.getByRole('combobox');
      await user.click(filterSelect);
      await user.click(screen.getByText('Starred'));

      expect(screen.getByText(/haven't starred any conversations/)).toBeInTheDocument();
    });
  });

  describe('Filtering', () => {
    it('should filter by starred conversations', async () => {
      const user = userEvent.setup();
      renderWithProviders(<ConversationHistoryPage />);

      const filterSelect = screen.getByRole('combobox');
      await user.click(filterSelect);
      await user.click(screen.getByText('Starred'));

      expect(screen.getByText('SEO Strategy Discussion')).toBeInTheDocument();
      expect(screen.queryByText('Content Planning')).not.toBeInTheDocument();
    });

    it('should filter by archived conversations', async () => {
      const user = userEvent.setup();
      renderWithProviders(<ConversationHistoryPage />);

      const filterSelect = screen.getByRole('combobox');
      await user.click(filterSelect);
      await user.click(screen.getByText('Archived'));

      expect(screen.getByText('Archived Discussion')).toBeInTheDocument();
      expect(screen.queryByText('SEO Strategy Discussion')).not.toBeInTheDocument();
    });
  });

  describe('Search', () => {
    it('should filter conversations by search query', async () => {
      const user = userEvent.setup();
      renderWithProviders(<ConversationHistoryPage />);

      const searchInput = screen.getByPlaceholderText(/search conversations/i);
      await user.type(searchInput, 'SEO');

      expect(screen.getByText('SEO Strategy Discussion')).toBeInTheDocument();
      expect(screen.queryByText('Content Planning')).not.toBeInTheDocument();
    });

    it('should show clear button when search has value', async () => {
      const user = userEvent.setup();
      renderWithProviders(<ConversationHistoryPage />);

      const searchInput = screen.getByPlaceholderText(/search conversations/i);
      await user.type(searchInput, 'test');

      expect(screen.getByRole('button', { name: '' })).toBeInTheDocument(); // Clear button
    });

    it('should clear search when clear button clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<ConversationHistoryPage />);

      const searchInput = screen.getByPlaceholderText(/search conversations/i) as HTMLInputElement;
      await user.type(searchInput, 'test');

      const clearButton = searchInput.parentElement?.querySelector('button');
      if (clearButton) {
        await user.click(clearButton);
      }

      expect(searchInput.value).toBe('');
    });
  });

  describe('Conversation Actions', () => {
    it('should open conversation when clicked', async () => {
      const user = userEvent.setup();
      const mockPush = jest.fn();
      jest.spyOn(require('next/navigation'), 'useRouter').mockReturnValue({ push: mockPush });

      renderWithProviders(<ConversationHistoryPage />);

      const conversationItem = screen.getByText('SEO Strategy Discussion').closest('.group');
      if (conversationItem) {
        await user.click(conversationItem);
      }

      expect(mockSetCurrentConversation).toHaveBeenCalledWith('conv-1');
    });

    it('should toggle star when star option clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<ConversationHistoryPage />);

      // Open menu
      const menuButtons = screen.getAllByRole('button').filter(
        btn => btn.querySelector('.lucide-more-vertical')
      );
      await user.click(menuButtons[0]);

      // Click unstar (since it's already starred)
      const unstarOption = screen.getByText('Unstar');
      await user.click(unstarOption);

      expect(mockToggleStar).toHaveBeenCalledWith('conv-1');
    });

    it('should archive conversation when archive option clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<ConversationHistoryPage />);

      const menuButtons = screen.getAllByRole('button').filter(
        btn => btn.querySelector('.lucide-more-vertical')
      );
      await user.click(menuButtons[0]);

      const archiveOption = screen.getByText('Archive');
      await user.click(archiveOption);

      expect(mockArchiveConversation).toHaveBeenCalledWith('conv-1');
    });

    it('should delete conversation when delete option clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<ConversationHistoryPage />);

      const menuButtons = screen.getAllByRole('button').filter(
        btn => btn.querySelector('.lucide-more-vertical')
      );
      await user.click(menuButtons[0]);

      const deleteOption = screen.getByText('Delete');
      await user.click(deleteOption);

      expect(mockDeleteConversation).toHaveBeenCalledWith('conv-1');
    });
  });

  describe('Pagination', () => {
    it('should show pagination when multiple pages', () => {
      (useConversations as jest.Mock).mockReturnValue({
        data: {
          content: mockConversations,
          totalPages: 3,
        },
        isLoading: false,
      });

      renderWithProviders(<ConversationHistoryPage />);

      expect(screen.getByText('Page 1 of 3')).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /previous/i })).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /next/i })).toBeInTheDocument();
    });

    it('should disable previous button on first page', () => {
      (useConversations as jest.Mock).mockReturnValue({
        data: {
          content: mockConversations,
          totalPages: 3,
        },
        isLoading: false,
      });

      renderWithProviders(<ConversationHistoryPage />);

      expect(screen.getByRole('button', { name: /previous/i })).toBeDisabled();
    });

    it('should not show pagination for single page', () => {
      renderWithProviders(<ConversationHistoryPage />);

      expect(screen.queryByText(/page.*of/i)).not.toBeInTheDocument();
    });
  });

  describe('Date Grouping', () => {
    it('should group conversations by date', () => {
      renderWithProviders(<ConversationHistoryPage />);

      expect(screen.getByText('Today')).toBeInTheDocument();
      expect(screen.getByText('Yesterday')).toBeInTheDocument();
    });
  });

  describe('Navigation', () => {
    it('should have back link to assistant page', () => {
      renderWithProviders(<ConversationHistoryPage />);

      const backLink = screen.getByRole('link', { name: '' }); // Back button
      expect(backLink).toHaveAttribute('href', '/assistant');
    });

    it('should have link to start new conversation', () => {
      (useConversations as jest.Mock).mockReturnValue({
        data: { content: [], totalPages: 0 },
        isLoading: false,
      });

      renderWithProviders(<ConversationHistoryPage />);

      expect(screen.getByRole('link', { name: /start new conversation/i })).toHaveAttribute(
        'href',
        '/assistant'
      );
    });
  });
});
