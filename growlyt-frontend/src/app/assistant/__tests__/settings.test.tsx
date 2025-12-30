import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import AssistantSettingsPage from '../settings/page';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { usePreferences } from '@/hooks/assistant';

// Mock hooks
jest.mock('@/hooks/assistant', () => ({
  usePreferences: jest.fn(),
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

const mockPreferences = {
  responseStyle: 'balanced',
  tone: 'professional',
  autoConfirmLowRisk: false,
  showReasoning: true,
  showTokenUsage: false,
  preferredMetrics: ['organic_traffic', 'keyword_rankings'],
  notificationTriggers: ['ranking_change', 'competitor_activity'],
  defaultDateRange: 'last_30_days',
};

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

describe('AssistantSettingsPage', () => {
  const mockUpdatePreferences = jest.fn();
  const mockResetPreferences = jest.fn();

  beforeEach(() => {
    jest.clearAllMocks();

    (usePreferences as jest.Mock).mockReturnValue({
      preferences: mockPreferences,
      isLoading: false,
      updatePreferences: mockUpdatePreferences,
      resetPreferences: mockResetPreferences,
      isUpdating: false,
      isResetting: false,
    });
  });

  describe('Rendering', () => {
    it('should render page title', () => {
      renderWithProviders(<AssistantSettingsPage />);

      expect(screen.getByText('AI Assistant Preferences')).toBeInTheDocument();
    });

    it('should render response style section', () => {
      renderWithProviders(<AssistantSettingsPage />);

      expect(screen.getByText('Response Style')).toBeInTheDocument();
      expect(screen.getByText('Verbosity Level')).toBeInTheDocument();
    });

    it('should render all response style options', () => {
      renderWithProviders(<AssistantSettingsPage />);

      expect(screen.getByText('Concise')).toBeInTheDocument();
      expect(screen.getByText('Balanced')).toBeInTheDocument();
      expect(screen.getByText('Detailed')).toBeInTheDocument();
    });

    it('should render behavior settings section', () => {
      renderWithProviders(<AssistantSettingsPage />);

      expect(screen.getByText('Behavior Settings')).toBeInTheDocument();
      expect(screen.getByText('Auto-confirm low-risk actions')).toBeInTheDocument();
      expect(screen.getByText('Show reasoning')).toBeInTheDocument();
      expect(screen.getByText('Show token usage')).toBeInTheDocument();
    });

    it('should render preferred metrics section', () => {
      renderWithProviders(<AssistantSettingsPage />);

      expect(screen.getByText('Preferred Metrics')).toBeInTheDocument();
      expect(screen.getByText('Organic Traffic')).toBeInTheDocument();
      expect(screen.getByText('Keyword Rankings')).toBeInTheDocument();
    });

    it('should render notification triggers section', () => {
      renderWithProviders(<AssistantSettingsPage />);

      expect(screen.getByText('Notification Triggers')).toBeInTheDocument();
      expect(screen.getByText('Significant ranking changes')).toBeInTheDocument();
      expect(screen.getByText('Competitor activity detected')).toBeInTheDocument();
    });

    it('should show loading skeleton when loading', () => {
      (usePreferences as jest.Mock).mockReturnValue({
        preferences: null,
        isLoading: true,
        updatePreferences: mockUpdatePreferences,
        resetPreferences: mockResetPreferences,
        isUpdating: false,
        isResetting: false,
      });

      renderWithProviders(<AssistantSettingsPage />);

      expect(screen.queryByText('Response Style')).not.toBeInTheDocument();
    });
  });

  describe('Current Preferences', () => {
    it('should show balanced as selected response style', () => {
      renderWithProviders(<AssistantSettingsPage />);

      const balancedRadio = screen.getByRole('radio', { name: /balanced/i });
      expect(balancedRadio).toBeChecked();
    });

    it('should show professional as selected tone', () => {
      renderWithProviders(<AssistantSettingsPage />);

      // The tone select should show professional
      expect(screen.getByText('Professional')).toBeInTheDocument();
    });

    it('should show correct toggle states', () => {
      renderWithProviders(<AssistantSettingsPage />);

      // Show reasoning should be on
      const showReasoningSwitch = screen.getByRole('switch', { name: /show reasoning/i });
      expect(showReasoningSwitch).toBeChecked();

      // Auto-confirm should be off
      const autoConfirmSwitch = screen.getByRole('switch', { name: /auto-confirm/i });
      expect(autoConfirmSwitch).not.toBeChecked();
    });

    it('should show correct metrics checked', () => {
      renderWithProviders(<AssistantSettingsPage />);

      const organicTrafficCheckbox = screen.getByRole('checkbox', { name: /organic traffic/i });
      const keywordRankingsCheckbox = screen.getByRole('checkbox', { name: /keyword rankings/i });
      const leadsCheckbox = screen.getByRole('checkbox', { name: /leads generated/i });

      expect(organicTrafficCheckbox).toBeChecked();
      expect(keywordRankingsCheckbox).toBeChecked();
      expect(leadsCheckbox).not.toBeChecked();
    });
  });

  describe('User Interactions', () => {
    it('should enable save button when changes made', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantSettingsPage />);

      // Initially save should be disabled
      const saveButton = screen.getByRole('button', { name: /save changes/i });
      expect(saveButton).toBeDisabled();

      // Change response style
      const conciseRadio = screen.getByRole('radio', { name: /concise/i });
      await user.click(conciseRadio);

      expect(saveButton).not.toBeDisabled();
    });

    it('should call updatePreferences when save clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantSettingsPage />);

      // Make a change
      const conciseRadio = screen.getByRole('radio', { name: /concise/i });
      await user.click(conciseRadio);

      // Save
      const saveButton = screen.getByRole('button', { name: /save changes/i });
      await user.click(saveButton);

      expect(mockUpdatePreferences).toHaveBeenCalledWith(
        expect.objectContaining({
          responseStyle: 'concise',
        })
      );
    });

    it('should call resetPreferences when reset clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantSettingsPage />);

      const resetButton = screen.getByRole('button', { name: /reset to defaults/i });
      await user.click(resetButton);

      expect(mockResetPreferences).toHaveBeenCalled();
    });

    it('should toggle metric when checkbox clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantSettingsPage />);

      const leadsCheckbox = screen.getByRole('checkbox', { name: /leads generated/i });
      await user.click(leadsCheckbox);

      expect(leadsCheckbox).toBeChecked();
    });

    it('should toggle notification trigger when checkbox clicked', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantSettingsPage />);

      const goalProgressCheckbox = screen.getByRole('checkbox', { name: /goal progress/i });
      await user.click(goalProgressCheckbox);

      expect(goalProgressCheckbox).toBeChecked();
    });

    it('should toggle switch settings', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantSettingsPage />);

      const autoConfirmSwitch = screen.getByRole('switch', { name: /auto-confirm/i });
      await user.click(autoConfirmSwitch);

      expect(autoConfirmSwitch).toBeChecked();
    });
  });

  describe('Loading States', () => {
    it('should show loading spinner on save button when updating', () => {
      (usePreferences as jest.Mock).mockReturnValue({
        preferences: mockPreferences,
        isLoading: false,
        updatePreferences: mockUpdatePreferences,
        resetPreferences: mockResetPreferences,
        isUpdating: true,
        isResetting: false,
      });

      renderWithProviders(<AssistantSettingsPage />);

      const saveButton = screen.getByRole('button', { name: /save/i });
      expect(saveButton.querySelector('.animate-spin')).toBeInTheDocument();
    });

    it('should show loading spinner on reset button when resetting', () => {
      (usePreferences as jest.Mock).mockReturnValue({
        preferences: mockPreferences,
        isLoading: false,
        updatePreferences: mockUpdatePreferences,
        resetPreferences: mockResetPreferences,
        isUpdating: false,
        isResetting: true,
      });

      renderWithProviders(<AssistantSettingsPage />);

      const resetButton = screen.getByRole('button', { name: /reset/i });
      expect(resetButton.querySelector('.animate-spin')).toBeInTheDocument();
    });

    it('should disable save button when updating', () => {
      (usePreferences as jest.Mock).mockReturnValue({
        preferences: mockPreferences,
        isLoading: false,
        updatePreferences: mockUpdatePreferences,
        resetPreferences: mockResetPreferences,
        isUpdating: true,
        isResetting: false,
      });

      renderWithProviders(<AssistantSettingsPage />);

      const saveButton = screen.getByRole('button', { name: /save/i });
      expect(saveButton).toBeDisabled();
    });

    it('should disable reset button when resetting', () => {
      (usePreferences as jest.Mock).mockReturnValue({
        preferences: mockPreferences,
        isLoading: false,
        updatePreferences: mockUpdatePreferences,
        resetPreferences: mockResetPreferences,
        isUpdating: false,
        isResetting: true,
      });

      renderWithProviders(<AssistantSettingsPage />);

      const resetButton = screen.getByRole('button', { name: /reset/i });
      expect(resetButton).toBeDisabled();
    });
  });

  describe('Navigation', () => {
    it('should have back link to assistant page', () => {
      renderWithProviders(<AssistantSettingsPage />);

      const backLink = screen.getByRole('link', { name: '' }); // Back button
      expect(backLink).toHaveAttribute('href', '/assistant');
    });
  });

  describe('Date Range Selection', () => {
    it('should display date range options', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantSettingsPage />);

      const dateRangeSelect = screen.getByRole('combobox', { name: /default date range/i });
      await user.click(dateRangeSelect);

      expect(screen.getByText('Last 7 days')).toBeInTheDocument();
      expect(screen.getByText('Last 30 days')).toBeInTheDocument();
      expect(screen.getByText('Last 90 days')).toBeInTheDocument();
      expect(screen.getByText('Last year')).toBeInTheDocument();
    });

    it('should update date range when selected', async () => {
      const user = userEvent.setup();
      renderWithProviders(<AssistantSettingsPage />);

      const dateRangeSelect = screen.getByRole('combobox', { name: /default date range/i });
      await user.click(dateRangeSelect);
      await user.click(screen.getByText('Last 7 days'));

      const saveButton = screen.getByRole('button', { name: /save changes/i });
      await user.click(saveButton);

      expect(mockUpdatePreferences).toHaveBeenCalledWith(
        expect.objectContaining({
          defaultDateRange: 'last_7_days',
        })
      );
    });
  });
});
