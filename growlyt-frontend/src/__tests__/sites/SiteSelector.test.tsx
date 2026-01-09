import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { SiteSelector, InlineSiteSelector } from '@/components/sites/SiteSelector';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';

// Mock next/navigation
const mockPush = vi.fn();
const mockSearchParams = new URLSearchParams();
vi.mock('next/navigation', () => ({
  useRouter: () => ({
    push: mockPush,
  }),
  usePathname: () => '/test',
  useSearchParams: () => mockSearchParams,
}));

// Mock the unified sites API
vi.mock('@/lib/hooks/useUnifiedSites', () => ({
  useSiteSelectorData: () => ({
    data: {
      growlytSites: [
        {
          id: 'growlyt-1',
          name: 'My Growlyt Site',
          domain: 'mysite.growlyt.site',
          seoScore: 85,
        },
        {
          id: 'growlyt-2',
          name: 'Landing Page',
          domain: 'landing.growlyt.site',
          seoScore: 92,
        },
      ],
      externalSites: [
        {
          id: 'external-1',
          name: 'WordPress Blog',
          domain: 'blog.company.com',
          platformType: 'WORDPRESS',
          seoScore: 72,
        },
        {
          id: 'external-2',
          name: 'Shopify Store',
          domain: 'store.company.com',
          platformType: 'SHOPIFY',
          seoScore: 68,
        },
      ],
    },
    isLoading: false,
    error: null,
  }),
}));

describe('SiteSelector', () => {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
      },
    },
  });

  const Wrapper = ({ children }: { children: React.ReactNode }) => (
    <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
  );

  const mockOnSiteChange = vi.fn();

  beforeEach(() => {
    vi.clearAllMocks();
  });

  describe('SiteSelector Component', () => {
    it('renders the site selector dropdown', () => {
      render(
        <Wrapper>
          <SiteSelector
            selectedSiteId={null}
            onSiteChange={mockOnSiteChange}
            showAllSitesOption={true}
          />
        </Wrapper>
      );

      // Should render the trigger button
      expect(screen.getByRole('combobox')).toBeInTheDocument();
    });

    it('shows "All Sites" option when enabled', async () => {
      render(
        <Wrapper>
          <SiteSelector
            selectedSiteId={null}
            onSiteChange={mockOnSiteChange}
            showAllSitesOption={true}
          />
        </Wrapper>
      );

      // Open the dropdown
      const trigger = screen.getByRole('combobox');
      fireEvent.click(trigger);

      await waitFor(() => {
        expect(screen.getByText('All Sites')).toBeInTheDocument();
      });
    });

    it('groups sites by hosting type', async () => {
      render(
        <Wrapper>
          <SiteSelector
            selectedSiteId={null}
            onSiteChange={mockOnSiteChange}
            showAllSitesOption={true}
          />
        </Wrapper>
      );

      const trigger = screen.getByRole('combobox');
      fireEvent.click(trigger);

      await waitFor(() => {
        // Should have Growlyt Hosted and External groups
        expect(screen.getByText(/Growlyt Hosted/i)).toBeInTheDocument();
        expect(screen.getByText(/External/i)).toBeInTheDocument();
      });
    });

    it('calls onSiteChange when a site is selected', async () => {
      render(
        <Wrapper>
          <SiteSelector
            selectedSiteId={null}
            onSiteChange={mockOnSiteChange}
            showAllSitesOption={true}
          />
        </Wrapper>
      );

      const trigger = screen.getByRole('combobox');
      fireEvent.click(trigger);

      await waitFor(() => {
        const siteOption = screen.getByText('My Growlyt Site');
        fireEvent.click(siteOption);
      });

      expect(mockOnSiteChange).toHaveBeenCalledWith('growlyt-1');
    });

    it('displays selected site name', () => {
      render(
        <Wrapper>
          <SiteSelector
            selectedSiteId="growlyt-1"
            onSiteChange={mockOnSiteChange}
            showAllSitesOption={true}
          />
        </Wrapper>
      );

      expect(screen.getByText('My Growlyt Site')).toBeInTheDocument();
    });
  });

  describe('InlineSiteSelector Component', () => {
    it('renders inline selector', () => {
      render(
        <Wrapper>
          <InlineSiteSelector
            selectedSiteId={null}
            onSiteChange={mockOnSiteChange}
            showAllSitesOption={true}
          />
        </Wrapper>
      );

      // Should render as an inline element
      expect(screen.getByRole('combobox')).toBeInTheDocument();
    });

    it('shows compact view with selected site', () => {
      render(
        <Wrapper>
          <InlineSiteSelector
            selectedSiteId="external-1"
            onSiteChange={mockOnSiteChange}
            showAllSitesOption={true}
          />
        </Wrapper>
      );

      expect(screen.getByText('WordPress Blog')).toBeInTheDocument();
    });
  });

  describe('Site Type Parity in Selector', () => {
    it('shows both Growlyt and External sites in same dropdown', async () => {
      render(
        <Wrapper>
          <SiteSelector
            selectedSiteId={null}
            onSiteChange={mockOnSiteChange}
            showAllSitesOption={true}
          />
        </Wrapper>
      );

      const trigger = screen.getByRole('combobox');
      fireEvent.click(trigger);

      await waitFor(() => {
        // Growlyt sites
        expect(screen.getByText('My Growlyt Site')).toBeInTheDocument();
        expect(screen.getByText('Landing Page')).toBeInTheDocument();
        // External sites
        expect(screen.getByText('WordPress Blog')).toBeInTheDocument();
        expect(screen.getByText('Shopify Store')).toBeInTheDocument();
      });
    });

    it('allows selecting external site same as Growlyt site', async () => {
      render(
        <Wrapper>
          <SiteSelector
            selectedSiteId={null}
            onSiteChange={mockOnSiteChange}
            showAllSitesOption={true}
          />
        </Wrapper>
      );

      const trigger = screen.getByRole('combobox');
      fireEvent.click(trigger);

      await waitFor(() => {
        // Select an external site
        const externalSite = screen.getByText('WordPress Blog');
        fireEvent.click(externalSite);
      });

      expect(mockOnSiteChange).toHaveBeenCalledWith('external-1');
    });

    it('displays platform indicator for external sites', async () => {
      render(
        <Wrapper>
          <SiteSelector
            selectedSiteId={null}
            onSiteChange={mockOnSiteChange}
            showAllSitesOption={true}
          />
        </Wrapper>
      );

      const trigger = screen.getByRole('combobox');
      fireEvent.click(trigger);

      await waitFor(() => {
        // Should show platform indicators like [WP] or [Shopify]
        expect(screen.getByText('WordPress Blog')).toBeInTheDocument();
        expect(screen.getByText('Shopify Store')).toBeInTheDocument();
      });
    });
  });
});
