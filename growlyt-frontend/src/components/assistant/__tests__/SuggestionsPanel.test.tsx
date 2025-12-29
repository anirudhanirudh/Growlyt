import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { SuggestionsPanel } from '../SuggestionsPanel';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { useSuggestions, useAlerts, useSuggestionActions } from '@/hooks/assistant';
import { useAssistantStore } from '@/stores/assistantStore';
import type { Suggestion } from '@/types/assistant';

// Mock the hooks
jest.mock('@/hooks/assistant', () => ({
  useSuggestions: jest.fn(),
  useAlerts: jest.fn(),
  useSuggestionActions: jest.fn(),
}));

jest.mock('@/stores/assistantStore', () => ({
  useAssistantStore: jest.fn(),
}));

// Mock framer-motion
jest.mock('framer-motion', () => ({
  motion: {
    aside: ({ children, ...props }: any) => <aside {...props}>{children}</aside>,
    div: ({ children, ...props }: any) => <div {...props}>{children}</div>,
  },
  AnimatePresence: ({ children }: any) => <>{children}</>,
}));

const mockSuggestions: Suggestion[] = [
  {
    id: 'sug-1',
    type: 'recommendation',
    category: 'seo',
    title: 'Optimize meta descriptions',
    content: 'Your meta descriptions are missing on 5 pages',
    priority: 75,
    status: 'active',
    createdAt: '2024-01-10T12:00:00Z',
    suggestedActions: [
      { label: 'Fix now', actionType: 'optimize_meta' },
    ],
  },
  {
    id: 'sug-2',
    type: 'opportunity',
    category: 'content',
    title: 'New content opportunity',
    content: 'Competitor wrote about trending topic',
    priority: 60,
    status: 'active',
    createdAt: '2024-01-09T12:00:00Z',
    suggestedActions: [],
  },
];

const mockAlerts: Suggestion[] = [
  {
    id: 'alert-1',
    type: 'alert',
    category: 'traffic',
    title: 'Traffic drop detected',
    content: 'Traffic dropped by 15% in the last 24 hours',
    priority: 90,
    status: 'active',
    createdAt: '2024-01-10T14:00:00Z',
    suggestedActions: [
      { label: 'Investigate', actionType: 'analyze_traffic' },
    ],
  },
];

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: false,
    },
  },
});

const renderWithProviders = (ui: React.ReactElement) => {
  return render(
    <QueryClientProvider client={queryClient}>
      {ui}
    </QueryClientProvider>
  );
};

describe('SuggestionsPanel', () => {
  const mockActOnSuggestion = jest.fn();
  const mockDismissSuggestion = jest.fn();
  const mockToggleSuggestionsPanel = jest.fn();

  beforeEach(() => {
    jest.clearAllMocks();

    (useSuggestions as jest.Mock).mockReturnValue({
      data: mockSuggestions,
      isLoading: false,
    });

    (useAlerts as jest.Mock).mockReturnValue({
      data: mockAlerts,
      isLoading: false,
    });

    (useSuggestionActions as jest.Mock).mockReturnValue({
      actOnSuggestion: mockActOnSuggestion,
      dismissSuggestion: mockDismissSuggestion,
      isActing: false,
      isDismissing: false,
    });

    (useAssistantStore as unknown as jest.Mock).mockReturnValue({
      isSuggestionsPanelOpen: true,
      toggleSuggestionsPanel: mockToggleSuggestionsPanel,
    });
  });

  describe('Rendering', () => {
    it('should render panel when open', () => {
      renderWithProviders(<SuggestionsPanel />);

      expect(screen.getByText('AI Insights')).toBeInTheDocument();
    });

    it('should display suggestions and alerts', () => {
      renderWithProviders(<SuggestionsPanel />);

      expect(screen.getByText('Optimize meta descriptions')).toBeInTheDocument();
      expect(screen.getByText('Traffic drop detected')).toBeInTheDocument();
    });

    it('should display suggestion count badge', () => {
      renderWithProviders(<SuggestionsPanel />);

      // Total items = 3 (2 suggestions + 1 alert)
      expect(screen.getByText('3')).toBeInTheDocument();
    });

    it('should display category badges', () => {
      renderWithProviders(<SuggestionsPanel />);

      expect(screen.getByText('seo')).toBeInTheDocument();
      expect(screen.getByText('content')).toBeInTheDocument();
      expect(screen.getByText('traffic')).toBeInTheDocument();
    });

    it('should render toggle button when closed', () => {
      (useAssistantStore as unknown as jest.Mock).mockReturnValue({
        isSuggestionsPanelOpen: false,
        toggleSuggestionsPanel: mockToggleSuggestionsPanel,
      });

      renderWithProviders(<SuggestionsPanel />);

      // Should show toggle button instead of full panel
      expect(screen.queryByText('AI Insights')).not.toBeInTheDocument();
    });

    it('should show loading skeleton when loading', () => {
      (useSuggestions as jest.Mock).mockReturnValue({
        data: null,
        isLoading: true,
      });

      (useAlerts as jest.Mock).mockReturnValue({
        data: null,
        isLoading: true,
      });

      renderWithProviders(<SuggestionsPanel />);

      expect(screen.queryByText('Optimize meta descriptions')).not.toBeInTheDocument();
    });

    it('should show empty state when no suggestions', () => {
      (useSuggestions as jest.Mock).mockReturnValue({
        data: [],
        isLoading: false,
      });

      (useAlerts as jest.Mock).mockReturnValue({
        data: [],
        isLoading: false,
      });

      renderWithProviders(<SuggestionsPanel />);

      expect(screen.getByText(/no suggestions at the moment/i)).toBeInTheDocument();
    });
  });

  describe('User Interactions', () => {
    it('should call actOnSuggestion when action button clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<SuggestionsPanel />);

      const fixButton = screen.getByRole('button', { name: 'Fix now' });
      await user.click(fixButton);

      expect(mockActOnSuggestion).toHaveBeenCalledWith('sug-1');
    });

    it('should call dismissSuggestion when dismiss button clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<SuggestionsPanel />);

      // Find dismiss buttons (X icons)
      const dismissButtons = screen.getAllByRole('button').filter(
        button => button.querySelector('.lucide-x')
      );

      await user.click(dismissButtons[0]);

      expect(mockDismissSuggestion).toHaveBeenCalled();
    });

    it('should toggle panel when toggle button clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<SuggestionsPanel />);

      const toggleButton = screen.getByRole('button', { name: '' }); // Button with ChevronRight icon
      await user.click(toggleButton);

      expect(mockToggleSuggestionsPanel).toHaveBeenCalled();
    });
  });

  describe('Priority Indicators', () => {
    it('should show red indicator for high priority items', () => {
      renderWithProviders(<SuggestionsPanel />);

      // Alert with priority 90 should have red border
      const alertCard = screen.getByText('Traffic drop detected').closest('.border-l-4');
      expect(alertCard).toHaveClass('border-l-red-500');
    });

    it('should show yellow indicator for medium priority items', () => {
      const mediumPrioritySuggestion = {
        ...mockSuggestions[0],
        priority: 60,
      };

      (useSuggestions as jest.Mock).mockReturnValue({
        data: [mediumPrioritySuggestion],
        isLoading: false,
      });

      (useAlerts as jest.Mock).mockReturnValue({
        data: [],
        isLoading: false,
      });

      renderWithProviders(<SuggestionsPanel />);

      const suggestionCard = screen.getByText('Optimize meta descriptions').closest('.border-l-4');
      expect(suggestionCard).toHaveClass('border-l-yellow-500');
    });
  });

  describe('Type Icons', () => {
    it('should show alert icon for alert type', () => {
      renderWithProviders(<SuggestionsPanel />);

      // Alert cards should have AlertTriangle icon
      const alertCard = screen.getByText('Traffic drop detected').closest('.bg-background');
      expect(alertCard?.querySelector('.lucide-alert-triangle')).toBeInTheDocument();
    });

    it('should show trending icon for recommendation type', () => {
      renderWithProviders(<SuggestionsPanel />);

      // Recommendation cards should have TrendingUp icon
      const recCard = screen.getByText('Optimize meta descriptions').closest('.bg-background');
      expect(recCard?.querySelector('.lucide-trending-up')).toBeInTheDocument();
    });
  });

  describe('Loading States', () => {
    it('should show loading spinner on action button when acting', () => {
      (useSuggestionActions as jest.Mock).mockReturnValue({
        actOnSuggestion: mockActOnSuggestion,
        dismissSuggestion: mockDismissSuggestion,
        isActing: true,
        isDismissing: false,
      });

      renderWithProviders(<SuggestionsPanel />);

      const actionButtons = screen.getAllByRole('button', { name: /fix now|investigate/i });
      actionButtons.forEach(button => {
        expect(button.querySelector('.animate-spin')).toBeInTheDocument();
      });
    });

    it('should show loading spinner on dismiss button when dismissing', () => {
      (useSuggestionActions as jest.Mock).mockReturnValue({
        actOnSuggestion: mockActOnSuggestion,
        dismissSuggestion: mockDismissSuggestion,
        isActing: false,
        isDismissing: true,
      });

      renderWithProviders(<SuggestionsPanel />);

      // Dismiss buttons should show spinner
      const dismissButtons = screen.getAllByRole('button').filter(
        button => button.querySelector('.animate-spin')
      );
      expect(dismissButtons.length).toBeGreaterThan(0);
    });
  });
});
