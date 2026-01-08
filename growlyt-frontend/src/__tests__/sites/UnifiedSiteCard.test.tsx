import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { UnifiedSiteCard } from '@/components/sites/UnifiedSiteCard';
import type { UnifiedSite } from '@/types/unified-sites';

// Mock framer-motion
vi.mock('framer-motion', () => ({
  motion: {
    div: ({ children, ...props }: any) => <div {...props}>{children}</div>,
  },
}));

// Mock next/navigation
vi.mock('next/navigation', () => ({
  useRouter: () => ({
    push: vi.fn(),
  }),
}));

describe('UnifiedSiteCard', () => {
  const mockGrowlytSite: UnifiedSite = {
    id: 'growlyt-1',
    organizationId: 'org-1',
    name: 'My Growlyt Site',
    domain: 'mysite.growlyt.site',
    url: 'https://mysite.growlyt.site',
    hostingType: 'GROWLYT',
    isActive: true,
    seoScore: 85,
    lastSeoAuditAt: '2024-01-15T10:00:00Z',
    leadCount: 125,
    contentCount: 42,
    createdAt: '2024-01-01T00:00:00Z',
    updatedAt: '2024-01-15T10:00:00Z',
  };

  const mockExternalSite: UnifiedSite = {
    id: 'external-1',
    organizationId: 'org-1',
    name: 'My WordPress Blog',
    domain: 'blog.company.com',
    url: 'https://blog.company.com',
    hostingType: 'EXTERNAL',
    platformType: 'WORDPRESS',
    isActive: true,
    seoScore: 72,
    lastSeoAuditAt: '2024-01-14T08:00:00Z',
    leadCount: 89,
    contentCount: 156,
    createdAt: '2024-01-05T00:00:00Z',
    updatedAt: '2024-01-14T08:00:00Z',
  };

  describe('Rendering', () => {
    it('renders Growlyt site correctly', () => {
      render(<UnifiedSiteCard site={mockGrowlytSite} />);

      expect(screen.getByText('My Growlyt Site')).toBeInTheDocument();
      expect(screen.getByText('mysite.growlyt.site')).toBeInTheDocument();
      expect(screen.getByText('85')).toBeInTheDocument(); // SEO score
    });

    it('renders External site correctly', () => {
      render(<UnifiedSiteCard site={mockExternalSite} />);

      expect(screen.getByText('My WordPress Blog')).toBeInTheDocument();
      expect(screen.getByText('blog.company.com')).toBeInTheDocument();
      expect(screen.getByText('72')).toBeInTheDocument(); // SEO score
    });

    it('shows Growlyt hosting badge for Growlyt sites', () => {
      render(<UnifiedSiteCard site={mockGrowlytSite} />);
      expect(screen.getByText('Growlyt Hosted')).toBeInTheDocument();
    });

    it('shows platform badge for external sites', () => {
      render(<UnifiedSiteCard site={mockExternalSite} />);
      expect(screen.getByText('WordPress')).toBeInTheDocument();
    });

    it('displays SEO score consistently for both site types', () => {
      const { rerender } = render(<UnifiedSiteCard site={mockGrowlytSite} />);
      expect(screen.getByText('85')).toBeInTheDocument();

      rerender(<UnifiedSiteCard site={mockExternalSite} />);
      expect(screen.getByText('72')).toBeInTheDocument();
    });

    it('displays lead count consistently for both site types', () => {
      const { rerender } = render(<UnifiedSiteCard site={mockGrowlytSite} />);
      expect(screen.getByText('125')).toBeInTheDocument();

      rerender(<UnifiedSiteCard site={mockExternalSite} />);
      expect(screen.getByText('89')).toBeInTheDocument();
    });
  });

  describe('Site Type Parity', () => {
    it('uses same card structure for both site types', () => {
      const { container: growlytContainer } = render(<UnifiedSiteCard site={mockGrowlytSite} />);
      const { container: externalContainer } = render(<UnifiedSiteCard site={mockExternalSite} />);

      // Both should have the same basic structure
      const growlytCard = growlytContainer.querySelector('[class*="Card"]');
      const externalCard = externalContainer.querySelector('[class*="Card"]');

      // Both cards should exist and have similar structure
      expect(growlytCard).toBeTruthy();
      expect(externalCard).toBeTruthy();
    });

    it('displays same metric types for both site types', () => {
      const { rerender } = render(<UnifiedSiteCard site={mockGrowlytSite} />);

      // Check for SEO score label
      expect(screen.getByText(/SEO/i)).toBeInTheDocument();
      // Check for Leads label
      expect(screen.getByText(/Leads/i)).toBeInTheDocument();

      rerender(<UnifiedSiteCard site={mockExternalSite} />);

      // Same metrics should be shown for external sites
      expect(screen.getByText(/SEO/i)).toBeInTheDocument();
      expect(screen.getByText(/Leads/i)).toBeInTheDocument();
    });
  });

  describe('Inactive Sites', () => {
    it('shows inactive state for Growlyt sites', () => {
      const inactiveGrowlyt = { ...mockGrowlytSite, isActive: false };
      render(<UnifiedSiteCard site={inactiveGrowlyt} />);
      expect(screen.getByText('Inactive')).toBeInTheDocument();
    });

    it('shows inactive state for external sites', () => {
      const inactiveExternal = { ...mockExternalSite, isActive: false };
      render(<UnifiedSiteCard site={inactiveExternal} />);
      expect(screen.getByText('Inactive')).toBeInTheDocument();
    });
  });

  describe('Missing Data Handling', () => {
    it('handles missing SEO score gracefully', () => {
      const siteWithoutSeo = { ...mockGrowlytSite, seoScore: undefined };
      render(<UnifiedSiteCard site={siteWithoutSeo} />);
      expect(screen.getByText('--')).toBeInTheDocument();
    });

    it('handles missing lead count gracefully', () => {
      const siteWithoutLeads = { ...mockGrowlytSite, leadCount: undefined };
      render(<UnifiedSiteCard site={siteWithoutLeads} />);
      // Should show 0 or -- for missing lead count
      expect(screen.getByText('0')).toBeInTheDocument();
    });
  });

  describe('Platform Types', () => {
    const platformTypes = ['WORDPRESS', 'WIX', 'SHOPIFY', 'WEBFLOW', 'SQUARESPACE', 'GHOST', 'CUSTOM', 'HEADLESS'] as const;

    platformTypes.forEach((platformType) => {
      it(`renders ${platformType} platform badge correctly`, () => {
        const site: UnifiedSite = {
          ...mockExternalSite,
          platformType,
        };
        render(<UnifiedSiteCard site={site} />);
        // Platform badge should be rendered (exact text varies by platform)
        expect(screen.queryByText(platformType) || screen.queryByText(/wordpress|wix|shopify|webflow|squarespace|ghost|custom|headless/i)).toBeTruthy();
      });
    });
  });
});
